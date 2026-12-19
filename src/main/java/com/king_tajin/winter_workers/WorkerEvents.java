package com.king_tajin.winter_workers;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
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
            WorkerAdvancements.awardFirstWinterWorker(player);
            playEquipFeedback(golem);
        }

        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    @SuppressWarnings("resource")
    private static void playEquipFeedback(CopperGolem golem) {
        golem.playSound(SoundEvents.ARMOR_EQUIP_GENERIC.value(), 0.8F, 0.95F);

        if (golem.level() instanceof ServerLevel serverLevel) {
            double x = golem.getX();
            double y = golem.getY() + golem.getBbHeight() + 0.1D;
            double z = golem.getZ();

            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z, 6, 0.3D, 0.2D, 0.3D, 0.0D);
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, x, y, z, 8, 0.3D, 0.2D, 0.3D, 0.02D);
        }
    }
}
