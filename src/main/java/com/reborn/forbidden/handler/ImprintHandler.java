package com.reborn.forbidden.handler;

import com.reborn.forbidden.ForbiddenReborn;
import com.reborn.forbidden.items.ItemMobCrystal;
import com.reborn.forbidden.items.tools.ItemDiabolistFork;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Imprinting trigger, matching the original mod: killing a supported mob with the
 * Diabolist Fork (main or off hand) while carrying blank crystals turns the first
 * blank crystal in the inventory into that mob's crystal.
 *
 * Killing with anything else, or without a blank crystal, leaves nothing behind.
 */
@Mod.EventBusSubscriber(modid = ForbiddenReborn.MODID)
public final class ImprintHandler {

    private ImprintHandler() {
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        EntityLivingBase victim = event.getEntityLiving();
        if (victim == null || victim.world == null || victim.world.isRemote) {
            return;
        }
        Entity killer = event.getSource().getTrueSource();
        if (!(killer instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) killer;
        if (!holdsFork(player)) {
            return;
        }
        ItemMobCrystal.imprint(player, victim);
    }

    private static boolean holdsFork(EntityPlayer player) {
        ItemStack main = player.getHeldItemMainhand();
        if (!main.isEmpty() && main.getItem() instanceof ItemDiabolistFork) {
            return true;
        }
        ItemStack off = player.getHeldItemOffhand();
        return !off.isEmpty() && off.getItem() instanceof ItemDiabolistFork;
    }
}
