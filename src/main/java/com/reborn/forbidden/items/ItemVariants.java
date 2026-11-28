package com.reborn.forbidden.items;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

/**
 * Generic metadata-variant item. Every subtype shares one registry name and
 * resolves its translation key with the metadata appended.
 */
public class ItemVariants extends Item {

    protected final int variants;

    public ItemVariants(int variants) {
        this.variants = variants;
        setHasSubtypes(true);
        setMaxDamage(0);
    }

    public int getVariants() {
        return variants;
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        return super.getTranslationKey(stack) + "." + stack.getMetadata();
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (!isInCreativeTab(tab)) {
            return;
        }
        for (int i = 0; i < variants; i++) {
            items.add(new ItemStack(this, 1, i));
        }
    }
}
