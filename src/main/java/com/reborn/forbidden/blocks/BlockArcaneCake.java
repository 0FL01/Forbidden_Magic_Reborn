package com.reborn.forbidden.blocks;

import com.reborn.forbidden.registry.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Arcane Cake. Twelve slices, each restoring one hunger shank, and it grows a
 * slice back every second once it has been bitten into. The last slice can never
 * be eaten, so the cake repairs itself forever unless it is broken.
 *
 * <p>It cannot be carried: breaking it drops nothing, silk touch included, and
 * there is no recipe to turn it back into an item. Removing it takes a block
 * substitution (Thaumcraft's Exchange focus) or a block mover.
 */
public class BlockArcaneCake extends Block {

    public static final PropertyInteger BITES = PropertyInteger.create("bites", 0, 11);

    /** Slices in a whole cake. The last one is never edible. */
    private static final int MAX_BITES = 12;
    /** One slice back per second, only while the cake is bitten. */
    private static final int REPAIR_TICKS = 20;

    private static final float THICK = 0.0625F;

    public BlockArcaneCake() {
        super(Material.CAKE);
        // Repairs are scheduled by hand after a bite; random ticks would make it
        // take minutes per slice and would also run on untouched cakes.
        setTickRandomly(false);
        setHardness(0.5F);
        setSoundType(net.minecraft.block.SoundType.CLOTH);
        setDefaultState(blockState.getBaseState().withProperty(BITES, 0));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, BITES);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(BITES);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(BITES, Math.min(11, Math.max(0, meta)));
    }

    /** The twelve bites are drawn with vanilla's seven cake shapes. */
    private static float leftEdge(int bites) {
        int stage = Math.round(bites * 6.0F / 11.0F);
        return (1 + stage) / 16.0F;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        float left = leftEdge(state.getValue(BITES));
        return new AxisAlignedBB(left, 0.0D, THICK, 1.0D - THICK, 0.5D, 1.0D - THICK);
    }

    @Nullable
    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        float left = leftEdge(state.getValue(BITES));
        return new AxisAlignedBB(left, 0.0D, THICK, 1.0D - THICK, 0.5D - THICK, 1.0D - THICK);
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        eatSlice(world, pos, state, player);
        return true;
    }

    /** The original also eats on left click, so punching the cake feeds you. */
    @Override
    public void onBlockClicked(World world, BlockPos pos, EntityPlayer player) {
        eatSlice(world, pos, world.getBlockState(pos), player);
    }

    private void eatSlice(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        if (world.isRemote || state.getBlock() != this) {
            return;
        }
        int bites = state.getValue(BITES);
        // Never eat the final slice: the cake has to stay to repair itself.
        if (bites >= MAX_BITES - 1) {
            return;
        }
        if (!player.canEat(false)) {
            return;
        }
        // addStats(2, 1.0F) is one hunger shank, which is what the cake is worth.
        player.getFoodStats().addStats(2, 1.0F);
        world.setBlockState(pos, state.withProperty(BITES, bites + 1), 2);
        world.scheduleUpdate(pos, this, REPAIR_TICKS);
        world.playSound(null, pos, net.minecraft.init.SoundEvents.ENTITY_GENERIC_EAT,
                SoundCategory.PLAYERS, 0.5F, world.rand.nextFloat() * 0.1F + 0.9F);
    }

    /** Scheduled one second after a bite: restore one slice, then chain again. */
    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
        int bites = state.getValue(BITES);
        if (bites <= 0) {
            return;
        }
        int repaired = bites - 1;
        world.setBlockState(pos, state.withProperty(BITES, repaired), 2);
        if (repaired > 0) {
            world.scheduleUpdate(pos, this, REPAIR_TICKS);
        }
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos pos) {
        return super.canPlaceBlockAt(world, pos) && canBlockStay(world, pos);
    }

    private boolean canBlockStay(World world, BlockPos pos) {
        return world.getBlockState(pos.down()).getMaterial().isSolid();
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos fromPos) {
        if (!canBlockStay(world, pos)) {
            world.setBlockToAir(pos);
        }
    }

    @Override
    public int quantityDropped(Random rand) {
        return 0;
    }

    /** Silk touch must not turn a placed cake back into an item. */
    @Override
    protected boolean canSilkHarvest() {
        return false;
    }

    @Override
    public ItemStack getSilkTouchDrop(IBlockState state) {
        return ItemStack.EMPTY;
    }

    /** Only used by creative pick-block, so the item stays obtainable there. */
    @Override
    public ItemStack getItem(World world, BlockPos pos, IBlockState state) {
        return new ItemStack(ModBlocks.arcaneCake);
    }
}
