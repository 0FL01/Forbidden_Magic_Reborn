package com.reborn.forbidden.handler;

import com.reborn.forbidden.Config;
import com.reborn.forbidden.ForbiddenReborn;
import com.reborn.forbidden.registry.MobSpecies;
import com.reborn.forbidden.registry.ModItems;
import net.minecraft.block.Block;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Biomes;
import net.minecraft.init.Enchantments;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Shard acquisition, rebuilt from the original mod's rules instead of the old
 * "one in N nether mobs, random sin" placeholder:
 *
 * <ul>
 *   <li><b>wrath</b> - player kills a hostile Nether mob; stronger weapons and
 *       Sharpness / Smite raise the odds;</li>
 *   <li><b>envy</b> - player kills a zombie pigman;</li>
 *   <li><b>pride</b> - a boss dies in the Nether;</li>
 *   <li><b>sloth</b> - a Nether mob dies to something other than a player
 *       (fall damage, fake players, the player's own death);</li>
 *   <li><b>greed</b> - Looting weapon on a Nether hostile mob, or a Fortune pick
 *       on quartz ore in the Nether;</li>
 *   <li><b>gluttony</b> - eating in the Nether with a full hunger bar;</li>
 *   <li><b>lust</b> - handled by the riding crop;</li>
 *   <li><b>taint</b> - handled by the purifying shovel.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = ForbiddenReborn.MODID)
public final class MobDropHandler {

    private static final float WRATH_BASE = 0.05F;
    private static final float ENVY_CHANCE = 0.15F;
    private static final float SLOTH_CHANCE = 0.08F;

    private MobDropHandler() {
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (Config.shardDropRate <= 0) {
            return;
        }
        EntityLivingBase victim = event.getEntityLiving();
        if (victim == null || victim.world == null || victim.world.isRemote) {
            return;
        }
        boolean nether = victim.world.provider.getDimension() == -1;
        Entity killer = event.getSource().getTrueSource();

        // Sloth: anything in the Nether that was not killed by a player.
        if (nether && victim instanceof IMob && !(killer instanceof EntityPlayer)
                && victim.world.rand.nextFloat() < SLOTH_CHANCE) {
            addDrop(event, ModItems.SHARD_SLOTH);
        }

        // Pride: any boss dying in the Nether.
        if (nether && MobSpecies.isBoss(victim.getClass())) {
            addDrop(event, ModItems.SHARD_PRIDE);
        }

        if (!(killer instanceof EntityPlayer) || !event.isRecentlyHit()) {
            return;
        }
        EntityPlayer player = (EntityPlayer) killer;
        ItemStack weapon = player.getHeldItemMainhand();
        int looting = EnchantmentHelper.getEnchantmentLevel(Enchantments.LOOTING, weapon);

        // Envy: pigmen killed by the player.
        if (victim instanceof EntityPigZombie && victim.world.rand.nextFloat() < ENVY_CHANCE) {
            addDrop(event, ModItems.SHARD_ENVY);
        }

        // Tainted blood: a tainted mob killed while under Weakness III.
        PotionEffect weakness = victim.getActivePotionEffect(MobEffects.WEAKNESS);
        // Original roll: only half of the qualifying kills drop the shard.
        if (isTainted(victim) && weakness != null && weakness.getAmplifier() >= 2 && victim.world.rand.nextFloat() < 0.50F) {
            addDrop(event, new ItemStack(ModItems.resource, 1, ModItems.RES_TAINTED_BLOOD));
        }

        // Emerald fragment from silverfish, the original split: a frequent roll
        // in extreme hills, a rare roll everywhere else.
        if (victim instanceof EntitySilverfish
                && !(event.getSource().getTrueSource() instanceof net.minecraftforge.common.util.FakePlayer)) {
            boolean extremeHills = victim.world.getBiome(victim.getPosition()) == Biomes.EXTREME_HILLS;
            boolean drop = extremeHills
                    ? victim.world.rand.nextInt(30) <= 2 + looting * 2
                    : victim.world.rand.nextInt(70) <= 1 + looting * 3;
            if (drop && !nether) {
                addDrop(event, new ItemStack(ModItems.resource, 1, ModItems.RES_EMERALD_FRAGMENT));
            }
        }

        if (!nether || !(victim instanceof IMob)) {
            return;
        }

        // Wrath: scales with attack damage and Sharpness / Smite.
        float chance = WRATH_BASE;
        if (!weapon.isEmpty()) {
            double attack = player.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue();
            chance += Math.min(0.25F, (float) attack * 0.015F);
            chance += EnchantmentHelper.getEnchantmentLevel(Enchantments.SHARPNESS, weapon) * 0.02F;
            if (victim.isEntityUndead()) {
                chance += EnchantmentHelper.getEnchantmentLevel(Enchantments.SMITE, weapon) * 0.02F;
            }
        }
        if (victim.world.rand.nextFloat() < Math.min(0.6F, chance)) {
            addDrop(event, ModItems.SHARD_WRATH);
        }

        // Greed: a Looting weapon on a Nether hostile mob.
        if (looting > 0 && victim.world.rand.nextFloat() < 0.04F * looting) {
            addDrop(event, ModItems.SHARD_GREED);
        }
    }

    /** Greed from quartz ore: a Fortune pick has a chance to shake one loose. */
    @SubscribeEvent
    public static void onHarvestDrops(BlockEvent.HarvestDropsEvent event) {
        if (Config.shardDropRate <= 0 || event.getWorld() == null || event.getWorld().isRemote) {
            return;
        }
        Block block = event.getState().getBlock();
        if (block != Blocks.QUARTZ_ORE) {
            return;
        }
        if (event.getHarvester() == null) {
            return;
        }
        ItemStack tool = event.getHarvester().getHeldItemMainhand();
        int fortune = EnchantmentHelper.getEnchantmentLevel(Enchantments.FORTUNE, tool);
        if (fortune <= 0) {
            return;
        }
        if (event.getWorld().rand.nextFloat() < 0.05F * fortune) {
            event.getDrops().add(new ItemStack(ModItems.shard, 1, ModItems.SHARD_GREED));
        }
    }

    /** Any entity whose id or class name marks it as tainted. */
    private static boolean isTainted(EntityLivingBase entity) {
        String simple = entity.getClass().getSimpleName().toLowerCase(java.util.Locale.ROOT);
        if (simple.contains("taint")) {
            return true;
        }
        net.minecraft.util.ResourceLocation id = net.minecraft.entity.EntityList.getKey(entity);
        return id != null && id.getPath().toLowerCase(java.util.Locale.ROOT).contains("taint");
    }

    private static void addDrop(LivingDropsEvent event, ItemStack stack) {
        EntityLivingBase victim = event.getEntityLiving();
        event.getDrops().add(new EntityItem(victim.world, victim.posX, victim.posY + 0.5D,
                victim.posZ, stack));
    }

    private static void addDrop(LivingDropsEvent event, int meta) {
        EntityLivingBase victim = event.getEntityLiving();
        event.getDrops().add(new EntityItem(
                victim.world,
                victim.posX,
                victim.posY + 0.5D,
                victim.posZ,
                new ItemStack(ModItems.shard, 1, meta)
        ));
    }
}
