package com.reborn.forbidden.enchants;

import com.reborn.forbidden.Config;
import com.reborn.forbidden.ForbiddenReborn;
import com.reborn.forbidden.registry.ModItems;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.config.ConfigBlocks;
import thaumcraft.common.config.ConfigItems;
import thaumcraft.common.lib.utils.Utils;

import java.util.Random;

/**
 * Effects of the dark enchantments, ported line by line from the original
 * FMEventHandler. Only the enchantment book keeping differs: the original
 * spawned XP orbs by hand, here LivingExperienceDropEvent adds to the tally.
 */
@Mod.EventBusSubscriber(modid = ForbiddenReborn.MODID)
public final class EnchantHandler {

    private static final Random RAND = new Random();

    private EnchantHandler() {
    }

    @SubscribeEvent
    public static void onHarvestDrops(BlockEvent.HarvestDropsEvent event) {
        if (event.getWorld() == null || event.getWorld().isRemote || event.getDrops().isEmpty()) {
            return;
        }
        EntityPlayer player = event.getHarvester();
        if (player == null) {
            return;
        }
        ItemStack held = player.getHeldItemMainhand();
        if (held.isEmpty()) {
            return;
        }

        // Fiery core: ore cluster mining, original rule - only without fortune.
        int cluster = EnchantmentHelper.getEnchantmentLevel(DarkEnchantments.cluster, held);
        if (cluster > 0 && EnchantmentHelper.getEnchantmentLevel(net.minecraft.init.Enchantments.FORTUNE, held) == 0) {
            float chance = 0.2F + cluster * 0.075F;
            for (int i = 0; i < event.getDrops().size(); i++) {
                ItemStack original = event.getDrops().get(i);
                ItemStack special = Utils.findSpecialMiningResult(original, chance, event.getWorld().rand);
                if (!ItemStack.areItemStacksEqual(original, special)) {
                    event.getDrops().set(i, special);
                    event.getWorld().playSound(null, event.getPos(),
                            SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS,
                            0.2F, 0.7F + event.getWorld().rand.nextFloat() * 0.2F);
                }
            }
        }

        // Consuming: junk never reaches the floor.
        if (EnchantmentHelper.getEnchantmentLevel(DarkEnchantments.consuming, held) > 0) {
            event.getDrops().removeIf(drop -> !drop.isEmpty() && isGarbage(drop));
        }

        // Corrupting: elemental shards mined from infused stone turn into sins.
        if (EnchantmentHelper.getEnchantmentLevel(DarkEnchantments.corrupting, held) > 0
                && event.getState().getBlock() == ConfigBlocks.blockCustomOre
                && event.getWorld().rand.nextInt(3) == 1) {
            for (int i = 0; i < event.getDrops().size(); i++) {
                if (event.getDrops().get(i).getItem() == ConfigItems.itemShard) {
                    event.getDrops().set(i, randomSinShard(event.getWorld().rand));
                }
            }
        }
    }

    /** Original isGarbage: the drop's ore dict names against the config list. */
    private static boolean isGarbage(ItemStack drop) {
        for (int id : OreDictionary.getOreIDs(drop)) {
            if (Config.trash.contains(OreDictionary.getOreName(id))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Original getSinShard: seven equal buckets, one of them is the gluttony
     * shard because it is not part of the seven meta values, and the lust
     * bucket rerolls when the lust aspect is disabled.
     */
    public static ItemStack randomSinShard(Random rand) {
        int x = rand.nextInt(7);
        switch (x) {
            case 2:
                return ModItems.gluttonyShardStack();
            case 4:
                if (Config.lustAspect) {
                    return new ItemStack(ModItems.shard, 1, ModItems.SHARD_LUST);
                }
                return randomSinShard(rand);
            default:
                return new ItemStack(ModItems.shard, 1, x);
        }
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (event.getEntityLiving() == null || event.getEntityLiving().world.isRemote) {
            return;
        }
        if (!(event.getEntityLiving() instanceof EntityVillager)
                && !(event.getEntityLiving() instanceof IMob)) {
            return;
        }
        if (!event.isRecentlyHit() || !(event.getSource().getTrueSource() instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) event.getSource().getTrueSource();
        ItemStack held = player.getHeldItemMainhand();
        int level = EnchantmentHelper.getEnchantmentLevel(DarkEnchantments.greedy, held);
        if (level <= 0 || event.getLootingLevel() > 0) {
            return;
        }
        if (event.getEntityLiving() instanceof EntityVillager) {
            event.getDrops().add(new EntityItem(event.getEntityLiving().world,
                    event.getEntityLiving().posX, event.getEntityLiving().posY + 0.5D,
                    event.getEntityLiving().posZ, new ItemStack(Items.EMERALD)));
        } else if (RAND.nextInt(35) < 3) {
            event.getDrops().add(new EntityItem(event.getEntityLiving().world,
                    event.getEntityLiving().posX, event.getEntityLiving().posY + 0.5D,
                    event.getEntityLiving().posZ,
                    new ItemStack(ModItems.resource, 1, ModItems.RES_EMERALD_FRAGMENT)));
        }
    }

    @SubscribeEvent
    public static void onLivingExperience(LivingExperienceDropEvent event) {
        if (event.getDroppedExperience() <= 0
                || !(event.getEntityLiving() instanceof EntityLiving)
                || event.getAttackingPlayer() == null) {
            return;
        }
        EntityPlayer player = event.getAttackingPlayer();
        ItemStack held = player.getHeldItemMainhand();
        int level = EnchantmentHelper.getEnchantmentLevel(DarkEnchantments.educational, held);
        if (level <= 0 || held.isEmpty()
                || EnchantmentHelper.getEnchantmentLevel(Enchantments.LOOTING, held) > 0) {
            return;
        }
        int base = baseExperience((EntityLiving) event.getEntityLiving());
        if (base > 0) {
            event.setDroppedExperience(event.getDroppedExperience() + 3 * base * level);
        }
    }

    /**
     * The experience value is protected, and the field name differs between the
     * dev and the production environment, hence the two candidates - same trick
     * the original XPReflectionHelper used.
     */
    private static int baseExperience(EntityLiving victim) {
        for (String field : new String[]{"experienceValue", "field_70750_a"}) {
            try {
                java.lang.reflect.Field f = net.minecraft.entity.EntityLiving.class.getDeclaredField(field);
                f.setAccessible(true);
                return Math.max(0, f.getInt(victim));
            } catch (Throwable ignored) {
                // try the next name
            }
        }
        ForbiddenReborn.LOG.debug("[FMR] could not read base XP of {}", victim);
        return 0;
    }
}
