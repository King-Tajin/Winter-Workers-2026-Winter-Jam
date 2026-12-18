package com.king_tajin.winter_workers.client;

import com.king_tajin.winter_workers.WinterWorkers;

import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;

public class WorkerRenderData {
    public static final float TOOL_SCALE = 1.55F;

    public static final ContextKey<Boolean> WORKER = new ContextKey<>(Identifier.fromNamespaceAndPath(WinterWorkers.MODID, "worker"));
}
