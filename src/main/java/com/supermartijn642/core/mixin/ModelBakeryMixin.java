package com.supermartijn642.core.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.supermartijn642.core.CoreLib;
import com.supermartijn642.core.registry.ClientRegistrationHandler;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.concurrent.Executor;
import java.util.function.Function;

/**
 * Created 21/12/2024 by SuperMartijn642
 */
@Mixin(ModelBakery.class)
public class ModelBakeryMixin {

    @Final
    @Shadow
    private Map<Identifier,ResolvedModel> resolvedModels;

    @Inject(
        method = "bakeModels",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/thread/ParallelMapTransform;schedule(Ljava/util/Map;Ljava/util/function/BiFunction;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;",
            shift = At.Shift.BEFORE,
            ordinal = 0
        )
    )
    private void bakeModelsHead(MaterialBaker materials, Executor executor, CallbackInfoReturnable<ModelBakery.BakingResult> ci, @Local ModelBakery.ModelBakerImpl modelBaker){
        // Catch errors here to prevent the model manager from continuously retrying to load models
        try{
            // Apply block model consumers
            Function<Identifier,BlockStateModel> modelGetter = location -> new SingleVariant(SimpleModelWrapper.bake(modelBaker, location, BlockModelRotation.IDENTITY));
            ClientRegistrationHandler.applyBlockModelConsumersInternal(modelGetter);
        }catch(Exception e){
            CoreLib.LOGGER.error("Encountered an error while applying model consumers!", e);
        }
    }
}
