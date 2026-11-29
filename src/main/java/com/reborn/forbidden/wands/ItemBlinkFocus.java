package com.reborn.forbidden.wands;

import com.reborn.forbidden.Config;
import com.reborn.forbidden.ForbiddenReborn;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.wands.FocusUpgradeType;
import thaumcraft.api.wands.ItemFocusBasic;
import thaumcraft.common.items.wands.ItemWandCasting;

import java.util.List;

/**
 * Focus: Blink. Teleports the caster to the face of the block they are looking
 * at, for 3 entropy vis. The ray trace stops at the first block, so it can never
 * pass through a wall.
 *
 * <p>The two custom upgrades follow the original Forbidden Magic source:
 * <ul>
 *   <li><b>Hellfire</b> (地狱火) - burns everything around the arrival point for
 *       {@code 3 + 3 * potency} damage and sets it alight; adds 1 fire vis to the
 *       cost.</li>
 *   <li><b>Pandemonium</b> (尘嚣) - throws every hostile mob near the arrival
 *       point back to where the caster stood; adds 1 order vis to the cost.</li>
 * </ul>
 * The area of both is {@code 3 + 1.5 * enlarge} blocks. Frugal is applied by the
 * wand itself ({@code ItemWandCasting#getConsumptionModifier}), so the focus only
 * has to offer the upgrade.
 *
 * <p>Upgrades follow FOREVA's named-registry API (c91e6832): each type is an
 * immutable {@code forbiddenmagicreborn:hellfire} / {@code pandemonium} key
 * registered under {@link RegistryEvent.Register FocusUpgradeType}, replacing
 * the numeric-id era entirely. Saves written by FMR 1.0.9 with dynamically
 * allocated ids are quarantined by the core as unresolved entries; they are
 * never reinterpreted as these named upgrades.</p>
 */
public class ItemBlinkFocus extends ItemFocusBasic {

    private static final AspectList COST = new AspectList().add(Aspect.ENTROPY, 300);
    private static final AspectList FIRE_COST =
            new AspectList().add(Aspect.ENTROPY, 300).add(Aspect.FIRE, 100);
    private static final AspectList SWITCH_COST =
            new AspectList().add(Aspect.ENTROPY, 300).add(Aspect.ORDER, 100);

    public static final ResourceLocation HELLFIRE_KEY =
            new ResourceLocation(ForbiddenReborn.MODID, "hellfire");
    public static final ResourceLocation PANDEMONIUM_KEY =
            new ResourceLocation(ForbiddenReborn.MODID, "pandemonium");

    /** Filled during {@link Upgrades#register}; null until then. */
    public static FocusUpgradeType HELLFIRE;
    public static FocusUpgradeType PANDEMONIUM;

    /**
     * Constructs and registers both definitions on the Forge registry. The
     * {@code infernus} dark aspect must already exist — our dark aspects are
     * registered in preInit, which runs before this registry event fires.
     */
    @Mod.EventBusSubscriber(modid = ForbiddenReborn.MODID)
    public static final class Upgrades {
        private Upgrades() {
        }

        @SubscribeEvent
        public static void register(RegistryEvent.Register<FocusUpgradeType> event) {
            HELLFIRE = new FocusUpgradeType(HELLFIRE_KEY,
                    new ResourceLocation(ForbiddenReborn.MODID, "textures/foci/hellfire.png"),
                    "forbiddenmagicreborn.upgrade.hellfire.name",
                    "forbiddenmagicreborn.upgrade.hellfire.text",
                    new AspectList().add(aspect("infernus", Aspect.FIRE), 1));
            PANDEMONIUM = new FocusUpgradeType(PANDEMONIUM_KEY,
                    new ResourceLocation(ForbiddenReborn.MODID, "textures/foci/pandemonium.png"),
                    "forbiddenmagicreborn.upgrade.pandemonium.name",
                    "forbiddenmagicreborn.upgrade.pandemonium.text",
                    new AspectList().add(Aspect.DARKNESS, 1));
            event.getRegistry().register(HELLFIRE);
            event.getRegistry().register(PANDEMONIUM);
        }

