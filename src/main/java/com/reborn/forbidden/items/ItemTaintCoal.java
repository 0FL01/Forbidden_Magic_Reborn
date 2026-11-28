package com.reborn.forbidden.items;

import net.minecraft.item.Item;

/**
 * Sixfold Coal. Smelts like any coal, except the burn time is rolled from
 * 1 to 2400 ticks every time it is inserted into a furnace — see FuelHandler.
 */
public class ItemTaintCoal extends Item {

    public ItemTaintCoal() {
        setMaxStackSize(64);
    }
}
