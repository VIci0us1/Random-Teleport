package com.example.randomteleport;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Picks a random column within the configured radius and finds a safe Y to stand
 * on there: solid ground, no hazards, breathable space, and (optionally) not water.
 * Handles ceiling dimensions (e.g. the Nether) by scanning downward instead of
 * trusting the surface heightmap.
 */
public final class SafeLocationFinder {

    private static final Set<Block> HAZARDS = Set.of(
            Blocks.LAVA, Blocks.FIRE, Blocks.SOUL_FIRE, Blocks.MAGMA_BLOCK, Blocks.CACTUS,
            Blocks.POWDER_SNOW, Blocks.CAMPFIRE, Blocks.SOUL_CAMPFIRE, Blocks.SWEET_BERRY_BUSH,
            Blocks.WITHER_ROSE, Blocks.POINTED_DRIPSTONE);

    private SafeLocationFinder() {
    }

    /** Try up to max-attempts random columns; return the first safe spot, or null. */
    public static BlockPos findSafeLocation(ServerLevel level) {
        int attempts = RtpConfig.getMaxAttempts();
        for (int i = 0; i < attempts; i++) {
            BlockPos candidate = randomColumn();
            BlockPos safe = resolveSafeY(level, candidate.getX(), candidate.getZ());
            if (safe != null) {
                return safe;
            }
        }
        return null;
    }

    private static BlockPos randomColumn() {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        double angle = rng.nextDouble() * Math.PI * 2.0;
        double distance = RtpConfig.getMinRadius()
                + rng.nextDouble() * (RtpConfig.getMaxRadius() - RtpConfig.getMinRadius());
        int x = RtpConfig.getCenterX() + (int) Math.round(Math.cos(angle) * distance);
        int z = RtpConfig.getCenterZ() + (int) Math.round(Math.sin(angle) * distance);
        return new BlockPos(x, 0, z);
    }

    private static BlockPos resolveSafeY(ServerLevel level, int x, int z) {
        // Make sure the chunk is loaded before we read blocks from it.
        level.getChunk(x >> 4, z >> 4);

        if (level.dimensionType().hasCeiling()) {
            // Roofed dimensions have no meaningful surface; scan down for a pocket.
            for (int y = 120; y > 5; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                if (isStandable(level, pos)) {
                    return pos;
                }
            }
            return null;
        }

        int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos pos = new BlockPos(x, surfaceY, z);
        return isStandable(level, pos) ? pos : null;
    }

    private static boolean isStandable(ServerLevel level, BlockPos pos) {
        BlockState ground = level.getBlockState(pos.below());
        BlockState feet = level.getBlockState(pos);
        BlockState head = level.getBlockState(pos.above());

        if (!ground.blocksMotion()) {
            return false;
        }
        if (HAZARDS.contains(ground.getBlock()) || HAZARDS.contains(feet.getBlock())) {
            return false;
        }

        // Any fluid that isn't water is unsafe; water is only OK if allowed in config.
        if (!ground.getFluidState().isEmpty() || !feet.getFluidState().isEmpty()) {
            boolean groundIsWater = ground.getFluidState().is(FluidTags.WATER);
            boolean feetIsWater = feet.getFluidState().is(FluidTags.WATER);
            if (!ground.getFluidState().isEmpty() && !groundIsWater) {
                return false;
            }
            if (!feet.getFluidState().isEmpty() && !feetIsWater) {
                return false;
            }
            if (!RtpConfig.allowWaterLanding()) {
                return false;
            }
        }

        // Feet and head must be free space to stand.
        return !feet.blocksMotion() && !head.blocksMotion();
    }
}
