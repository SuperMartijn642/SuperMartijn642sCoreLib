package com.supermartijn642.core.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Created 27/07/2022 by SuperMartijn642
 */
public interface CustomBlockEntityRenderer<T extends BlockEntity, S> {

    static <T extends BlockEntity, S> BlockEntityRenderer<T,?> of(CustomBlockEntityRenderer<T,S> customRenderer){
        return new BlockEntityRenderer<T,MutableCustomBlockEntityRendererContext<S>>() {
            @Override
            public MutableCustomBlockEntityRendererContext<S> createRenderState(){
                MutableCustomBlockEntityRendererContext<S> context = new MutableCustomBlockEntityRendererContext<>();
                context.setState(customRenderer.createStateHolder());
                return context;
            }

            @Override
            public void extractRenderState(T entity, MutableCustomBlockEntityRendererContext<S> state, float partialTicks, Vec3 camera, @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay){
                state.setForUpdate(entity, partialTicks, camera, crumblingOverlay);
                customRenderer.updateState(state.getState(), entity, state);
            }

            @Override
            public void submit(MutableCustomBlockEntityRendererContext<S> state, PoseStack poseStack, SubmitNodeCollector output, CameraRenderState cameraRenderState){
                state.setForSubmit(poseStack, cameraRenderState);
                customRenderer.submit(output, state.getState(), state);
            }

            @Override
            public boolean shouldRenderOffScreen(){
                return customRenderer.shouldRenderOffScreen();
            }

            @Override
            public AABB getRenderBoundingBox(T entity){
                AABB box = customRenderer.getRenderBoundingBox(entity);
                return box == null ? BlockEntityRenderer.super.getRenderBoundingBox(entity) : box;
            }
        };
    }

    S createStateHolder();

    void updateState(S state, T entity, UpdateContext context);

    void submit(SubmitNodeCollector output, S state, RenderContext context);

    /**
     * Whether the renderer should also be drawn when the block entity's chunk section is not visible.
     * This value is only read once, when the block entity is added to the client level, thus it must not depend on the block entity's state.
     * @return whether the renderer should be drawn off screen
     */
    default boolean shouldRenderOffScreen(){
        return false;
    }

    /**
     * Gives the area which must be in view for the renderer to be drawn.
     * @param entity the block entity being rendered
     * @return the render bounds of the renderer, or {@code null} to use the block's own space
     */
    default @Nullable AABB getRenderBoundingBox(T entity){
        return null;
    }

    interface UpdateContext {
        float partialTicks();

        Vec3 cameraPos();

        @Nullable
        ModelFeatureRenderer.CrumblingOverlay breakingOverlay();

        /**
         * Random source is only valid for the duration of {@link #updateState(Object, BlockEntity, UpdateContext)} or until the next time this method is called.
         */
        RandomSource randomSource(long seed);
    }

    interface RenderContext {
        float partialTicks();

        PoseStack poseStack();

        Vec3 cameraPos();

        CameraRenderState cameraRenderState();

        BlockPos pos();

        BlockState blockState();

        BlockEntityType<?> blockEntityType();

        int packedLight();

        @Nullable
        ModelFeatureRenderer.CrumblingOverlay breakingOverlay();

        BlockEntityRenderState blockEntityRenderState();

        /**
         * Random source is only valid for the duration of {@link #submit(SubmitNodeCollector, Object, RenderContext)} or until the next time this method is called.
         */
        RandomSource randomSource(long seed);
    }
}