        private static Aspect aspect(String tag, Aspect fallback) {
            Aspect found = Aspect.getAspect(tag);
            return found != null ? found : fallback;
        }
    }

    /** Self-check after registration: both keys must resolve on the registry. */
    public static void initUpgrades() {
        FocusUpgradeType hellfire = FocusUpgradeType.get(HELLFIRE_KEY);
        FocusUpgradeType pandemonium = FocusUpgradeType.get(PANDEMONIUM_KEY);
        ForbiddenReborn.LOG.info("[FMR] blink focus upgrades: hellfire key={} (registered={}), pandemonium key={} (registered={})",
                HELLFIRE_KEY, hellfire != null && hellfire == HELLFIRE,
                PANDEMONIUM_KEY, pandemonium != null && pandemonium == PANDEMONIUM);
    }

    private static boolean isUpgraded(ItemStack focus, FocusUpgradeType type) {
        return type != null && focus != null && !focus.isEmpty()
                && focus.getItem() instanceof ItemFocusBasic
                && ((ItemFocusBasic) focus.getItem()).isUpgradedWith(focus, type);
    }

    @Override
    public AspectList getVisCost(ItemStack stack) {
        if (isUpgraded(stack, HELLFIRE)) {
            return copy(FIRE_COST);
        }
        if (isUpgraded(stack, PANDEMONIUM)) {
            return copy(SWITCH_COST);
        }
        return copy(COST);
    }

    private static AspectList copy(AspectList list) {
        AspectList out = new AspectList();
        for (Aspect aspect : list.getAspects()) {
            out.add(aspect, list.getAmount(aspect));
        }
        return out;
    }

    @Override
    public int getFocusColor(ItemStack stack) {
        return 0x909090;
    }

    @Override
    public boolean isVisCostPerTick(ItemStack stack) {
        return false;
    }

    /** Upgrade slots exactly as the original mod lays them out. */
    @Override
    public FocusUpgradeType[] getPossibleUpgradesByRank(ItemStack stack, int rank) {
        switch (rank) {
            case 1:
                return new FocusUpgradeType[]{FocusUpgradeType.frugal};
            case 2:
                return new FocusUpgradeType[]{HELLFIRE, PANDEMONIUM,
                        FocusUpgradeType.frugal};
            case 3:
            case 4:
            case 5:
                if (isUpgraded(stack, HELLFIRE)) {
                    return new FocusUpgradeType[]{FocusUpgradeType.potency,
                            FocusUpgradeType.frugal, FocusUpgradeType.enlarge};
                }
                if (isUpgraded(stack, PANDEMONIUM)) {
                    return new FocusUpgradeType[]{FocusUpgradeType.frugal, FocusUpgradeType.enlarge};
                }
                return new FocusUpgradeType[]{FocusUpgradeType.frugal};
            default:
                return null;
        }
    }

