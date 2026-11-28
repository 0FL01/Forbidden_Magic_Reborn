package com.reborn.forbidden.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/**
 * Block of Nether Star: nine stars compressed into one cube.
 *
 * Overrides isBeaconBase because that is the only hook the beacon checks; without
 * it the beacon only accepts the four vanilla mineral blocks.
 */
public class BlockStarBlock extends Block {

    public BlockStarBlock() {
        super(Material.ROCK);
        setHardness(3.0F);
        setResistance(10.0F);
        setSoundType(SoundType.METAL);
        setLightLevel(0.6F);
    }

    @Override
    public boolean isBeaconBase(IBlockAccess world, BlockPos pos, BlockPos beaconPos) {
        return true;
    }
}
