package com.reborn.forbidden.wands;

import java.util.ArrayList;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.wands.IWandRodOnUpdate;
import thaumcraft.common.items.wands.ItemWandCasting;

/**
 * The original CreativeWandUpdate (fox.spiteful.forbidden.items.wands), 1:1:
 * every tick it tops all six primal aspects back up to the wand's maximum.
 * The orichalcum cap's zero base cost modifier is floored at 10% by Thaumcraft
 * itself, so holding robes/gear discounts on top of this wand makes casting
 * cost nothing (and can effectively gain vis via the discount overflow).
 */
public class CreativeWandUpdate implements IWandRodOnUpdate {

    private final ArrayList<Aspect> primals = Aspect.getPrimalAspects();

    @Override
    public void onUpdate(ItemStack itemstack, EntityPlayer player) {
        for (Aspect primal : primals) {
            int current = ItemWandCasting.getVis(itemstack, primal);
            int max = ItemWandCasting.getMaxVis(itemstack);
            if (current < max) {
                ItemWandCasting.addVis(itemstack, primal, max - current, true);
            }
        }
    }
}
