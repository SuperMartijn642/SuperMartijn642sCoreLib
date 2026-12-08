package com.supermartijn642.core.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.pipeline.*;
import com.supermartijn642.core.ClientUtils;
import com.supermartijn642.core.block.BlockShape;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Created 6/12/2021 by SuperMartijn642
 */
public class RenderUtils {

    private static final RenderPipeline.Snippet LINES_SNIPPET = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
        .withVertexShader("core/rendertype_lines")
        .withFragmentShader("core/rendertype_lines")
        .withCull(false)
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH)
        .withPrimitiveTopology(PrimitiveTopology.LINES)
        .buildSnippet();
    private static final RenderPipeline.Snippet DEBUG_FILLED_SNIPPET = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
        .withBindGroupLayout(BindGroupLayouts.PROJECTION)
        .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
        .withVertexShader("core/position_color")
        .withFragmentShader("core/position_color")
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .buildSnippet();
    private static final RenderType LINES = RenderType.create(
        "supermartijn642corelib:lines",
        RenderSetup.nonOitBuilder(RenderPipeline.builder(LINES_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath("supermartijn642corelib", "lines"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withCull(false)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true))
            .build()
        ).setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING).createRenderSetup()
    );
    private static final RenderType LINES_NO_DEPTH = RenderType.create(
        "supermartijn642corelib:lines_no_depth",
        RenderSetup.nonOitBuilder(RenderPipeline.builder(LINES_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath("supermartijn642corelib", "lines_no_depth"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withCull(false)
            .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
            .build()
        ).setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING).createRenderSetup()
    );
    private static final RenderType QUADS = RenderType.create(
        "supermartijn642corelib:quads",
        RenderSetup.nonOitBuilder(RenderPipeline.builder(DEBUG_FILLED_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath("supermartijn642corelib", "quads"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withCull(false)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .build()
        ).createRenderSetup()
    );
    private static final RenderType QUADS_NO_DEPTH = RenderType.create(
        "supermartijn642corelib:quads_no_depth",
        RenderSetup.nonOitBuilder(RenderPipeline.builder(DEBUG_FILLED_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath("supermartijn642corelib", "quads_no_depth"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withCull(false)
            .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
            .build()
        ).createRenderSetup()
    );
    private static final Matrix4fc IDENTITY_MATRIX = new Matrix4f();

    /**
     * @return the current interpolated camera position
     */
    public static Vec3 getCameraPosition(){
        return ClientUtils.getMinecraft().getEntityRenderDispatcher().camera.position();
    }

    /**
     * Draws an outline for the given shape
     */
    public static void submitShape(OrderedSubmitNodeCollector output, PoseStack poseStack, BlockShape shape, float red, float green, float blue, float alpha, boolean depthTest){
        RenderType renderType = depthTest ? LINES : LINES_NO_DEPTH;
        output.submitCustomGeometry(poseStack, renderType, (pose, vertexConsumer) -> {
            Matrix4f matrix = pose.pose();
            shape.forEachEdge((x1, y1, z1, x2, y2, z2) -> {
                Vec3 normal = new Vec3(x2 - x1, y2 - y1, z2 - z1);
                normal.normalize();
                vertexConsumer.addVertex(matrix, (float)x1, (float)y1, (float)z1).setColor(red, green, blue, alpha).setNormal(pose, (float)normal.x, (float)normal.y, (float)normal.z).setLineWidth(1);
                vertexConsumer.addVertex(matrix, (float)x2, (float)y2, (float)z2).setColor(red, green, blue, alpha).setNormal(pose, (float)normal.x, (float)normal.y, (float)normal.z).setLineWidth(1);
            });
        });
    }

    /**
     * Draws an outline for the given shape
     */
    public static void submitShapeSides(OrderedSubmitNodeCollector output, PoseStack poseStack, BlockShape shape, float red, float green, float blue, float alpha, boolean depthTest){
        RenderType renderType = depthTest ? QUADS : QUADS_NO_DEPTH;
        output.submitCustomGeometry(poseStack, renderType, (pose, vertexConsumer) -> {
            Matrix4f matrix = pose.pose();
            shape.forEachBox(box -> {
                float minX = (float)box.minX, maxX = (float)box.maxX;
                float minY = (float)box.minY, maxY = (float)box.maxY;
                float minZ = (float)box.minZ, maxZ = (float)box.maxZ;

                vertexConsumer.addVertex(matrix, minX, minY, minZ).setColor(red, green, blue, alpha);
                vertexConsumer.addVertex(matrix, minX, maxY, minZ).setColor(red, green, blue, alpha);
                vertexConsumer.addVertex(matrix, maxX, maxY, minZ).setColor(red, green, blue, alpha);
                vertexConsumer.addVertex(matrix, maxX, minY, minZ).setColor(red, green, blue, alpha);

                vertexConsumer.addVertex(matrix, minX, minY, maxZ).setColor(red, green, blue, alpha);
                vertexConsumer.addVertex(matrix, maxX, minY, maxZ).setColor(red, green, blue, alpha);
                vertexConsumer.addVertex(matrix, maxX, maxY, maxZ).setColor(red, green, blue, alpha);
                vertexConsumer.addVertex(matrix, minX, maxY, maxZ).setColor(red, green, blue, alpha);


                vertexConsumer.addVertex(matrix, minX, minY, minZ).setColor(red, green, blue, alpha);
                vertexConsumer.addVertex(matrix, maxX, minY, minZ).setColor(red, green, blue, alpha);
                vertexConsumer.addVertex(matrix, maxX, minY, maxZ).setColor(red, green, blue, alpha);
                vertexConsumer.addVertex(matrix, minX, minY, maxZ).setColor(red, green, blue, alpha);

                vertexConsumer.addVertex(matrix, minX, maxY, minZ).setColor(red, green, blue, alpha);
                vertexConsumer.addVertex(matrix, minX, maxY, maxZ).setColor(red, green, blue, alpha);
                vertexConsumer.addVertex(matrix, maxX, maxY, maxZ).setColor(red, green, blue, alpha);
                vertexConsumer.addVertex(matrix, maxX, maxY, minZ).setColor(red, green, blue, alpha);


                vertexConsumer.addVertex(matrix, minX, minY, minZ).setColor(red, green, blue, alpha);
                vertexConsumer.addVertex(matrix, minX, minY, maxZ).setColor(red, green, blue, alpha);
                vertexConsumer.addVertex(matrix, minX, maxY, maxZ).setColor(red, green, blue, alpha);
                vertexConsumer.addVertex(matrix, minX, maxY, minZ).setColor(red, green, blue, alpha);

                vertexConsumer.addVertex(matrix, maxX, minY, minZ).setColor(red, green, blue, alpha);
                vertexConsumer.addVertex(matrix, maxX, maxY, minZ).setColor(red, green, blue, alpha);
                vertexConsumer.addVertex(matrix, maxX, maxY, maxZ).setColor(red, green, blue, alpha);
                vertexConsumer.addVertex(matrix, maxX, minY, maxZ).setColor(red, green, blue, alpha);
            });
        });
    }

    /**
     * Sets up the given render state to render the given block model with its tints as it would appear in the given level.
     * @param renderState render state to set up
     * @param model       model to render
     * @param level       level to get the model's quads and tints from, or {@link BlockAndTintGetter#EMPTY} for the block's default tints
     * @param pos         position of the block in the level, or {@link BlockPos#ZERO}
     * @param state       block state to render
     * @param seed        seed for the model's random source, usually {@code state.getSeed(pos)}
     */
    public static void setupBlockModel(BlockModelRenderState renderState, BlockStateModel model, BlockAndTintGetter level, BlockPos pos, BlockState state, long seed){
        setupBlockModel(renderState, model, level, pos, state, seed, IDENTITY_MATRIX, null);
    }

    /**
     * Sets up the given render state to render the given block model with its tints as it would appear in the given level.
     * @param renderState    render state to set up
     * @param model          model to render
     * @param level          level to get the model's quads and tints from, or {@link BlockAndTintGetter#EMPTY} for the block's default tints
     * @param pos            position of the block in the level, or {@link BlockPos#ZERO}
     * @param state          block state to render
     * @param seed           seed for the model's random source, usually {@code state.getSeed(pos)}
     * @param transformation transformation to apply to the model
     * @param cullTest       returns {@code true} for faces which should be culled, or {@code null} to cull no faces
     */
    public static void setupBlockModel(BlockModelRenderState renderState, BlockStateModel model, BlockAndTintGetter level, BlockPos pos, BlockState state, long seed, Matrix4fc transformation, @Nullable Predicate<Direction> cullTest){
        boolean translucent = model.hasMaterialFlag(level, pos, state, BakedQuad.FLAG_TRANSLUCENT);
        List<BlockStateModelPart> modelParts = renderState.setupModel(transformation, translucent);
        List<BlockStateModelPart> collectedParts = new ArrayList<>();
        model.collectParts(level, pos, state, renderState.scratchRandomSource(seed), collectedParts);
        for(BlockStateModelPart part : collectedParts)
            modelParts.add(cullTest == null ? part : new CulledModelPart(part, cullTest));
        IntList tintLayers = renderState.tintLayers();
        tintLayers.clear();
        // Without a level, use the block's default tints like vanilla's item and display rendering, rather than biome lookups in an empty level
        boolean inWorld = level != BlockAndTintGetter.EMPTY;
        for(BlockTintSource tintSource : ClientUtils.getMinecraft().getBlockColors().getTintSources(state))
            tintLayers.add(inWorld ? tintSource.colorInWorld(state, level, pos) : tintSource.color(state));
    }

    /**
     * Wraps a model part to leave out the quads of faces which should be culled.
     */
    private record CulledModelPart(BlockStateModelPart part, Predicate<Direction> cullTest) implements BlockStateModelPart {

        @Override
        public List<BakedQuad> getQuads(@Nullable Direction direction){
            return direction != null && this.cullTest.test(direction) ? List.of() : this.part.getQuads(direction);
        }

        @Override
        public boolean useAmbientOcclusion(){
            return this.part.useAmbientOcclusion();
        }

        @Override
        public TriState ambientOcclusion(){
            return this.part.ambientOcclusion();
        }

        @Override
        public Material.Baked particleMaterial(){
            return this.part.particleMaterial();
        }

        @Override
        public int materialFlags(){
            return this.part.materialFlags();
        }
    }
}
