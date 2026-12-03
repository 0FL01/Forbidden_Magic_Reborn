package com.reborn.forbidden.handler;

import baubles.api.BaublesApi;
import com.reborn.forbidden.ForbiddenReborn;
import com.reborn.forbidden.registry.ModItems;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Random;

/**
 * Eating behaviour: the ring of nutrition tops up every meal, and eating in the
 * Nether now and then coughs up a shard of gluttony.
 */
@Mod.EventBusSubscriber(modid = ForbiddenReborn.MODID)
public final class FoodHandler {

    /** Ring: flat +2 hunger and +2 saturation, independent of what was eaten. */
    private static final int RING_HUNGER = 2;

    /** Small chance of a short nausea debuff after every meal. */
    private static final int NAUSEA_CHANCE = 3;
    private static final int NAUSEA_TICKS = 100;

    private FoodHandler() {
    }

    @SubscribeEvent
    public static void onEat(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntityLiving() instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) event.getEntityLiving();
        if (player.getEntityWorld().isRemote) {
            return;
        }
        ItemStack eaten = event.getItem();
        if (eaten.isEmpty() || !(eaten.getItem() instanceof ItemFood)) {
            return;
        }

        Random random = player.world.rand;
        boolean hasRing = ModItems.ringNutrition != null
                && BaublesApi.isBaubleEquipped(player, ModItems.ringNutrition) >= 0;

        // Gluttony shard: only when the meal overflowed (full hunger bar).
        // The ring makes it noticeably more likely, as the wiki notes.
        int chanceOutOfTen = hasRing ? 4 : 2;
        if (player.getEntityWorld().provider.getDimension() == -1
                && eaten.getItem() != ModItems.gluttonyShard
                && player.getFoodStats().getFoodLevel() >= 20
                && random.nextInt(10) < chanceOutOfTen) {
            EntityItem drop = player.entityDropItem(
                    new ItemStack(ModItems.gluttonyShard, 1), 1.0F);
            if (drop != null) {
                drop.motionY += random.nextFloat() * 0.05F;
                drop.motionX += (random.nextFloat() - random.nextFloat()) * 0.1F;
                drop.motionZ += (random.nextFloat() - random.nextFloat()) * 0.1F;
            }
        }

        if (hasRing) {
            player.getFoodStats().addStats(RING_HUNGER, 0.5F);
            if (random.nextInt(100) < NAUSEA_CHANCE) {
                player.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, NAUSEA_TICKS, 0));
            }
        }
    }
}
