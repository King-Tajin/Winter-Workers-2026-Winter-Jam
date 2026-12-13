package com.king_tajin.winter_workers.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.animal.golem.CopperGolemState;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

public class ClearSnowGoal extends Goal {
    private static final CopperGolemState WORK_STATE = CopperGolemState.GETTING_ITEM;
    private static final int SEARCH_RADIUS = 16;
    private static final int BATCH_RADIUS = 8;
    private static final int PATH_CHECKS = 6;
    private static final int MIN_EXTRA_BLOCKS = 2;
    private static final int MAX_EXTRA_BLOCKS = 4;
    private static final int SEARCH_HEIGHT = 4;
    private static final int SEARCH_ATTEMPTS = 64;
    private static final int START_CHANCE = 4;
    private static final int MIN_COOLDOWN = 100;
    private static final int MAX_COOLDOWN = 240;
    private static final int WORK_DURATION = 30;
    private static final int GIVE_UP_TICKS = 240;
    private static final int REPATH_INTERVAL = 20;
    private static final double REACH_SQR = 4.0D;

    private final CopperGolem golem;
    private final double speed;

    private BlockPos target;
    private int cooldown;
    private int totalTicks;
    private int workTicks;
    private int extraBlocksRemaining;
    private boolean working;

    public ClearSnowGoal(CopperGolem golem, double speed) {
        this.golem = golem;
        this.speed = speed;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }

        if (this.golem.getRandom().nextInt(START_CHANCE) != 0) {
            return false;
        }

        this.target = this.findSnow();
        return this.target != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.target == null || this.totalTicks > GIVE_UP_TICKS) {
            return false;
        }

        return this.isValidTarget(this.golem.level(), this.target);
    }

    @Override
    public void start() {
        this.totalTicks = 0;
        this.workTicks = 0;
        this.working = false;
        this.extraBlocksRemaining = MIN_EXTRA_BLOCKS + this.golem.getRandom().nextInt(MAX_EXTRA_BLOCKS - MIN_EXTRA_BLOCKS + 1);
        this.moveToTarget();
    }

    @Override
    public void stop() {
        this.golem.getNavigation().stop();
        this.golem.setState(CopperGolemState.IDLE);
        this.target = null;
        this.working = false;
        this.workTicks = 0;
        this.totalTicks = 0;
        this.extraBlocksRemaining = 0;
        this.cooldown = MIN_COOLDOWN + this.golem.getRandom().nextInt(MAX_COOLDOWN - MIN_COOLDOWN + 1);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (this.target == null) {
            return;
        }

        this.totalTicks++;
        this.golem.getLookControl().setLookAt(this.target.getX() + 0.5D, this.target.getY() + 0.25D, this.target.getZ() + 0.5D);

        if (!this.working && this.isInReach()) {
            this.working = true;
            this.golem.getNavigation().stop();
            this.golem.setState(WORK_STATE);
        }

        if (!this.working) {
            if (this.golem.getNavigation().isDone() || this.totalTicks % REPATH_INTERVAL == 0) {
                this.moveToTarget();
            }
            return;
        }

        this.workTicks++;

        if (this.workTicks >= WORK_DURATION) {
            this.clearSnow();
        }
    }

    private void clearSnow() {
        Level level = this.golem.level();
        BlockPos pos = this.target;

        if (level instanceof ServerLevel serverLevel && this.isValidTarget(level, pos)) {
            SnowMover.push(serverLevel, pos, this.golem);
        }

        this.target = null;
        this.advanceBatch();
    }

    private void advanceBatch() {
        if (this.extraBlocksRemaining <= 0) {
            return;
        }

        this.extraBlocksRemaining--;
        BlockPos next = this.findNearestSnow();

        if (next == null) {
            this.extraBlocksRemaining = 0;
            return;
        }

        this.target = next;
        this.totalTicks = 0;
        this.workTicks = 0;
        this.working = false;
        this.golem.setState(CopperGolemState.IDLE);
        this.moveToTarget();
    }

    private void moveToTarget() {
        this.golem.getNavigation().moveTo(this.target.getX() + 0.5D, this.target.getY(), this.target.getZ() + 0.5D, this.speed);
    }

    private boolean isInReach() {
        return this.golem.distanceToSqr(this.target.getX() + 0.5D, this.target.getY() + 0.5D, this.target.getZ() + 0.5D) <= REACH_SQR;
    }

    private BlockPos findNearestSnow() {
        Level level = this.golem.level();
        BlockPos origin = this.golem.blockPosition();
        List<BlockPos> candidates = new ArrayList<>();

        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-BATCH_RADIUS, -SEARCH_HEIGHT, -BATCH_RADIUS), origin.offset(BATCH_RADIUS, SEARCH_HEIGHT, BATCH_RADIUS))) {
            if (this.isValidTarget(level, pos)) {
                candidates.add(pos.immutable());
            }
        }

        candidates.sort(Comparator.comparingDouble(pos -> pos.distSqr(origin)));

        for (int i = 0; i < Math.min(candidates.size(), PATH_CHECKS); i++) {
            BlockPos candidate = candidates.get(i);
            var path = this.golem.getNavigation().createPath(candidate, 0);

            if (path != null && path.canReach()) {
                return candidate;
            }
        }

        return null;
    }

    private BlockPos findSnow() {
        Level level = this.golem.level();
        BlockPos origin = this.golem.blockPosition();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int i = 0; i < SEARCH_ATTEMPTS; i++) {
            int x = origin.getX() + this.golem.getRandom().nextInt(SEARCH_RADIUS * 2 + 1) - SEARCH_RADIUS;
            int y = origin.getY() + this.golem.getRandom().nextInt(SEARCH_HEIGHT * 2 + 1) - SEARCH_HEIGHT;
            int z = origin.getZ() + this.golem.getRandom().nextInt(SEARCH_RADIUS * 2 + 1) - SEARCH_RADIUS;
            cursor.set(x, y, z);

            if (!this.isValidTarget(level, cursor)) {
                continue;
            }

            BlockPos candidate = cursor.immutable();
            var path = this.golem.getNavigation().createPath(candidate, 0);

            if (path != null && path.canReach()) {
                return candidate;
            }
        }

        return null;
    }

    private boolean isValidTarget(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);

        if (!state.is(Blocks.SNOW)) {
            return false;
        }

        BlockState below = level.getBlockState(pos.below());
        return !below.isAir() && !this.isNaturalGround(below);
    }

    private boolean isNaturalGround(BlockState state) {
        return state.is(BlockTags.DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.DIRT)
                || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL)
                || state.is(Blocks.MYCELIUM)
                || state.is(Blocks.ROOTED_DIRT)
                || state.is(Blocks.DIRT_PATH)
                || state.is(Blocks.FARMLAND)
                || state.is(Blocks.MUD)
                || state.is(Blocks.MOSS_BLOCK);
    }
}
