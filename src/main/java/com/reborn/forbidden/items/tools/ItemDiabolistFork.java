package com.reborn.forbidden.items.tools;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import thaumcraft.api.IRepairable;
import thaumcraft.api.ThaumcraftApi;

/**
 * Diabolist Fork: crimson blade shaped like tableware. Repaired with quartz.
 */
public class ItemDiabolistFork extends ItemSword implements IRepairable {

    public ItemDiabolistFork() {
        super(ThaumcraftApi.toolMatThaumium);
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        if (!repair.isEmpty() && repair.getItem() == Items.QUARTZ) {
            return true;
        }
        return super.getIsRepairable(toRepair, repair);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, IBlockState state) {
        return 1.0F;
    }
}
