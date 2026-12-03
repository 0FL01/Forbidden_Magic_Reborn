package com.reborn.forbidden.blocks;

import com.reborn.forbidden.registry.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Taint stone: the smooth variety. */
public class BlockTaintStone extends Block {

    public BlockTaintStone() {
        super(Material.ROCK);
        setHardness(2.0F);
        setResistance(10.0F);
        setSoundType(SoundType.STONE);
        setHarvestLevel("pickaxe", 0);
    }

    /** Older worlds may still contain bricks stored as damage 1 on the smooth stone item. */
    public static class StoneItem extends ItemBlock {
        public StoneItem(Block block) {
            super(block);
        }

        @Override
        public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumFacing side,
                                    float hitX, float hitY, float hitZ, IBlockState state) {
            if (stack.getMetadata() == 1) {
                ItemBlock bricks = (ItemBlock) Item.getItemFromBlock(ModBlocks.taintBrick);
                return bricks.placeBlockAt(stack, player, world, pos, side, hitX, hitY, hitZ,
                        ModBlocks.taintBrick.getDefaultState());
            }
            return super.placeBlockAt(stack, player, world, pos, side, hitX, hitY, hitZ, state);
        }
    }
}
