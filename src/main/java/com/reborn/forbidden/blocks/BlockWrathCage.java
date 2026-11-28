package com.reborn.forbidden.blocks;

import com.reborn.forbidden.items.ItemMobCrystal;
import com.reborn.forbidden.items.tools.ItemDiabolistFork;
import com.reborn.forbidden.tiles.TileWrathCage;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import thaumcraft.api.aspects.Aspect;

import javax.annotation.Nullable;

/**
 * Wrath cage: a player-built spawner. Feed it a mob crystal, then it keeps
 * spawning that species until the crystal is spent.
 *
 * Deliberately not built on vanilla MobSpawnerBaseLogic: that class drags in a
 * TESR and a packet pipeline, and none of it is needed here.
 */
public class BlockWrathCage extends Block {

    public BlockWrathCage() {
        super(Material.IRON);
        setHardness(4.0F);
        setResistance(12.0F);
        setSoundType(SoundType.METAL);
        setLightLevel(0.35F);
    }

    /**
     * Vanilla-spawner behaviour: the cage texture has open bars, so the block
     * must not cull its neighbours or the creature inside the cage is
     * invisible (the TESR draws the rotating mob inside the block space).
     */
    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    /**
     * The cage texture is bar-cutout, not opaque: without the cutout layer the
     * holes render solid black and the TESR mob inside stays hidden.
     */
    @Override
    public net.minecraft.util.BlockRenderLayer getRenderLayer() {
        return net.minecraft.util.BlockRenderLayer.CUTOUT;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileWrathCage();
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        TileEntity te = world.getTileEntity(pos);
        if (!(te instanceof TileWrathCage)) {
            return false;
        }
        TileWrathCage cage = (TileWrathCage) te;
        ItemStack held = player.getHeldItem(hand);

        if (world.isRemote) {
            return true;
        }

        // Diabolist Fork cycles which essentia the cage burns, per the original.
        if (held.getItem() instanceof ItemDiabolistFork) {
            if (cage.getCrystal().isEmpty()) {
                return false;
            }
            cage.cycleAspect();
            Aspect aspect = cage.currentAspect();
            player.sendStatusMessage(new TextComponentTranslation(
                    "chat.forbiddenmagicreborn.wrathcage.aspect",
                    aspect == null ? "?" : aspect.getName()), true);
            return true;
        }

        // Only an imprinted crystal is accepted; a blank one would just sit there
        // and never spawn anything. Every rejection is reported, because silently
        // doing nothing is what makes the block look broken.
        if (!held.isEmpty() && held.getItem() instanceof ItemMobCrystal) {
            if (!cage.getCrystal().isEmpty()) {
                player.sendStatusMessage(new TextComponentTranslation(
                        "chat.forbiddenmagicreborn.wrathcage.occupied"), true);
                return true;
            }
            if (ItemMobCrystal.speciesEntry(held) == null) {
                player.sendStatusMessage(new TextComponentTranslation(
                        "chat.forbiddenmagicreborn.wrathcage.unsupported"), true);
                return true;
            }
            ItemStack one = held.copy();
            one.setCount(1);
            held.shrink(1);
            cage.setCrystal(one);
            return true;
        }

        if (held.isEmpty() && !cage.getCrystal().isEmpty() && player.isSneaking()) {
            ItemStack out = cage.getCrystal();
            cage.setCrystal(ItemStack.EMPTY);
            if (!player.inventory.addItemStackToInventory(out)) {
                player.dropItem(out, false);
            }
            return true;
        }

        return false;
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileWrathCage) {
            ItemStack crystal = ((TileWrathCage) te).getCrystal();
            if (!crystal.isEmpty()) {
                spawnAsEntity(world, pos, crystal);
            }
        }
        super.breakBlock(world, pos, state);
    }

    /** No loot table is shipped, so return the block itself explicitly. */
    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos,
                         IBlockState state, int fortune) {
        drops.add(new ItemStack(this));
    }
}
