package com.reborn.forbidden.blocks;

import com.reborn.forbidden.registry.ModBlocks;

import net.minecraft.block.BlockBush;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Umbral Rose: the single-block flower, separate from the two-block bush.
 *
 * The original mod never hands these out directly - rose bushes slowly seed
 * them into the surrounding ground, and one flower crafts into two shadow ink.
 */
public class BlockInkFlower extends BlockBush {

    public BlockInkFlower() {
        setHardness(0.0F);
        setSoundType(SoundType.PLANT);
        setTickRandomly(true);
    }

    @Override
    protected boolean canSustainBush(IBlockState state) {
        return state.getBlock() == Blocks.GRASS || state.getBlock() == Blocks.DIRT
                || state.getBlock() == Blocks.FARMLAND || state.getBlock() == ModBlocks.taintStone;
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
        if (world.isRemote || rand.nextInt(8) != 0) {
            return;
        }
        spread(world, pos, rand);
    }

    /**
     * Port of the original spreadFlowers: stop once ten roses already share the
     * 5x5x3 block around the source, then take four off-by-one hops and plant
     * wherever the walk ends up.
     */
    public static void spread(World world, BlockPos origin, Random rand) {
        int budget = 10;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (world.getBlockState(origin.add(dx, dy, dz)).getBlock() == ModBlocks.inkFlower) {
                        if (--budget <= 0) {
                            return;
                        }
                    }
                }
            }
        }

        BlockPos cursor = origin;
        BlockPos candidate = offset(origin, rand);
        for (int attempt = 0; attempt < 4; attempt++) {
            if (isFreeSpot(world, candidate)) {
                cursor = candidate;
            }
            candidate = offset(cursor, rand);
        }
        if (isFreeSpot(world, candidate)) {
            world.setBlockState(candidate, ModBlocks.inkFlower.getDefaultState(), 2);
        }
    }

    private static boolean isFreeSpot(World world, BlockPos pos) {
        return ModBlocks.inkFlower != null
                && world.isAirBlock(pos)
                && ModBlocks.inkFlower.canBlockStay(world, pos, ModBlocks.inkFlower.getDefaultState());
    }

    private static BlockPos offset(BlockPos pos, Random rand) {
        return pos.add(rand.nextInt(3) - 1, rand.nextInt(2) - rand.nextInt(2), rand.nextInt(3) - 1);
    }
}
