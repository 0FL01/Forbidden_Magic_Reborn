package com.reborn.forbidden.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

/**
 * Tainted log. Kept as a plain block: the 1.7.10 original rotated around its
 * axis, but a fixed orientation keeps the model set to one cube and the block
 * still smelts into sixfold coal.
 */
public class BlockTaintLog extends Block {

    public BlockTaintLog() {
        super(Material.WOOD);
        setHardness(2.0F);
        setSoundType(SoundType.WOOD);
        setHarvestLevel("axe", 0);
    }
}
