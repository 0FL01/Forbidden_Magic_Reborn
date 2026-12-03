package com.reborn.forbidden.items.baubles;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Ring of Nutrition. Worn in a ring slot; while equipped every meal restores an
 * extra two hunger and two saturation (see FoodHandler).
 */
public class ItemRingNutrition extends Item implements IBauble {

    public ItemRingNutrition() {
        setMaxStackSize(1);
    }

    @Override
    public BaubleType getBaubleType(ItemStack stack) {
        return BaubleType.RING;
    }

    @Override
    public void onWornTick(ItemStack stack, EntityLivingBase entity) {
    }

    @Override
    public void onEquipped(ItemStack stack, EntityLivingBase entity) {
    }

    @Override
    public void onUnequipped(ItemStack stack, EntityLivingBase entity) {
    }

    @Override
    public boolean willAutoSync(ItemStack stack, EntityLivingBase entity) {
        return false;
    }

    @Override
    public boolean canEquip(ItemStack stack, EntityLivingBase entity) {
        return true;
    }

    @Override
    public boolean canUnequip(ItemStack stack, EntityLivingBase entity) {
        return true;
    }
}
