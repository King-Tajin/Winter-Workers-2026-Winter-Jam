package com.king_tajin.winter_workers.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class SnowMover {
    private static final int MIN_PUSH_DISTANCE = 2;
    private static final int PUSH_DISTANCE_VARIANCE = 2;
    private static final double LATERAL_SPREAD = 3.0D;
    private static final int FALLBACK_RADIUS = 5;
    private static final int MAX_RISE = 2;
    private static final int ARC_POINTS = 8;
    private static final double ARC_BASE_HEIGHT = 0.55D;
    private static final double ARC_HEIGHT_PER_BLOCK = 0.16D;
    private static final int LANDING_PARTICLES = 5;
    private static final int SNOWBALL_THRESHOLD_LAYERS = 11;
    private static final int SNOWBALL_PUFF_PARTICLES = 6;

    public static void push(ServerLevel level, BlockPos pos, Entity pusher, boolean noSnowBalls) {
        BlockState state = level.getBlockState(pos);

        if (!state.is(Blocks.SNOW)) {
            return;
        }

        List<BlockPos> column = collectStack(level, pos);
        int layers = 0;

        for (BlockPos columnPos : column) {
            layers += level.getBlockState(columnPos).getValue(SnowLayerBlock.LAYERS);
        }

        Vec3 direction = new Vec3(pos.getX() + 0.5D - pusher.getX(), 0.0D, pos.getZ() + 0.5D - pusher.getZ());

        if (direction.lengthSqr() < 1.0E-4D) {
            direction = new Vec3(1.0D, 0.0D, 0.0D);
        }

        direction = direction.normalize();
        Vec3 perpendicular = new Vec3(-direction.z, 0.0D, direction.x);

        for (BlockPos columnPos : column) {
            level.destroyBlock(columnPos, false, pusher);
        }

        if (layers >= SNOWBALL_THRESHOLD_LAYERS) {
            dropSnowballs(level, pos, layers, noSnowBalls);
            return;
        }

        int forwardDistance = MIN_PUSH_DISTANCE + level.getRandom().nextInt(PUSH_DISTANCE_VARIANCE);
        double lateralOffset = (level.getRandom().nextDouble() - 0.5D) * LATERAL_SPREAD;
        Vec3 offset = direction.scale(forwardDistance).add(perpendicular.scale(lateralOffset));

        BlockPos targetPos = pos.offset((int) Math.round(offset.x), 0, (int) Math.round(offset.z));
        double originDistance = horizontalDistanceSqr(pos, pusher);
        Predicate<BlockPos> allowed = candidate -> (candidate.getX() != pos.getX() || candidate.getZ() != pos.getZ())
                && candidate.getY() - pos.getY() <= MAX_RISE
                && horizontalDistanceSqr(candidate, pusher) >= originDistance;

        BlockPos landing = findClosestValidPosition(level, targetPos, layers, allowed);

        if (landing == null) {
            dropSnowballs(level, pos, layers, noSnowBalls);
            return;
        }

        fillColumn(level, landing, layers, allowed, true);
        spawnArc(level, pos, landing);
    }

    private static List<BlockPos> collectStack(ServerLevel level, BlockPos pos) {
        BlockPos bottom = pos;

        while (level.getBlockState(bottom.below()).is(Blocks.SNOW)) {
            bottom = bottom.below();
        }

        List<BlockPos> column = new ArrayList<>();

        for (BlockPos cursor = bottom; level.getBlockState(cursor).is(Blocks.SNOW); cursor = cursor.above()) {
            column.add(cursor.immutable());
        }

        return column;
    }

    private static void spawnSnowballPuff(ServerLevel level, BlockPos pos, int layers) {
        double height = Math.max(0.5D, layers / (double) SnowLayerBlock.MAX_HEIGHT);

        level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5D, pos.getY() + height * 0.5D, pos.getZ() + 0.5D, SNOWBALL_PUFF_PARTICLES, 0.25D, height * 0.4D, 0.25D, 0.02D);
    }

    private static void dropSnowballs(ServerLevel level, BlockPos pos, int count, boolean noSnowBalls) {
        spawnSnowballPuff(level, pos, count);

        if (noSnowBalls) {
            return;
        }

        ItemStack snowballs = new ItemStack(Items.SNOWBALL, count);

        while (!snowballs.isEmpty()) {
            Block.popResource(level, pos, snowballs.split(snowballs.getMaxStackSize()));
        }
    }

    private static double horizontalDistanceSqr(BlockPos pos, Entity entity) {
        double x = pos.getX() + 0.5D - entity.getX();
        double z = pos.getZ() + 0.5D - entity.getZ();
        return x * x + z * z;
    }

    private static void spawnArc(ServerLevel level, BlockPos from, BlockPos to) {
        Vec3 start = new Vec3(from.getX() + 0.5D, from.getY() + 0.4D, from.getZ() + 0.5D);
        Vec3 end = new Vec3(to.getX() + 0.5D, to.getY() + 0.4D, to.getZ() + 0.5D);
        double distance = start.distanceTo(end);

        if (distance < 1.0D) {
            return;
        }

        double height = ARC_BASE_HEIGHT + distance * ARC_HEIGHT_PER_BLOCK;

        for (int i = 0; i <= ARC_POINTS; i++) {
            double t = (double) i / ARC_POINTS;
            double x = start.x + (end.x - start.x) * t;
            double y = start.y + (end.y - start.y) * t + Math.sin(Math.PI * t) * height;
            double z = start.z + (end.z - start.z) * t;

            level.sendParticles(ParticleTypes.SNOWFLAKE, x, y, z, 1, 0.03D, 0.03D, 0.03D, 0.0D);
        }

        level.sendParticles(ParticleTypes.SNOWFLAKE, end.x, end.y + 0.1D, end.z, LANDING_PARTICLES, 0.2D, 0.1D, 0.2D, 0.01D);
    }

    private static BlockPos findClosestValidPosition(ServerLevel level, BlockPos center, int layersNeeded, Predicate<BlockPos> allowed) {
        BlockPos closestPos = null;
        double closestDistance = Double.MAX_VALUE;

        for (int x = -FALLBACK_RADIUS; x <= FALLBACK_RADIUS; x++) {
            for (int y = -FALLBACK_RADIUS; y <= FALLBACK_RADIUS; y++) {
                for (int z = -FALLBACK_RADIUS; z <= FALLBACK_RADIUS; z++) {
                    BlockPos checkPos = center.offset(x, y, z);
                    double distance = center.distSqr(checkPos);

                    if (distance >= closestDistance || !allowed.test(checkPos)) {
                        continue;
                    }

                    if (fillColumn(level, checkPos, layersNeeded, allowed, false) >= layersNeeded) {
                        closestPos = checkPos;
                        closestDistance = distance;
                    }
                }
            }
        }

        return closestPos;
    }

    private static boolean isSupport(BlockState state) {
        if (state.is(Blocks.SNOW)) {
            return state.getValue(SnowLayerBlock.LAYERS) >= SnowLayerBlock.MAX_HEIGHT;
        }

        return state.isSolidRender() || state.is(Blocks.SNOW_BLOCK);
    }

    private static int fillColumn(ServerLevel level, BlockPos start, int layers, Predicate<BlockPos> allowed, boolean apply) {
        int placed = 0;
        boolean stackedOnFull = false;
        BlockPos cursor = start;

        while (placed < layers && allowed.test(cursor)) {
            BlockState current = level.getBlockState(cursor);
            int existing;

            if (current.is(Blocks.SNOW)) {
                existing = current.getValue(SnowLayerBlock.LAYERS);
            } else if (current.isAir() && (stackedOnFull || isSupport(level.getBlockState(cursor.below())))) {
                existing = 0;
            } else {
                break;
            }

            int add = Math.min(layers - placed, SnowLayerBlock.MAX_HEIGHT - existing);

            if (add > 0 && apply) {
                level.setBlock(cursor, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, existing + add), 3);
            }

            placed += add;
            stackedOnFull = existing + add >= SnowLayerBlock.MAX_HEIGHT;
            cursor = cursor.above();
        }

        return placed;
    }
}
