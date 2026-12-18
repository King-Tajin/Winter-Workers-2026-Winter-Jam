package com.king_tajin.winter_workers.mixin.client;

import com.king_tajin.winter_workers.client.AnimationItemScale;
import com.king_tajin.winter_workers.client.WorkerRenderData;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.CopperGolemRenderState;
import net.minecraft.world.entity.animal.golem.CopperGolemState;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerMixin<S extends @NonNull ArmedEntityRenderState, M extends @NonNull EntityModel<S> & @NonNull ArmedModel<S>> extends RenderLayer<S, M> {
    private ItemInHandLayerMixin(RenderLayerParent<S, M> renderer) {
        super(renderer);
    }

    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
    private void winter_workers$scaleTool(CallbackInfo ci, @Local(argsOnly = true, name = "state") ArmedEntityRenderState state, @Local(argsOnly = true, name = "poseStack") PoseStack poseStack) {
        if (state.getRenderData(WorkerRenderData.WORKER) == null) {
            return;
        }

        float scale = WorkerRenderData.TOOL_SCALE;

        if (state instanceof CopperGolemRenderState golemState && golemState.copperGolemState != CopperGolemState.IDLE
                && this.getParentModel() instanceof AnimationItemScale model) {
            scale /= model.winter_workers$getAnimationItemScale();
        }

        poseStack.scale(scale, scale, scale);
    }
}
