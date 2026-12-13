package com.king_tajin.winter_workers.client;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.jspecify.annotations.Nullable;

public interface WorkerStatueRenderState {
    boolean winter_workers$isWorker();

    @Nullable ItemStackRenderState winter_workers$getTool();

    void winter_workers$setWorker(boolean worker, @Nullable ItemStackRenderState tool);
}
