package com.reborn.forbidden.wands;

import java.util.ArrayList;

import com.reborn.forbidden.Config;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;
import net.minecraft.util.EnumHand;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.wands.IWandRodOnUpdate;
import thaumcraft.common.items.wands.ItemWandCasting;
import vazkii.botania.api.mana.ManaItemHandler;

/**
 * The original YandereWandUpdate (livingwood / dreamwood rods), 1:1: every 40
 * ticks, while the wand is held in the hotbar, each primal drains up to 100
 * points of deficit from Botania mana items in the player's inventory. Cost
 * per point is Config.manavis (8), minus 2 for manasteel/elementium caps
 * because those caps convert more efficiently, exactly as the original wrote.
 */
public class YandereWandUpdate implements IWandRodOnUpdate {

    private final ArrayList<Aspect> primals = Aspect.getPrimalAspects();

    @Override
    public void onUpdate(ItemStack itemstack, EntityPlayer player) {
        if (!Loader.isModLoaded("botania") || !Config.crossWand
                || player.ticksExisted % 40 != 0 || !checkHotbar(itemstack, player)) {
            return;
        }
        try {
            String cap = ItemWandCasting.getCap(itemstack) != null
                    ? ItemWandCasting.getCap(itemstack).getTag() : "";
            int cost = cap.equals("manasteel") || cap.equals("elementium")
                    ? Config.manavis - 2 : Config.manavis;
            cost = Math.max(0, cost);

            for (Aspect primal : primals) {
                int deficit = ItemWandCasting.getMaxVis(itemstack)
                        - ItemWandCasting.getVis(itemstack, primal);
                if (deficit > 0) {
                    deficit = Math.min(deficit, 100);
                    if (ManaItemHandler.requestManaExact(itemstack, player, cost * deficit, true)) {
                        ItemWandCasting.addVis(itemstack, primal, 1, true);
                    }
                }
            }
        } catch (Throwable ignored) {
            // Any Botania API hiccup must never crash the wand tick, as the
            // original's catch(Throwable) did.
        }
    }

    private boolean checkHotbar(ItemStack stack, EntityPlayer player) {
        for (int x = 0; x < 9; ++x) {
            ItemStack item = player.inventory.getStackInSlot(x);
            if (item == stack) {
                return true;
            }
        }
        return false;
    }
}
