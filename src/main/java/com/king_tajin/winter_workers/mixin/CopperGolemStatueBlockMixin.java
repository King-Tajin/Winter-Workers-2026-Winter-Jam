package com.king_tajin.winter_workers.mixin;

import com.king_tajin.winter_workers.ModBlockStates;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CopperGolemStatueBlock.class)
public abstract class CopperGolemStatueBlockMixin extends Block {
    private CopperGolemStatueBlockMixin(Properties properties) {
        super(properties);
    }

    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void winter_workers$addWorkerProperty(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo ci) {
        builder.add(ModBlockStates.WINTER_WORKER);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void winter_workers$setWorkerDefault(CallbackInfo ci) {
        this.registerDefaultState(this.defaultBlockState().setValue(ModBlockStates.WINTER_WORKER, false));
    }
}
