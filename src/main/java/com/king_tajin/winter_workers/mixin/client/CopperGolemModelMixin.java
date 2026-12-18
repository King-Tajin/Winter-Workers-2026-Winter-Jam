package com.king_tajin.winter_workers.mixin.client;

import com.king_tajin.winter_workers.client.AnimationItemScale;

import net.minecraft.client.model.animal.golem.CopperGolemModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(CopperGolemModel.class)
public abstract class CopperGolemModelMixin implements AnimationItemScale {
    @Unique
    private float winter_workers$animationItemScale = 1.0F;

    @ModifyArg(method = "translateToHand(Lnet/minecraft/client/renderer/entity/state/CopperGolemRenderState;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"), index = 0)
    private float winter_workers$captureAnimationItemScale(float scale) {
        this.winter_workers$animationItemScale = scale;
        return scale;
    }

    @Override
    public float winter_workers$getAnimationItemScale() {
        return this.winter_workers$animationItemScale;
    }
}
