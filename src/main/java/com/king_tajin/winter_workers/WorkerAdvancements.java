package com.king_tajin.winter_workers;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class WorkerAdvancements {
    private static final Identifier FIRST_WINTER_WORKER = id("first_winter_worker");
    private static final Identifier OVERTIME = id("overtime");
    private static final Identifier FRESH_COAT = id("fresh_coat");
    private static final Identifier BACK_TO_WORK = id("back_to_work");

    private static final String MADE_WORKER = "made_worker";
    private static final String WAXED_WORKER = "waxed_worker";
    private static final String SCRAPED_WORKER = "scraped_worker";
    private static final String REVIVED_WORKER = "revived_worker";

    public static void awardFirstWinterWorker(Player player) {
        award(player, FIRST_WINTER_WORKER, MADE_WORKER);
    }

    public static void awardOvertime(Player player) {
        award(player, OVERTIME, WAXED_WORKER);
    }

    public static void awardFreshCoat(Player player) {
        award(player, FRESH_COAT, SCRAPED_WORKER);
    }

    public static void awardBackToWork(Player player) {
        award(player, BACK_TO_WORK, REVIVED_WORKER);
    }

    @SuppressWarnings("resource")
    private static void award(Player player, Identifier id, String criterion) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        MinecraftServer server = serverPlayer.level().getServer();
        AdvancementHolder advancement = server.getAdvancements().get(id);

        if (advancement != null) {
            serverPlayer.getAdvancements().award(advancement, criterion);
        }
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(WinterWorkers.MODID, path);
    }
}
