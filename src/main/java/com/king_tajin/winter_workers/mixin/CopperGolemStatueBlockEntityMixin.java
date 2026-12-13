package com.king_tajin.winter_workers.mixin;

import com.king_tajin.winter_workers.ModAttachments;
import com.king_tajin.winter_workers.ModBlockStates;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.CopperGolemStatueBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CopperGolemStatueBlockEntity.class)
public abstract class CopperGolemStatueBlockEntityMixin {
    @Inject(method = "removeStatue", at = @At("RETURN"))
    private void winter_workers$restoreWorker(BlockState state, CallbackInfoReturnable<CopperGolem> cir) {
        CopperGolem golem = cir.getReturnValue();

        if (golem == null || !state.getValue(ModBlockStates.WINTER_WORKER)) {
            return;
        }

        CopperGolemStatueBlockEntity statue = (CopperGolemStatueBlockEntity) (Object) this;
        ItemStack tool = statue.getData(ModAttachments.STATUE_TOOL);

        golem.setItemSlot(EquipmentSlot.MAINHAND, tool.isEmpty() ? new ItemStack(Items.COPPER_SHOVEL) : tool.copy());
        golem.setGuaranteedDrop(EquipmentSlot.MAINHAND);
        golem.setData(ModAttachments.WORKER, true);
        statue.removeData(ModAttachments.STATUE_TOOL);
    }
}
