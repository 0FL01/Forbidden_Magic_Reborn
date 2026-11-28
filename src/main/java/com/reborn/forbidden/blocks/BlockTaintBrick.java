package com.reborn.forbidden.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

/** Taint stone bricks, cut from the smooth variety. */
public class BlockTaintBrick extends Block {

    public BlockTaintBrick() {
        super(Material.ROCK);
        setHardness(2.0F);
        setResistance(10.0F);
        setSoundType(SoundType.STONE);
        setHarvestLevel("pickaxe", 0);
    }
}
