package com.king_tajin.winter_workers.mixin;

import com.king_tajin.winter_workers.ModAttachments;
import com.king_tajin.winter_workers.ModBlockStates;
import com.king_tajin.winter_workers.WorkerAdvancements;
import com.king_tajin.winter_workers.ai.WorkerAi;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.animal.golem.CopperGolemState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CopperGolemStatueBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(CopperGolem.class)
public abstract class CopperGolemMixin extends AbstractGolem {
    @Unique
    private static final int WORKER_IDLE_ANIMATION_MIN_DELAY = 48;

    @Unique
    private static final int WORKER_IDLE_ANIMATION_MAX_DELAY = 86;

    @Unique
    private List<Goal> winter_workers$workerGoals;

    @Unique
    private boolean winter_workers$wasWaxed;

    @Unique
    private boolean winter_workers$wasWorker;

    @Unique
    private WeatheringCopper.WeatherState winter_workers$weatherBefore;

    private CopperGolemMixin(EntityType<? extends AbstractGolem> type, Level level) {
        super(type, level);
    }

    @Shadow
    public abstract boolean isWaxed();

    @Shadow
    public abstract WeatheringCopper.WeatherState getWeatherState();

    @Inject(method = "customServerAiStep", at = @At("HEAD"), cancellable = true)
    private void winter_workers$runWorkerAi(ServerLevel level, CallbackInfo ci) {
        if (this.getData(ModAttachments.WORKER) && !this.getMainHandItem().is(Items.COPPER_SHOVEL)) {
            this.setData(ModAttachments.WORKER, false);
        }

        if (!this.getData(ModAttachments.WORKER)) {
            if (this.winter_workers$workerGoals != null) {
                for (Goal goal : this.winter_workers$workerGoals) {
                    this.goalSelector.removeGoal(goal);
                }
                this.getNavigation().stop();
                this.winter_workers$workerGoals = null;
            }

            return;
        }

        if (this.winter_workers$workerGoals == null) {
            CopperGolem golem = (CopperGolem) (Object) this;
            golem.getBrain().stopAll(level, golem);
            golem.setState(CopperGolemState.IDLE);
            this.getNavigation().stop();
            this.winter_workers$workerGoals = WorkerAi.registerGoals(golem, this.goalSelector);
        }

        ci.cancel();
    }

    @Redirect(method = "setupAnimationStates", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(II)I"))
    private int winter_workers$shortenIdleAnimationDelay(RandomSource random, int origin, int bound) {
        if (this.getData(ModAttachments.WORKER)) {
            return random.nextInt(WORKER_IDLE_ANIMATION_MIN_DELAY, WORKER_IDLE_ANIMATION_MAX_DELAY);
        }

        return random.nextInt(origin, bound);
    }

    @Inject(method = "mobInteract", at = @At("HEAD"))
    private void winter_workers$captureInteraction(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        this.winter_workers$wasWorker = this.getData(ModAttachments.WORKER);
        this.winter_workers$wasWaxed = this.isWaxed();
        this.winter_workers$weatherBefore = this.getWeatherState();
    }

    @SuppressWarnings("resource")
    @Inject(method = "mobInteract", at = @At("RETURN"))
    private void winter_workers$playUnequipSound(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (this.winter_workers$wasWorker && this.getMainHandItem().isEmpty() && !this.level().isClientSide()) {
            this.playSound(SoundEvents.ARMOR_EQUIP_GENERIC.value(), 0.8F, 0.85F);
        }
    }

    @Inject(method = "mobInteract", at = @At("RETURN"))
    private void winter_workers$awardInteraction(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (!this.getData(ModAttachments.WORKER)) {
            return;
        }

        if (!this.winter_workers$wasWaxed && this.isWaxed()) {
            WorkerAdvancements.awardOvertime(player);
        } else if (this.getWeatherState() != this.winter_workers$weatherBefore) {
            WorkerAdvancements.awardFreshCoat(player);
        }
    }

    @Inject(method = "turnToStatue", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/CopperGolemStatueBlockEntity;createStatue(Lnet/minecraft/world/entity/animal/golem/CopperGolem;)V", shift = At.Shift.AFTER))
    private void winter_workers$storeWorkerTool(ServerLevel level, CallbackInfo ci) {
        ItemStack tool = this.getMainHandItem();

        if (!this.getData(ModAttachments.WORKER) || !tool.is(Items.COPPER_SHOVEL)) {
            return;
        }

        BlockPos pos = this.blockPosition();
        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity instanceof CopperGolemStatueBlockEntity statue) {
            statue.setData(ModAttachments.STATUE_TOOL, tool.copy());
            this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            level.setBlockAndUpdate(pos, statue.getBlockState().setValue(ModBlockStates.WINTER_WORKER, true));
        }
    }
}
