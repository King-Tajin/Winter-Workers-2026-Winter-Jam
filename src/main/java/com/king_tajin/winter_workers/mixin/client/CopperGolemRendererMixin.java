package com.king_tajin.winter_workers.mixin.client;

import com.king_tajin.winter_workers.client.WinterWorkerModel;
import com.king_tajin.winter_workers.client.WorkerModelSelector;
import com.king_tajin.winter_workers.client.WorkerRenderData;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.golem.CopperGolemModel;
import net.minecraft.client.renderer.entity.CopperGolemRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CopperGolemRenderer.class)
public abstract class CopperGolemRendererMixin implements WorkerModelSelector {
    @Unique
    private EntityModel<?> winter_workers$vanillaModel;

    @Unique
    private EntityModel<?> winter_workers$workerModel;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void winter_workers$bakeModels(EntityRendererProvider.Context context, CallbackInfo ci) {
        this.winter_workers$vanillaModel = ((CopperGolemRenderer) (Object) this).getModel();
        this.winter_workers$workerModel = new CopperGolemModel(context.bakeLayer(WinterWorkerModel.LAYER));
    }

    @Override
    public EntityModel<?> winter_workers$selectModel(LivingEntityRenderState state) {
        return state.getRenderData(WorkerRenderData.WORKER) == null ? this.winter_workers$vanillaModel : this.winter_workers$workerModel;
    }
}
