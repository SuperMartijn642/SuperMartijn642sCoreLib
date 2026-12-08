package com.supermartijn642.core.gui;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3x2f;
import org.joml.Matrix4fStack;

import java.util.*;
import java.util.function.BiConsumer;

/**
 * Created 07/07/2025 by SuperMartijn642
 */
public class ArbitraryPictureInPictureRenderer extends PictureInPictureRenderer<ArbitraryPictureInPictureRenderer.State> {

    private final PoseStack poseStack = new PoseStack();
    private final List<TextureEntry> textures = new ArrayList<>();
    private final BitSet inUse = new BitSet();

    @Override
    public Class<State> getRenderStateClass(){
        return State.class;
    }

    @Override
    public void prepare(State state, GuiRenderState guiRenderState, FeatureRenderDispatcher featureRenderDispatcher, int guiScale){
        // Calculate required size
        int width = state.width * guiScale;
        int height = state.height * guiScale;

        // Find the smallest texture which fits the required size
        TextureEntry texture = null;
        int textureIndex = 0;
        while((textureIndex = this.inUse.nextClearBit(textureIndex)) < this.textures.size()){
            TextureEntry entry = this.textures.get(textureIndex);
            if(entry.width >= width && entry.height >= height){
                texture = entry;
                break;
            }
            textureIndex++;
        }

        // If no texture was found, create a new texture
        if(texture == null){
            texture = this.createTexture(width, height);
            this.textures.add(texture);
        }
        this.inUse.set(textureIndex);

        // Clear texture
        RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(texture.texture, GuiRenderer.CLEAR_COLOR, texture.depthTexture, 0);
        this.projection.setupOrtho(-1000.0F, 1000.0F, texture.width, texture.height, true);
        RenderSystem.setProjectionMatrix(this.projectionMatrixBuffer.getBuffer(this.projection), ProjectionType.ORTHOGRAPHIC);

        // Render to the texture
        Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushMatrix();
        this.poseStack.pushPose();
        this.poseStack.scale(guiScale, guiScale, -guiScale);
        this.renderToTexture(state, this.poseStack, this.submitNodeStorage);
        this.poseStack.popPose();
        try(
            FeatureRenderDispatcher.PreparedFrame frame = featureRenderDispatcher.prepareFrame(this.submitNodeStorage);
            RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(this::getTextureLabel, RenderPassLayouts.COLOR_DEPTH, texture.textureView, texture.depthTextureView);
        ){
            RenderSystem.bindDefaultUniforms(renderPass);
            FeatureRenderDispatcher.renderAllFeatures(renderPass, frame);
        }
        modelViewStack.popMatrix();

        // Blit texture
        guiRenderState.addBlitToCurrentLayer(
            new BlitRenderState(
                GuiPipeline.TEXTURED_PREMULTIPLIED_ALPHA,
                TextureSetup.singleTexture(texture.textureView, RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST)),
                state.pose(),
                state.x0(),
                state.y0(),
                state.x1(),
                state.y1(),
                0,
                (float)width / texture.width,
                1,
                1 - (float)height / texture.height,
                -1,
                state.scissorArea(),
                state.bounds()
            )
        );
    }

    private TextureEntry createTexture(int width, int height){
        GpuDevice device = RenderSystem.getDevice();
        int usage = GpuTexture.USAGE_RENDER_ATTACHMENT | GpuTexture.USAGE_TEXTURE_BINDING | GpuTexture.USAGE_COPY_DST;
        GpuTexture texture = device.createTexture(this::getTextureLabel, usage, GpuFormat.RGBA8_UNORM, width, height, 1, 1);
        GpuTextureView textureView = device.createTextureView(texture);
        usage = GpuTexture.USAGE_RENDER_ATTACHMENT | GpuTexture.USAGE_COPY_DST;
        GpuTexture depthTexture = device.createTexture(() -> this.getTextureLabel() + " depth texture", usage, GpuFormat.D32_FLOAT, width, height, 1, 1);
        GpuTextureView depthTextureView = device.createTextureView(depthTexture);
        return new TextureEntry(width, height, texture, textureView, depthTexture, depthTextureView);
    }

    public void afterFrame(){
        if(this.textures.isEmpty())
            return;

        // Discard unused textures
        int index = this.textures.size() - 1;
        while((index = this.inUse.previousClearBit(index)) != -1){
            this.textures.remove(index).close();
            index--;
        }
        this.inUse.clear();

        // Sort the remaining textures by size
        this.textures.sort(TextureEntry::compareTo);
    }

    @Override
    protected void renderToTexture(State state, PoseStack poseStack, SubmitNodeCollector output){
        try{
            state.rendering.accept(poseStack, output);
        }catch(Exception e){
            throw new RuntimeException("Encountered an exception whilst rendering picture in picture element!", e);
        }
    }

    @Override
    protected String getTextureLabel(){
        return "SuperMartijn642's Core Library custom picture in picture rendering";
    }

    @Override
    public void close(){
        super.close();
        this.textures.forEach(TextureEntry::close);
        this.textures.clear();
        this.inUse.clear();
    }

    @Override
    public boolean canBeReusedFor(State state, int textureWidth, int textureHeight){
        return true;
    }

    public record State(int x, int y, int width, int height,
                        Matrix3x2f pose,
                        ScreenRectangle scissorArea,
                        ScreenRectangle bounds,
                        BiConsumer<PoseStack,SubmitNodeCollector> rendering) implements PictureInPictureRenderState {

        public State(int x, int y, int width, int height,
                     Matrix3x2f pose,
                     ScreenRectangle scissorArea,
                     BiConsumer<PoseStack,SubmitNodeCollector> rendering){
            ScreenRectangle bounds = new ScreenRectangle(x, y, width, height).transformMaxBounds(pose);
            if(scissorArea != null)
                bounds = scissorArea.intersection(bounds);
            this(x, y, width, height, pose, scissorArea, bounds, rendering);
        }

        @Override
        public int x0(){
            return this.x;
        }

        @Override
        public int x1(){
            return this.x + this.width;
        }

        @Override
        public int y0(){
            return this.y;
        }

        @Override
        public int y1(){
            return this.y + this.height;
        }

        @Override
        public float scale(){
            return 1;
        }

        @Override
        public ScreenRectangle scissorArea(){
            return this.scissorArea;
        }
    }

    private record TextureEntry(int width, int height, GpuTexture texture, GpuTextureView textureView,
                                GpuTexture depthTexture,
                                GpuTextureView depthTextureView) implements Comparable<TextureEntry> {

        public void close(){
            this.texture.close();
            this.textureView.close();
            this.depthTexture.close();
            this.depthTextureView.close();
        }

        @Override
        public int compareTo(@NotNull ArbitraryPictureInPictureRenderer.TextureEntry o){
            return Integer.compare(this.width * this.height, o.width * o.height);
        }
    }
}
