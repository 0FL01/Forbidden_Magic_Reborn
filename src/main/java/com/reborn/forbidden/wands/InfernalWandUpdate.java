package com.reborn.forbidden.wands;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.wands.IWandRodOnUpdate;
import thaumcraft.common.items.wands.ItemWandCasting;

/**
 * Infernal rod: the wand feeds itself from the Nether and keeps its owner
 * from burning or withering away.
 *
 * Vis is stored in centivis, so +1 vis is +100.
 */
public class InfernalWandUpdate implements IWandRodOnUpdate {

    private static final Aspect[] PRIMALS = {
            Aspect.ORDER, Aspect.ENTROPY, Aspect.AIR, Aspect.EARTH, Aspect.WATER
    };

    @Override
    public void onUpdate(ItemStack stack, EntityPlayer player) {
        if (player == null || stack.isEmpty()) {
            return;
        }

        if (player.ticksExisted % 100 == 0) {
            int max = ItemWandCasting.getMaxVis(stack);
            if (player.world.provider.getDimension() == -1) {
                for (Aspect aspect : PRIMALS) {
                    topUp(stack, aspect, max / 10);
                }
            }
            topUp(stack, Aspect.FIRE, max / 5);
        }

        if (player.isBurning()) {
            player.extinguish();
        }

        if (!player.world.isRemote && player.isPotionActive(MobEffects.WITHER)) {
            player.removePotionEffect(MobEffects.WITHER);
        }
    }

    private static void topUp(ItemStack stack, Aspect aspect, int ceiling) {
        int current = ItemWandCasting.getVis(stack, aspect);
        if (current < ceiling) {
            ItemWandCasting.setVis(stack, aspect, Math.min(ceiling, current + 100));
        }
    }
}
