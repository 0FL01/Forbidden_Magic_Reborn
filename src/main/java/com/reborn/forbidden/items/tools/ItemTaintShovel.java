package com.reborn.forbidden.items.tools;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import thaumcraft.api.IRepairable;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.common.blocks.BlockTaint;
import thaumcraft.common.blocks.BlockTaintFibres;
import thaumcraft.common.config.ConfigBlocks;
import thaumcraft.common.config.ConfigItems;

/**
 * Purifying Shovel. Digs taint like it was dirt, and right-clicking burns
 * 11x9x11 of flux goo / flux gas away for up to 15 durability.
 */
public class ItemTaintShovel extends ItemSpade implements IRepairable {

    private static final int RADIUS = 5;
    private static final int HEIGHT = 4;
    private static final SoundEvent WAND_FAIL =
            new SoundEvent(new ResourceLocation("thaumcraft", "wandfail"));

    public ItemTaintShovel() {
        super(ThaumcraftApi.toolMatElemental);
        setHarvestLevel("shovel", 3);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.RARE;
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        if (!repair.isEmpty() && repair.getItem() == ConfigItems.itemResource
                && repair.getMetadata() == ConfigItems.itemResource.META_THAUMIUM_INGOT) {
            return true;
        }
        return super.getIsRepairable(toRepair, repair);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, IBlockState state) {
        // Same value a spade uses on dirt, so tainted ground is no slower to dig
        // than ordinary soil even though its block hardness is higher.
        if (isTaintBlock(state.getBlock())) {
            return efficiency;
        }
        return super.getDestroySpeed(stack, state);
    }

    /**
     * Taint shard: digging tainted soil / crust / fibres with this shovel has a
     * chance to shake one loose (about 4.53%, the figure the original wiki gives
     * for tainted soil), which is the only source in the original mod.
     */
    @Override
    public boolean onBlockDestroyed(ItemStack stack, World world, IBlockState state, BlockPos pos,
                                    net.minecraft.entity.EntityLivingBase entityLiving) {
        if (!world.isRemote && entityLiving instanceof EntityPlayer
                && isTaintBlock(state.getBlock()) && world.rand.nextFloat() < 0.0453F) {
            world.spawnEntity(new net.minecraft.entity.item.EntityItem(
                    world,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    new ItemStack(com.reborn.forbidden.registry.ModItems.shard, 1,
                            com.reborn.forbidden.registry.ModItems.SHARD_TAINT)));
        }
        return super.onBlockDestroyed(stack, world, state, pos, entityLiving);
    }

    /** Matches both the internal classes and any taint-named block from the host mod. */
    private static boolean isTaintBlock(Block block) {
        if (block instanceof BlockTaint || block instanceof BlockTaintFibres) {
            return true;
        }
        ResourceLocation id = block.getRegistryName();
        return id != null
                && "thaumcraft".equals(id.getNamespace())
                && id.getPath().toLowerCase(java.util.Locale.ROOT).contains("taint");
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand,
                                      EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return super.onItemUse(player, world, pos, hand, facing, hitX, hitY, hitZ);
        }
        ItemStack stack = player.getHeldItem(hand);
        int purified = 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dy = -HEIGHT; dy <= HEIGHT; dy++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    cursor.setPos(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    Block target = world.getBlockState(cursor).getBlock();
                    if ((target == ConfigBlocks.blockFluxGoo || target == ConfigBlocks.blockFluxGas)
                            && world.isBlockModifiable(player, cursor) && player.canPlayerEdit(cursor, facing, stack)
                            && world.setBlockToAir(cursor)) {
                        purified++;
                    }
                }
            }
        }
        if (purified > 0) {
            stack.damageItem(Math.min(purified, 15), player);
            player.swingArm(hand);
            world.playSound(null, pos, WAND_FAIL, SoundCategory.PLAYERS, 0.2F,
                    0.2F + world.rand.nextFloat() * 0.2F);
            return EnumActionResult.SUCCESS;
        }
        return super.onItemUse(player, world, pos, hand, facing, hitX, hitY, hitZ);
    }
}
