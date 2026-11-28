package com.reborn.forbidden.items.tools;

import net.minecraft.block.state.IBlockState;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import thaumcraft.api.IRepairable;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.common.config.ConfigItems;

/**
 * Skull Axe: a sword that swings like an axe but chops nothing. Rarity uncommon,
 * repaired with thaumium.
 */
public class ItemSkullAxe extends ItemSword implements IRepairable {

    public ItemSkullAxe() {
        super(ThaumcraftApi.toolMatElemental);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.UNCOMMON;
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
        return 1.0F;
    }
}