    @Override
    public ItemStack onFocusRightClick(ItemStack wandStack, World world, EntityPlayer player,
                                       RayTraceResult mop) {
        if (!(wandStack.getItem() instanceof ItemWandCasting)) {
            return wandStack;
        }
        ItemWandCasting wand = (ItemWandCasting) wandStack.getItem();

        Vec3d eye = player.getPositionEyes(1.0F);
        Vec3d end = eye.add(player.getLookVec().scale(Config.blinkRange));
        RayTraceResult hit = world.rayTraceBlocks(eye, end, false, true, false);
        if (hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK) {
            return wandStack;
        }

        BlockPos destination = hit.getBlockPos().offset(hit.sideHit);
        if (!isClear(world, destination)) {
            return wandStack;
        }

        ItemStack focus = wand.getFocusItem(wandStack);
        AspectList cost = getVisCost(focus);
        if (!wand.consumeAllVis(wandStack, player, cost, false, false)) {
            return wandStack;
        }

        double tx = destination.getX() + 0.5D;
        double ty = destination.getY();
        double tz = destination.getZ() + 0.5D;

        double oldX = player.posX;
        double oldY = player.posY;
        double oldZ = player.posZ;

        if (!world.isRemote) {
            wand.consumeAllVis(wandStack, player, cost, true, false);

            // Area effects resolve before the caster moves, so Pandemonium can
            // send mobs to the position the caster is about to leave.
            applyArrivalEffects(world, player, wand, wandStack, tx, ty, tz, oldX, oldY, oldZ);

            burst(world, EnumParticleTypes.SMOKE_NORMAL, oldX, oldY, oldZ);
            playTeleport(world, oldX, oldY, oldZ);

            if (player.isRiding()) {
                player.dismountRidingEntity();
            }
            player.setPositionAndUpdate(tx, ty, tz);
            player.fallDistance = 0.0F;

            burst(world, EnumParticleTypes.FLAME, tx, ty, tz);
            playTeleport(world, tx, ty, tz);
        }
        return wandStack;
    }

    private void applyArrivalEffects(World world, EntityPlayer player, ItemWandCasting wand,
                                     ItemStack wandStack, double tx, double ty, double tz,
                                     double oldX, double oldY, double oldZ) {
        ItemStack focus = wand.getFocusItem(wandStack);
        boolean hellfire = isUpgraded(focus, HELLFIRE);
        boolean pandemonium = isUpgraded(focus, PANDEMONIUM);
        if (!hellfire && !pandemonium) {
            return;
        }

        double range = 3.0D + 1.5D * wand.getFocusEnlarge(wandStack);
        AxisAlignedBB box = new AxisAlignedBB(tx - range, ty - range, tz - range,
                tx + range, ty + range, tz + range);
        List<EntityLivingBase> entities = world.getEntitiesWithinAABB(EntityLivingBase.class, box);

        int potency = wand.getFocusPotency(wandStack);
        DamageSource fire = new EntityDamageSource("fireball", player).setFireDamage();

        for (EntityLivingBase entity : entities) {
            if (entity == player || entity.isDead) {
                continue;
            }
            if (hellfire) {
                burst(world, EnumParticleTypes.FLAME, entity.posX, entity.posY, entity.posZ);
                entity.attackEntityFrom(fire, 3.0F + 3.0F * potency);
                entity.setFire(3 + 3 * potency);
            } else {
                if (!(entity instanceof IMob)) {
                    continue;
                }
                burst(world, EnumParticleTypes.SMOKE_NORMAL, entity.posX, entity.posY, entity.posZ);
                if (entity.isRiding()) {
                    entity.dismountRidingEntity();
                }
                entity.setPositionAndUpdate(oldX, oldY, oldZ);
            }
        }
    }

    private static void burst(World world, EnumParticleTypes type, double x, double y, double z) {
        for (int i = 0; i < 8; i++) {
            world.spawnParticle(type,
                    x + (world.rand.nextDouble() - 0.5D) * 0.8D,
                    y + world.rand.nextDouble() * 1.8D - 0.25D,
                    z + (world.rand.nextDouble() - 0.5D) * 0.8D,
                    0.0D, 0.0D, 0.0D);
        }
    }

    private static void playTeleport(World world, double x, double y, double z) {
        world.playSound(null, x, y, z, SoundEvents.ENTITY_ENDERMEN_TELEPORT,
                SoundCategory.PLAYERS, 0.5F, 1.0F);
    }

    private static boolean isClear(World world, BlockPos pos) {
        IBlockState lower = world.getBlockState(pos);
        IBlockState upper = world.getBlockState(pos.up());
        return lower.getBlock().isAir(lower, world, pos) && upper.getBlock().isAir(upper, world, pos.up());
    }
}
