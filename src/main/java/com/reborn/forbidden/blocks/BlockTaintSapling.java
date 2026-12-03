package com.reborn.forbidden.blocks;

import com.reborn.forbidden.registry.ModBlocks;

import net.minecraft.block.BlockBush;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/** Tainted sapling: grows the crooked taint tree when the light is good. */
public class BlockTaintSapling extends BlockBush implements IGrowable {

    public BlockTaintSapling() {
        setHardness(0.0F);
        setSoundType(SoundType.PLANT);
    }

    @Override
    protected boolean canSustainBush(IBlockState state) {
        return state.getBlock() == Blocks.GRASS || state.getBlock() == Blocks.DIRT
                || state.getBlock() == Blocks.FARMLAND || state.getBlock() == ModBlocks.taintStone
                || state.getBlock() == Blocks.NETHERRACK;
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
        if (world.isRemote) {
            return;
        }
        super.updateTick(world, pos, state, rand);
        if (world.getBlockState(pos).getBlock() != this || world.getLightFromNeighbors(pos) < 9 || rand.nextInt(7) != 0) {
            return;
        }
        if (TaintedTree.generate(world, pos, rand)) {
            world.playEvent(2005, pos, 0);
        }
    }

    @Override
    public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) {
        return true;
    }

    @Override
    public boolean canUseBonemeal(World world, Random rand, BlockPos pos, IBlockState state) {
        return true;
    }

    @Override
    public void grow(World world, Random rand, BlockPos pos, IBlockState state) {
        if (TaintedTree.generate(world, pos, rand)) {
            world.playEvent(2005, pos, 0);
        }
    }
}
