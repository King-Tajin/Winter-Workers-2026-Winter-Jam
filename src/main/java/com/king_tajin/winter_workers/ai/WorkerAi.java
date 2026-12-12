package com.king_tajin.winter_workers.ai;

import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.golem.CopperGolem;

public class WorkerAi {
    private static final double WANDER_SPEED = 1.0D;

    public static void registerGoals(CopperGolem golem, GoalSelector goalSelector) {
        goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(golem, WANDER_SPEED));
    }
}
