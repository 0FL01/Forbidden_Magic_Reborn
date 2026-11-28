package com.reborn.forbidden.blocks;

import com.reborn.forbidden.registry.ModBlocks;

import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.SoundType;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/** Umbral rose bush: two blocks tall, drops only from the lower half. */
public class BlockRoseBush extends BlockBush {

    public static final PropertyEnum<BlockDoublePlant.EnumBlockHalf> HALF =
            PropertyEnum.create("half", BlockDoublePlant.EnumBlockHalf.class);

    private static final AxisAlignedBB SHAPE =
            new AxisAlignedBB(0.1D, 0.0D, 0.1D, 0.9D, 0.8D, 0.9D);

    public BlockRoseBush() {
        setHardness(0.0F);
        setSoundType(SoundType.PLANT);
        // Bushes seed umbral roses around themselves, like the original mod.
        setTickRandomly(true);
        setDefaultState(blockState.getBaseState().withProperty(HALF, BlockDoublePlant.EnumBlockHalf.LOWER));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, HALF);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(HALF) == BlockDoublePlant.EnumBlockHalf.UPPER ? 8 : 0;
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(HALF,
                (meta & 8) != 0 ? BlockDoublePlant.EnumBlockHalf.UPPER : BlockDoublePlant.EnumBlockHalf.LOWER);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return SHAPE;
    }

    @Override
    protected boolean canSustainBush(IBlockState state) {
        return state.getBlock() == Blocks.GRASS || state.getBlock() == Blocks.DIRT
                || state.getBlock() == Blocks.FARMLAND || state.getBlock() == ModBlocks.taintStone;
    }

    /**
     * Bone meal on the bush seeds a few umbral roses around it. The original
     * notes say the bush spreads on its own, and that bone meal is the quick way
     * to get the single-block roses.
     */
    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing,
                                    float hitX, float hitY, float hitZ) {
        ItemStack held = player.getHeldItem(hand);
        if (held.isEmpty() || held.getItem() != net.minecraft.init.Items.DYE
                || held.getMetadata() != 15) {
            return false;
        }
        if (world.isRemote) {
            return true;
        }
        int grown = 0;
        for (int attempt = 0; attempt < 8 && grown < 3; attempt++) {
            BlockPos target = pos.add(world.rand.nextInt(5) - 2, world.rand.nextInt(3) - 1,
                    world.rand.nextInt(5) - 2);
            if (world.isAirBlock(target) && ModBlocks.inkFlower.canBlockStay(
                    world, target, ModBlocks.inkFlower.getDefaultState())) {
                world.setBlockState(target, ModBlocks.inkFlower.getDefaultState(), 3);
                grown++;
            }
        }
        if (grown == 0) {
            return false;
        }
        if (!player.capabilities.isCreativeMode) {
            held.shrink(1);
        }
        world.playEvent(2005, pos, 0);
        return true;
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
        if (world.isRemote || state.getValue(HALF) != BlockDoublePlant.EnumBlockHalf.LOWER) {
            return;
        }
        if (rand.nextInt(8) != 0) {
            return;
        }
        BlockInkFlower.spread(world, pos, rand);
    }

    /**
     * BlockBush only accepts soil underneath, which is true for the lower half
     * but never for the upper one - its support is the lower half, i.e. this
     * same block. Without this override the upper half fails canBlockStay on
     * the first neighbour update, breaks itself, and breakBlock then removes
     * the lower half too: the whole plant vanishes right after being placed.
     */
    @Override
    public boolean canBlockStay(World world, BlockPos pos, IBlockState state) {
        if (state.getValue(HALF) == BlockDoublePlant.EnumBlockHalf.UPPER) {
            IBlockState below = world.getBlockState(pos.down());
            return below.getBlock() == this
                    && below.getValue(HALF) == BlockDoublePlant.EnumBlockHalf.LOWER;
        }
        return super.canBlockStay(world, pos, state);
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos pos) {
        return super.canPlaceBlockAt(world, pos) && world.isAirBlock(pos.up());
    }

    @Override
    public void onBlockPlacedBy(World world, BlockPos pos, IBlockState state, EntityLivingBase placer,
                                ItemStack stack) {
        super.onBlockPlacedBy(world, pos, state, placer, stack);
        world.setBlockState(pos.up(), getDefaultState().withProperty(HALF,
                BlockDoublePlant.EnumBlockHalf.UPPER), 2);
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        boolean upper = state.getValue(HALF) == BlockDoublePlant.EnumBlockHalf.UPPER;
        BlockPos other = upper ? pos.down() : pos.up();
        if (world.getBlockState(other).getBlock() == this) {
            // Breaking the top half yields no drops through getDrops (they only
            // come from the lower half), so hand the item out here before the
            // other half is cleared.
            if (upper && !world.isRemote) {
                spawnAsEntity(world, pos, new ItemStack(this));
            }
            world.setBlockToAir(other);
        }
        super.breakBlock(world, pos, state);
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos,
                         IBlockState state, int fortune) {
        if (state.getValue(HALF) == BlockDoublePlant.EnumBlockHalf.LOWER) {
            drops.add(new ItemStack(this));
        }
    }
}
