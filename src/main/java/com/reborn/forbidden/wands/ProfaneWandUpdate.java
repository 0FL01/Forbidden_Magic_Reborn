package com.reborn.forbidden.wands;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.wands.IWandRodOnUpdate;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.items.wands.ItemWandCasting;

/**
 * Profane rod: the wand is bound by a 25 000 vis contract. Every second it
 * spends part of that contract refilling whichever primal is short, and the
 * borrower occasionally pays in warp instead of vis.
 */
public class ProfaneWandUpdate implements IWandRodOnUpdate {

    private static final String CONTRACT = "contract";
    private static final int TOTAL = 25000;

    @Override
    public void onUpdate(ItemStack stack, EntityPlayer player) {
        if (player.ticksExisted % 20 != 0) {
            return;
        }
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            return;
        }
        if (!tag.hasKey(CONTRACT)) {
            tag.setInteger(CONTRACT, TOTAL);
        }
        int contract = tag.getInteger(CONTRACT);
        if (contract <= 0) {
            return;
        }
        int max = ItemWandCasting.getMaxVis(stack);
        for (Aspect aspect : Aspect.getPrimalAspects()) {
            if (contract <= 0) {
                break;
            }
            int deficit = max - ItemWandCasting.getVis(stack, aspect);
            if (deficit <= 0) {
                continue;
            }
            int restore = Math.min(contract, deficit);
            ItemWandCasting.addRealVis(stack, aspect, restore, true);
            contract -= restore;
            if (player.getEntityWorld().rand.nextInt(2501) < restore) {
                Thaumcraft.addStickyWarpToPlayer(player, 1);
            }
        }
        tag.setInteger(CONTRACT, contract);
    }
}
