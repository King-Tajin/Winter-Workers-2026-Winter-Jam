package com.king_tajin.winter_workers;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(WinterWorkers.MODID)
public class WinterWorkers {
    public static final String MODID = "winter_workers";

    public WinterWorkers(IEventBus modEventBus) {
        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);
    }
}
