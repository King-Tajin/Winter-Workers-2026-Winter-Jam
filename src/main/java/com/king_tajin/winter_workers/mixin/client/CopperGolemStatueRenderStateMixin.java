package com.king_tajin.winter_workers.mixin.client;

import com.king_tajin.winter_workers.client.WorkerStatueRenderState;

import net.minecraft.client.renderer.blockentity.state.CopperGolemStatueRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(CopperGolemStatueRenderState.class)
public abstract class CopperGolemStatueRenderStateMixin implements WorkerStatueRenderState {
    @Unique
    private boolean winter_workers$worker;

    @Unique
    private ItemStackRenderState winter_workers$tool;

    @Override
    public boolean winter_workers$isWorker() {
        return this.winter_workers$worker;
    }

    @Override
    public @Nullable ItemStackRenderState winter_workers$getTool() {
        return this.winter_workers$tool;
    }

    @Override
    public void winter_workers$setWorker(boolean worker, @Nullable ItemStackRenderState tool) {
        this.winter_workers$worker = worker;
        this.winter_workers$tool = tool;
    }
}
