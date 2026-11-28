package com.reborn.forbidden.items.tools;

import net.minecraft.block.state.IBlockState;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import thaumcraft.api.IRepairable;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.common.config.ConfigItems;

/**
 * Distorted / taint pickaxe, port of the original ItemTaintPickaxe: a plain
 * elemental-material pickaxe at harvest level 5 (obsidian and above). The
 * original had NO speed override — its "obsidian buster" trait is purely the
 * harvest level, and its material efficiency applied only to pickaxe-tier
 * blocks (the 1.7.10 blocksEffective array), leaving dirt and other soft
 * blocks at bare-hand speed. That gating is reproduced below.
 */
public class ItemTaintPickaxe extends ItemPickaxe implements IRepairable {

    public ItemTaintPickaxe() {
        super(ThaumcraftApi.toolMatElemental);
        setHarvestLevel("pickaxe", 5);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.RARE;
    }

    /**
     * 1.12.2 equivalency of the original blocksEffective gate: the material
     * efficiency only counts for pickaxe-effective blocks. Soft blocks like
     * dirt dig at the plain 1.0 speed, hard pickaxe-tier blocks (obsidian
     * included, thanks to level 5) get the full elemental efficiency.
     */
    @Override
    public float getDestroySpeed(ItemStack stack, IBlockState state) {
        return state.getBlock().isToolEffective("pickaxe", state)
                ? super.getDestroySpeed(stack, state)
                : 1.0F;
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        if (!repair.isEmpty() && repair.getItem() == ConfigItems.itemResource
                && repair.getMetadata() == ConfigItems.itemResource.META_THAUMIUM_INGOT) {
            return true;
        }
        return super.getIsRepairable(toRepair, repair);
    }
}
