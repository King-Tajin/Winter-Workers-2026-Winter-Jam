package com.king_tajin.winter_workers.mixin;

import com.king_tajin.winter_workers.ModAttachments;
import com.king_tajin.winter_workers.ai.WorkerAi;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.animal.golem.CopperGolemState;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CopperGolem.class)
public abstract class CopperGolemMixin extends AbstractGolem {
    @Unique
    private Goal winter_workers$wanderGoal;

    private CopperGolemMixin(EntityType<? extends AbstractGolem> type, Level level) {
        super(type, level);
    }

    @Inject(method = "customServerAiStep", at = @At("HEAD"), cancellable = true)
    private void winter_workers$runWorkerAi(ServerLevel level, CallbackInfo ci) {
        if (this.getData(ModAttachments.WORKER) && !this.getMainHandItem().is(Items.COPPER_SHOVEL)) {
            this.setData(ModAttachments.WORKER, false);
        }

        if (!this.getData(ModAttachments.WORKER)) {
            if (this.winter_workers$wanderGoal != null) {
                this.goalSelector.removeGoal(this.winter_workers$wanderGoal);
                this.getNavigation().stop();
                this.winter_workers$wanderGoal = null;
            }

            return;
        }

        if (this.winter_workers$wanderGoal == null) {
            CopperGolem golem = (CopperGolem) (Object) this;
            golem.getBrain().stopAll(level, golem);
            golem.setState(CopperGolemState.IDLE);
            this.getNavigation().stop();
            this.winter_workers$wanderGoal = WorkerAi.registerGoals(golem, this.goalSelector);
        }

        ci.cancel();
    }
}
