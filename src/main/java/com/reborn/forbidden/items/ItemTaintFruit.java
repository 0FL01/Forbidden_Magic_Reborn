package com.reborn.forbidden.items;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.potions.PotionFluxTaint;
import thaumcraft.common.lib.potions.PotionThaumarhia;

/**
 * Taint Fruit: the edible drop of tainted leaves. Fills the belly and pays for
 * it with flux taint, hunger and a little sticky warp — 40% of the time it also
 * brings on Thaumaria.
 */
public class ItemTaintFruit extends ItemFood {

    public ItemTaintFruit() {
        // 4 hunger points and 6 saturation points, as documented (4 * 0.75 * 2 = 6).
        super(4, 0.75F, false);
    }

    @Override
    public ItemStack onItemUseFinish(ItemStack stack, World world, EntityLivingBase entity) {
        if (!world.isRemote && entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            if (ThaumcraftApi.internalMethods != null) {
                ThaumcraftApi.internalMethods.addStickyWarpToPlayer(player, 1);
            }
            if (PotionFluxTaint.instance != null) {
                player.addPotionEffect(uncurable(PotionFluxTaint.instance, 600));
            }
            player.addPotionEffect(new PotionEffect(MobEffects.HUNGER, 600, 0));
            if (world.rand.nextFloat() < 0.4F) {
                player.sendStatusMessage(new TextComponentString(
                        TextFormatting.DARK_PURPLE + I18n.translateToLocal("warp.text.15")), false);
                if (PotionThaumarhia.instance != null) {
                    player.addPotionEffect(uncurable(PotionThaumarhia.instance, 600));
                }
            }
        }
        return super.onItemUseFinish(stack, world, entity);
    }

    /** Same as the original: milk does not wash these off. */
    private static PotionEffect uncurable(Potion potion, int duration) {
        PotionEffect effect = new PotionEffect(potion, duration, 0);
        effect.getCurativeItems().clear();
        return effect;
    }
}
