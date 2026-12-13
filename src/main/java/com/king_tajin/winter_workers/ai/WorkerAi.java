package com.king_tajin.winter_workers.ai;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.golem.CopperGolem;

import java.util.List;

public class WorkerAi {
    private static final double WANDER_SPEED = 0.65D;
    private static final double WORK_SPEED = 1.0D;
    private static final int WANDER_DAMPING = 2;

    public static List<Goal> registerGoals(CopperGolem golem, GoalSelector goalSelector) {
        Goal clearSnowGoal = new ClearSnowGoal(golem, WORK_SPEED);
        Goal wanderGoal = new WaterAvoidingRandomStrollGoal(golem, WANDER_SPEED) {
            @Override
            public boolean canUse() {
                return golem.getRandom().nextInt(WANDER_DAMPING) == 0 && super.canUse();
            }
        };

        goalSelector.addGoal(0, clearSnowGoal);
        goalSelector.addGoal(1, wanderGoal);

        return List.of(clearSnowGoal, wanderGoal);
    }
}
