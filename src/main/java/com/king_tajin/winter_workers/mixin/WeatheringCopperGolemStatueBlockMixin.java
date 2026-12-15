package com.king_tajin.winter_workers.mixin;

import com.king_tajin.winter_workers.ModBlockStates;
import com.king_tajin.winter_workers.WorkerAdvancements;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WeatheringCopperGolemStatueBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WeatheringCopperGolemStatueBlock.class)
public abstract class WeatheringCopperGolemStatueBlockMixin {
    @Inject(method = "useItemOn", at = @At("RETURN"))
    private void winter_workers$awardRevival(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        if (level.isClientSide() || !state.getValue(ModBlockStates.WINTER_WORKER)) {
            return;
        }

        if (!level.getBlockState(pos).is(state.getBlock())) {
            WorkerAdvancements.awardBackToWork(player);
        }
    }
}
