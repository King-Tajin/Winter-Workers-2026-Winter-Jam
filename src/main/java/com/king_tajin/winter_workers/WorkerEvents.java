package com.king_tajin.winter_workers;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = WinterWorkers.MODID)
public class WorkerEvents {
    private static final Identifier FIRST_WINTER_WORKER = Identifier.fromNamespaceAndPath(WinterWorkers.MODID, "first_winter_worker");
    private static final String FIRST_WINTER_WORKER_CRITERION = "made_worker";

    @SubscribeEvent
    static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();

        if (player.isSpectator() || !(event.getTarget() instanceof CopperGolem golem)) {
            return;
        }

        boolean offHandRemoval = event.getHand() == InteractionHand.OFF_HAND
                && stack.isEmpty()
                && !player.getMainHandItem().isEmpty();

        if (offHandRemoval && golem.getData(ModAttachments.WORKER)) {
            event.setCancellationResult(InteractionResult.PASS);
            event.setCanceled(true);
            return;
        }

        if (!stack.is(Items.COPPER_SHOVEL) || !golem.getMainHandItem().isEmpty()) {
            return;
        }

        if (!event.getLevel().isClientSide()) {
            golem.setItemSlot(EquipmentSlot.MAINHAND, stack.copyWithCount(1));
            golem.setGuaranteedDrop(EquipmentSlot.MAINHAND);
            golem.setData(ModAttachments.WORKER, true);
            stack.consume(1, player);
            awardFirstWinterWorker(player);
        }

        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    @SuppressWarnings("resource")
    private static void awardFirstWinterWorker(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        MinecraftServer server = serverPlayer.level().getServer();
        AdvancementHolder advancement = server.getAdvancements().get(FIRST_WINTER_WORKER);

        if (advancement != null) {
            serverPlayer.getAdvancements().award(advancement, FIRST_WINTER_WORKER_CRITERION);
        }
    }
}
