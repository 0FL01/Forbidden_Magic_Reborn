package com.reborn.forbidden.blocks;

import com.reborn.forbidden.registry.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/** Small crooked tree for tainted saplings: trunk plus a two-layer canopy. */
public final class TaintedTree {

    private TaintedTree() {
    }

    public static boolean generate(World world, BlockPos base, Random rand) {
        int height = 5 + rand.nextInt(3);
        Block log = ModBlocks.taintLog;
        Block leaves = ModBlocks.taintLeaves;
        if (log == null || leaves == null) {
            return false;
        }

        for (int y = 1; y <= height + 2; y++) {
            if (!world.isAirBlock(base.up(y))) {
                return false;
            }
        }

        world.setBlockToAir(base);
        for (int y = 0; y < height; y++) {
            world.setBlockState(base.up(y), log.getDefaultState(), 2);
        }

        int top = height;
        for (int dy = -1; dy <= 2; dy++) {
            int radius = dy <= 0 ? 2 : (dy == 1 ? 2 : 1);
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) == radius && Math.abs(dz) == radius && rand.nextInt(3) == 0) {
                        continue;
                    }
                    BlockPos target = base.add(dx, top + dy, dz);
                    if (world.isAirBlock(target)) {
                        world.setBlockState(target, leaves.getDefaultState(), 2);
                    }
                }
            }
        }
        return true;
    }
}
