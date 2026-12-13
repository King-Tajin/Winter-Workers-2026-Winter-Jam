package com.king_tajin.winter_workers;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(WinterWorkers.MODID)
public class WinterWorkers {
    public static final String MODID = "winter_workers";

    public WinterWorkers(IEventBus modEventBus, ModContainer modContainer) {
        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.LOCAL, WorkerConfig.SPEC);
        modEventBus.addListener(WorkerConfig::onConfigEvent);
    }
}
