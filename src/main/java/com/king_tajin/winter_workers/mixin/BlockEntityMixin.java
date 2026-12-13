package com.king_tajin.winter_workers.mixin;

import com.king_tajin.winter_workers.ModAttachments;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CopperGolemStatueBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntity.class)
public abstract class BlockEntityMixin {
    @Inject(method = "preRemoveSideEffects", at = @At("HEAD"))
    private void winter_workers$dropStatueTool(BlockPos pos, BlockState state, CallbackInfo ci) {
        //noinspection ConstantValue
        if (!((Object) this instanceof CopperGolemStatueBlockEntity statue)) {
            return;
        }

        Level level = statue.getLevel();
        ItemStack tool = statue.getData(ModAttachments.STATUE_TOOL);

        if (level == null || level.isClientSide() || tool.isEmpty()) {
            return;
        }

        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), tool.copy());
        statue.removeData(ModAttachments.STATUE_TOOL);
    }
}
