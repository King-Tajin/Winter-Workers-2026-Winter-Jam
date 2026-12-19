package com.king_tajin.winter_workers.ai;

import com.king_tajin.winter_workers.WorkerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.animal.golem.CopperGolemState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

public class ClearSnowGoal extends Goal {
    private static final CopperGolemState WORK_STATE = CopperGolemState.GETTING_ITEM;
    private static final int SEARCH_RADIUS = 16;
    private static final int BATCH_RADIUS = 8;
    private static final int PATH_CHECKS = 6;
    private static final int MIN_EXTRA_BLOCKS = 1;
    private static final int MAX_EXTRA_BLOCKS = 3;
    private static final int MIN_EXTRA_BLOCKS_PER_FORTUNE_LEVEL = 2;
    private static final int MAX_EXTRA_BLOCKS_PER_FORTUNE_LEVEL = 3;
    private static final int SEARCH_HEIGHT = 4;
    private static final int START_CHANCE = 4;
    private static final int MIN_COOLDOWN = 48;
    private static final int MIN_SEARCH_RETRY = 15;
    private static final int MAX_SEARCH_RETRY = 40;
    private static final int MAX_COOLDOWN = 86;
    private static final int WORK_DURATION = 40;
    private static final int MIN_WORK_DURATION = 15;
    private static final int WORK_REDUCTION_PER_LEVEL = 5;
    private static final int GIVE_UP_TICKS = 120;
    private static final int REPATH_INTERVAL = 20;
    private static final double REACH_SQR = 4.0D;
    private static final int BREAK_STAGES = 10;

    private final CopperGolem golem;
    private final double speed;

    private BlockPos target;
    private int cooldown;
    private int searchCooldown;
    private int totalTicks;
    private int workTicks;
    private int workDuration = WORK_DURATION;
    private int extraBlocksRemaining;
    private int breakProgress = -1;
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

        if (this.searchCooldown > 0) {
            this.searchCooldown--;
            return false;
        }

        if (this.golem.getRandom().nextInt(START_CHANCE) != 0) {
            return false;
        }

        this.target = this.findNearestSnow(SEARCH_RADIUS);

        if (this.target == null) {
            this.searchCooldown = MIN_SEARCH_RETRY + this.golem.getRandom().nextInt(MAX_SEARCH_RETRY - MIN_SEARCH_RETRY + 1);
            return false;
        }

        return true;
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
        int fortune = this.getEnchantmentLevel(Enchantments.FORTUNE);
        int minExtra = MIN_EXTRA_BLOCKS + fortune * MIN_EXTRA_BLOCKS_PER_FORTUNE_LEVEL;
        int maxExtra = MAX_EXTRA_BLOCKS + fortune * MAX_EXTRA_BLOCKS_PER_FORTUNE_LEVEL;
        this.extraBlocksRemaining = minExtra + this.golem.getRandom().nextInt(maxExtra - minExtra + 1);
        this.moveToTarget();
    }

    @Override
    public void stop() {
        this.clearBreakProgress();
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
            this.workDuration = this.computeWorkDuration();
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
        this.updateBreakProgress();

        if (this.workTicks >= this.workDuration) {
            this.clearSnow();
        }
    }

    @SuppressWarnings("resource")
    private void updateBreakProgress() {
        int progress = Math.min(BREAK_STAGES - 1, this.workTicks * BREAK_STAGES / this.workDuration);

        if (progress == this.breakProgress) {
            return;
        }

        this.breakProgress = progress;
        this.golem.level().destroyBlockProgress(this.golem.getId(), this.target, progress);
    }

    @SuppressWarnings("resource")
    private void clearBreakProgress() {
        if (this.breakProgress >= 0 && this.target != null) {
            this.golem.level().destroyBlockProgress(this.golem.getId(), this.target, -1);
        }

        this.breakProgress = -1;
    }

    private int computeWorkDuration() {
        int level = this.getEnchantmentLevel(Enchantments.EFFICIENCY);
        return Math.max(MIN_WORK_DURATION, WORK_DURATION - level * WORK_REDUCTION_PER_LEVEL);
    }

    @SuppressWarnings("resource")
    private int getEnchantmentLevel(ResourceKey<Enchantment> key) {
        ItemStack tool = this.golem.getMainHandItem();
        Optional<? extends Holder<Enchantment>> enchantment = this.golem.level().registryAccess().get(key);

        if (tool.isEmpty() || enchantment.isEmpty()) {
            return 0;
        }

        return tool.getEnchantmentLevel(enchantment.get());
    }

    private void clearSnow() {
        Level level = this.golem.level();
        BlockPos pos = this.target;

        this.clearBreakProgress();

        if (level instanceof ServerLevel serverLevel && this.isValidTarget(level, pos)) {
            SnowMover.push(serverLevel, pos, this.golem, this.getEnchantmentLevel(Enchantments.VANISHING_CURSE) > 0);
        }

        this.target = null;
        this.advanceBatch();
    }

    private void advanceBatch() {
        if (this.extraBlocksRemaining <= 0) {
            return;
        }

        this.extraBlocksRemaining--;
        BlockPos next = this.findNearestSnow(BATCH_RADIUS);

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

    private BlockPos findNearestSnow(int radius) {
        Level level = this.golem.level();
        BlockPos origin = this.golem.blockPosition();
        List<BlockPos> candidates = new ArrayList<>();

        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, -SEARCH_HEIGHT, -radius), origin.offset(radius, SEARCH_HEIGHT, radius))) {
            if (this.isValidTarget(level, pos)) {
                candidates.add(pos.immutable());
            }
        }

        candidates.sort(Comparator.comparingDouble(pos -> pos.distSqr(origin)));

        for (int i = 0; i < Math.min(candidates.size(), PATH_CHECKS); i++) {
            BlockPos candidate = candidates.get(i);
            var path = this.golem.getNavigation().createPath(candidate, 1);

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
        return !below.isAir() && !WorkerConfig.isNaturalGround(below);
    }
}
