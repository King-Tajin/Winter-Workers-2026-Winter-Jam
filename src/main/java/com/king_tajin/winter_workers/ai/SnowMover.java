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

import java.util.function.Predicate;

public class SnowMover {
    private static final int MIN_PUSH_DISTANCE = 2;
    private static final int PUSH_DISTANCE_VARIANCE = 2;
    private static final double LATERAL_SPREAD = 3.0D;
    private static final int FALLBACK_RADIUS = 5;
    private static final int MAX_LAYERS = 8;
    private static final int MAX_RISE = 2;
    private static final int ARC_POINTS = 8;
    private static final double ARC_BASE_HEIGHT = 0.55D;
    private static final double ARC_HEIGHT_PER_BLOCK = 0.16D;
    private static final int LANDING_PARTICLES = 3;

    private record Placement(int remaining, BlockPos pos) {
    }

    public static void push(ServerLevel level, BlockPos pos, Entity pusher) {
        BlockState state = level.getBlockState(pos);

        if (!state.is(Blocks.SNOW)) {
            return;
        }

        int layers = state.getValue(SnowLayerBlock.LAYERS);

        Vec3 direction = new Vec3(pos.getX() + 0.5D - pusher.getX(), 0.0D, pos.getZ() + 0.5D - pusher.getZ());

        if (direction.lengthSqr() < 1.0E-4D) {
            direction = new Vec3(1.0D, 0.0D, 0.0D);
        }

        direction = direction.normalize();
        Vec3 perpendicular = new Vec3(-direction.z, 0.0D, direction.x);

        level.destroyBlock(pos, false, pusher);

        int forwardDistance = MIN_PUSH_DISTANCE + level.getRandom().nextInt(PUSH_DISTANCE_VARIANCE);
        double lateralOffset = (level.getRandom().nextDouble() - 0.5D) * LATERAL_SPREAD;
        Vec3 offset = direction.scale(forwardDistance).add(perpendicular.scale(lateralOffset));

        BlockPos targetPos = pos.offset((int) Math.round(offset.x), 0, (int) Math.round(offset.z));
        BlockPos landing = null;
        double originDistance = horizontalDistanceSqr(pos, pusher);
        Predicate<BlockPos> allowed = candidate -> !candidate.equals(pos)
                && candidate.getY() - pos.getY() <= MAX_RISE
                && horizontalDistanceSqr(candidate, pusher) >= originDistance;

        Placement placement = tryPlaceSnowLayers(level, targetPos, layers, allowed);
        int remaining = placement.remaining;

        if (placement.pos != null) {
            landing = placement.pos;
        }

        if (remaining > 0) {
            BlockPos validPos = findClosestValidPosition(level, targetPos, remaining, allowed);

            if (validPos != null) {
                placement = tryPlaceSnowLayers(level, validPos, remaining, allowed);
                remaining = placement.remaining;

                if (placement.pos != null) {
                    landing = placement.pos;
                }
            }
        }

        if (remaining > 0) {
            Block.popResource(level, pos, new ItemStack(Items.SNOWBALL, remaining));
        }

        if (landing != null) {
            spawnArc(level, pos, landing);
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

                    BlockState currentState = level.getBlockState(checkPos);
                    BlockState belowState = level.getBlockState(checkPos.below());
                    boolean canPlace = false;

                    if (currentState.is(Blocks.SNOW)) {
                        int currentLayers = currentState.getValue(SnowLayerBlock.LAYERS);
                        canPlace = currentLayers + layersNeeded <= MAX_LAYERS;
                    } else if (currentState.isAir() && (belowState.isSolidRender() || belowState.is(Blocks.SNOW_BLOCK))) {
                        canPlace = true;
                    }

                    if (canPlace) {
                        closestPos = checkPos;
                        closestDistance = distance;
                    }
                }
            }
        }

        return closestPos;
    }

    private static Placement tryPlaceSnowLayers(ServerLevel level, BlockPos pos, int layersToAdd, Predicate<BlockPos> allowed) {
        for (int yOffset = 0; yOffset >= -1; yOffset--) {
            Placement placement = tryPlaceSnowLayersAtExactPos(level, pos.offset(0, yOffset, 0), layersToAdd, allowed);

            if (placement.remaining < layersToAdd) {
                return placement;
            }
        }

        return tryPlaceSnowLayersAtExactPos(level, pos.above(), layersToAdd, allowed);
    }

    private static Placement tryPlaceSnowLayersAtExactPos(ServerLevel level, BlockPos pos, int layersToAdd, Predicate<BlockPos> allowed) {
        if (!allowed.test(pos)) {
            return new Placement(layersToAdd, null);
        }

        BlockState currentState = level.getBlockState(pos);
        BlockState belowState = level.getBlockState(pos.below());

        if (currentState.is(Blocks.SNOW)) {
            int currentLayers = currentState.getValue(SnowLayerBlock.LAYERS);
            int layersToPlace = Math.min(layersToAdd, MAX_LAYERS - currentLayers);

            if (layersToPlace > 0) {
                level.setBlock(pos, currentState.setValue(SnowLayerBlock.LAYERS, currentLayers + layersToPlace), 3);
                return new Placement(layersToAdd - layersToPlace, pos.immutable());
            }

            return new Placement(layersToAdd, null);
        }

        if (currentState.isAir() && (belowState.isSolidRender() || belowState.is(Blocks.SNOW_BLOCK))) {
            int layersToPlace = Math.min(layersToAdd, MAX_LAYERS);
            level.setBlock(pos, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, layersToPlace), 3);
            return new Placement(layersToAdd - layersToPlace, pos.immutable());
        }

        return new Placement(layersToAdd, null);
    }
}
