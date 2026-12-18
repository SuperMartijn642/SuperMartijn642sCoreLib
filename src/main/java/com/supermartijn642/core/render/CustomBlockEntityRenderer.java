package com.supermartijn642.core.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Created 27/07/2022 by SuperMartijn642
 */
public interface CustomBlockEntityRenderer<T extends BlockEntity> {

    static <T extends BlockEntity> BlockEntityRenderer<T> of(CustomBlockEntityRenderer<T> customRenderer){
        return new BlockEntityRenderer<T>() {
            @Override
            public void render(T entity, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight, int combinedOverlay, Vec3 cameraOffset){
                customRenderer.render(entity, partialTicks, poseStack, bufferSource, combinedLight, combinedOverlay);
            }

            @Override
            public boolean shouldRenderOffScreen(){
                return customRenderer.shouldRenderOffScreen();
            }
        };
    }

    /**
     * Renders the given block entity.
     */
    void render(T entity, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight, int combinedOverlay);

    /**
     * Whether the renderer should also be drawn when the block entity's chunk section is not visible.
     * This value is only read once, when the block entity is added to the client level, thus it must not depend on the block entity's state.
     * @return whether the renderer should be drawn off screen
     */
    default boolean shouldRenderOffScreen(){
        return false;
    }
}
