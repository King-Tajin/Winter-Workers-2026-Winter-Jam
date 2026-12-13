package com.king_tajin.winter_workers.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class SnowMover {
    private static final int MIN_PUSH_DISTANCE = 2;
    private static final int PUSH_DISTANCE_VARIANCE = 2;
    private static final double LATERAL_SPREAD = 3.0D;
    private static final int FALLBACK_RADIUS = 5;
    private static final int MAX_LAYERS = 8;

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

        int remaining = tryPlaceSnowLayers(level, targetPos, layers);

        if (remaining > 0) {
            BlockPos validPos = findClosestValidPosition(level, targetPos, remaining);

            if (validPos != null) {
                remaining = tryPlaceSnowLayers(level, validPos, remaining);
            }
        }

        if (remaining > 0) {
            tryPlaceSnowLayers(level, pos, remaining);
        }
    }

    private static BlockPos findClosestValidPosition(ServerLevel level, BlockPos center, int layersNeeded) {
        BlockPos closestPos = null;
        double closestDistance = Double.MAX_VALUE;

        for (int x = -FALLBACK_RADIUS; x <= FALLBACK_RADIUS; x++) {
            for (int y = -FALLBACK_RADIUS; y <= FALLBACK_RADIUS; y++) {
                for (int z = -FALLBACK_RADIUS; z <= FALLBACK_RADIUS; z++) {
                    BlockPos checkPos = center.offset(x, y, z);
                    double distance = center.distSqr(checkPos);

                    if (distance >= closestDistance) {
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

    private static int tryPlaceSnowLayers(ServerLevel level, BlockPos pos, int layersToAdd) {
        for (int yOffset = 0; yOffset >= -1; yOffset--) {
            int remaining = tryPlaceSnowLayersAtExactPos(level, pos.offset(0, yOffset, 0), layersToAdd);

            if (remaining < layersToAdd) {
                return remaining;
            }
        }

        return tryPlaceSnowLayersAtExactPos(level, pos.above(), layersToAdd);
    }

    private static int tryPlaceSnowLayersAtExactPos(ServerLevel level, BlockPos pos, int layersToAdd) {
        BlockState currentState = level.getBlockState(pos);
        BlockState belowState = level.getBlockState(pos.below());

        if (currentState.is(Blocks.SNOW)) {
            int currentLayers = currentState.getValue(SnowLayerBlock.LAYERS);
            int layersToPlace = Math.min(layersToAdd, MAX_LAYERS - currentLayers);

            if (layersToPlace > 0) {
                level.setBlock(pos, currentState.setValue(SnowLayerBlock.LAYERS, currentLayers + layersToPlace), 3);
                return layersToAdd - layersToPlace;
            }

            return layersToAdd;
        }

        if (currentState.isAir() && (belowState.isSolidRender() || belowState.is(Blocks.SNOW_BLOCK))) {
            int layersToPlace = Math.min(layersToAdd, MAX_LAYERS);
            level.setBlock(pos, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, layersToPlace), 3);
            return layersToAdd - layersToPlace;
        }

        return layersToAdd;
    }
}
