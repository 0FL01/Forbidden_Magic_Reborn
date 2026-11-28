package com.reborn.forbidden.blocks;

import com.reborn.forbidden.registry.ModBlocks;
import com.reborn.forbidden.registry.ModItems;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/** Tainted leaves. One in twenty yields a taint fruit. */
public class BlockTaintLeaves extends BlockLeaves {

    public BlockTaintLeaves() {
        setHardness(0.2F);
        // The original used the taint block's step sound (FOREVA maps that to
        // SoundType.GROUND) — not the plant sound of vanilla leaves.
        setSoundType(SoundType.GROUND);
        // Original: setLightOpacity(0) — light passes through untouched.
        setLightOpacity(0);
        // Unlike vanilla leaves these never wither: the tree must survive on its
        // own, so the state is pinned to persistent / no decay check.
        setDefaultState(blockState.getBaseState()
                .withProperty(CHECK_DECAY, Boolean.FALSE)
                .withProperty(DECAYABLE, Boolean.FALSE));
    }

    /**
     * The original 1.7.10 block tied isOpaqueCube to the vanilla leaves block
     * (see-through under fancy graphics). 1.12.2's BlockLeaves goes opaque in
     * fast graphics, which turns the transparent gaps black and culls the
     * faces behind it — pin the block to always-transparent so it reads as
     * leaves under every video setting.
     */
    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    /** Original: when transparent, every face renders (no leaf-leaf culling). */
    @Override
    public boolean shouldSideBeRendered(IBlockState state, IBlockAccess world,
                                        BlockPos pos, net.minecraft.util.EnumFacing side) {
        return true;
    }

    @Override
    protected net.minecraft.block.state.BlockStateContainer createBlockState() {
        return new net.minecraft.block.state.BlockStateContainer(this, CHECK_DECAY, DECAYABLE);
    }

    /**
     * BlockLeaves declares neither of these: only its concrete subclasses
     * (BlockOldLeaf / BlockNewLeaf) do. Block's defaults throw
     * "Don't know how to convert ... back into data" as soon as the state
     * carries properties, which is exactly what the registry callback hit.
     * Bit layout copied from vanilla: 0x4 = persistent, 0x8 = check decay.
     */
    /** Old worlds may carry any of the four combinations; all collapse to the
     *  persistent shape so nothing ever starts decaying after this update. */
    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState();
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return 0;
    }

    @Override
    public BlockPlanks.EnumType getWoodType(int meta) {
        return BlockPlanks.EnumType.OAK;
    }

    /**
     * BlockLeaves returns SOLID when fancy graphics is off
     * (field_185686_c == false), which draws the transparent gaps in the leaf
     * texture as opaque black. Pin the cutout layer so the sprite always looks
     * the same regardless of the video settings.
     */
    @Override
    public net.minecraft.util.BlockRenderLayer getRenderLayer() {
        return net.minecraft.util.BlockRenderLayer.CUTOUT_MIPPED;
    }

    /**
     * Shears do not guarantee a leaf block in the original: they behave like a
     * normal break, which only rolls the sapling / fruit chances below.
     */
    @Override
    public boolean isShearable(ItemStack item, IBlockAccess world, BlockPos pos) {
        return false;
    }

    @Override
    public net.minecraft.util.NonNullList<ItemStack> onSheared(ItemStack item, IBlockAccess world,
                                                               BlockPos pos, int fortune) {
        return NonNullList.create();
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos,
                         IBlockState state, int fortune) {
        Random rand = world instanceof World ? ((World) world).rand : RANDOM;
        if (rand.nextInt(20) == 0) {
            drops.add(new ItemStack(ModItems.taintFruit));
        }
        if (rand.nextInt(40) == 0) {
            Item sapling = Item.getItemFromBlock(ModBlocks.taintSapling);
            if (sapling != null) {
                drops.add(new ItemStack(sapling));
            }
        }
    }
}
