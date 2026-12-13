package com.king_tajin.winter_workers.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public interface WorkerModelSelector {
    EntityModel<?> winter_workers$selectModel(LivingEntityRenderState state);
}
