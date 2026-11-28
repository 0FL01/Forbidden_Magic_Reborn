package com.reborn.forbidden.items.tools;

import com.reborn.forbidden.enchants.DarkEnchantments;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import com.reborn.forbidden.registry.ModItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import thaumcraft.api.IRepairable;
import thaumcraft.api.ThaumcraftApi;

public class ItemMorphPickaxe extends ItemPickaxe implements IRepairable, thaumcraft.api.IWarpingGear {

    public ItemMorphPickaxe() {
        super(ThaumcraftApi.toolMatElemental);
        setHarvestLevel("pickaxe", 4);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.EPIC;
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        if (!repair.isEmpty() && repair.getItem() == ModItems.shard && repair.getMetadata() == ModItems.SHARD_ENVY) {
            return true;
        }
        return super.getIsRepairable(toRepair, repair);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        MorphPhases.cycle(stack, player, hand, world);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    /** Voidtouched: one point back every 10 ticks, as the original wrote it. */
    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        super.onUpdate(stack, world, entity, slot, selected);
        MorphPhases.applyVoidRepair(stack, world, entity, slot, selected);
    }

    /** Voidtouched: the void marks the bearer (queried by Thaumcraft's warp code). */
    @Override
    public int getWarp(ItemStack stack, EntityPlayer player) {
        return MorphPhases.getWarp(stack, player);
    }

    /** Impact: remember the mined face to orient the 3x3 plate. */
    @Override
    public boolean onBlockStartBreak(ItemStack stack, BlockPos pos, EntityPlayer player) {
        MorphPhases.recordImpactSide(stack, player.getEntityWorld(), player);
        return super.onBlockStartBreak(stack, pos, player);
    }

    /** Impact: mine the 3x3 plate facing the mined block. */
    @Override
    public boolean onBlockDestroyed(ItemStack stack, World world, IBlockState state,
                                    BlockPos pos, EntityLivingBase breaker) {
        MorphPhases.applyImpact(stack, world, state, pos, breaker);
        return super.onBlockDestroyed(stack, world, state, pos, breaker);
    }
}
