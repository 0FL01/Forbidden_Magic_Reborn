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
 */
public class ItemBlinkFocus extends ItemFocusBasic {

    private static final AspectList COST = new AspectList().add(Aspect.ENTROPY, 300);
    private static final AspectList FIRE_COST =
            new AspectList().add(Aspect.ENTROPY, 300).add(Aspect.FIRE, 100);
    private static final AspectList SWITCH_COST =
            new AspectList().add(Aspect.ENTROPY, 300).add(Aspect.ORDER, 100);

    /**
     * Upgrade types are created lazily: {@code DarkAspects.NETHER} only exists
     * after preInit, and this item class may be loaded before that.
     */
    private static final class Upgrades {
        // The original mod hard-coded ids 9 and 10 — free in TC4 (1.7.10), but
        // FOREVA's TC6 port already occupies them ("Focus Upgrade id 9 already
        // occupied. Ignoring."), which silently killed both upgrades. Scan the
        // types array for free slots instead.
        //
        // A scan alone is not enough: the slot can be taken between our scan
        // and the constructor call (another mod registering concurrently —
        // seen on CatServer as "Focus upgrade ID 9 is already registered
        // globally; keeping the existing entry."). The constructor then drops
        // the new type silently, so verify the array slot after each attempt
        // and retry on the next free id until the registration sticks.
        static final int HELLFIRE_ID;
        static final FocusUpgradeType HELLFIRE;
        static final int PANDEMONIUM_ID;
        static final FocusUpgradeType PANDEMONIUM;

        static {
            int id = firstFreeId(9);
            FocusUpgradeType hellfire = createHellfire(id);
            while (!occupies(id, hellfire) && id < 64) {
                int next = firstFreeId(id + 1);
                if (next == id) {
                    break;
                }
                id = next;
                hellfire = createHellfire(id);
            }
            HELLFIRE_ID = id;
            HELLFIRE = hellfire;

            int pid = firstFreeId(HELLFIRE_ID + 1);
            FocusUpgradeType pandemonium = createPandemonium(pid);
            while (!occupies(pid, pandemonium) && pid < 64) {
                int next = firstFreeId(pid + 1);
                if (next == pid) {
                    break;
                }
                pid = next;
                pandemonium = createPandemonium(pid);
            }
            PANDEMONIUM_ID = pid;
            PANDEMONIUM = pandemonium;
        }

        private static FocusUpgradeType createHellfire(int id) {
            return new FocusUpgradeType(id,
                    new ResourceLocation(ForbiddenReborn.MODID, "textures/foci/hellfire.png"),
                    "forbiddenmagicreborn.upgrade.hellfire.name",
                    "forbiddenmagicreborn.upgrade.hellfire.text",
                    new AspectList().add(aspect("infernus", Aspect.FIRE), 1));
        }

        private static FocusUpgradeType createPandemonium(int id) {
            return new FocusUpgradeType(id,
                    new ResourceLocation(ForbiddenReborn.MODID, "textures/foci/pandemonium.png"),
                    "forbiddenmagicreborn.upgrade.pandemonium.name",
                    "forbiddenmagicreborn.upgrade.pandemonium.text",
                    new AspectList().add(Aspect.DARKNESS, 1));
        }

        private static boolean occupies(int id, FocusUpgradeType type) {
            FocusUpgradeType[] types = FocusUpgradeType.types;
            return types != null && id >= 0 && id < types.length && types[id] == type;
        }

        private static int firstFreeId(int start) {
            FocusUpgradeType[] types = FocusUpgradeType.types;
            int size = types == null ? 64 : types.length;
            for (int id = Math.max(start, 0); id < size; id++) {
                if (types == null || types[id] == null) {
                    return id;
                }
            }
            return start;
        }

        private static Aspect aspect(String tag, Aspect fallback) {
            Aspect found = Aspect.getAspect(tag);
            return found != null ? found : fallback;
        }
    }

    /** Forces the lazy upgrade types to register. Called from the mod self-check. */
    public static void initUpgrades() {
        ForbiddenReborn.LOG.info("[FMR] blink focus upgrades: hellfire id={} (registered={}), pandemonium id={} (registered={})",
                Upgrades.HELLFIRE_ID, Upgrades.occupies(Upgrades.HELLFIRE_ID, Upgrades.HELLFIRE),
                Upgrades.PANDEMONIUM_ID, Upgrades.occupies(Upgrades.PANDEMONIUM_ID, Upgrades.PANDEMONIUM));
    }

    @Override
    public AspectList getVisCost(ItemStack stack) {
        if (isUpgraded(stack, Upgrades.HELLFIRE)) {
            return copy(FIRE_COST);
        }
        if (isUpgraded(stack, Upgrades.PANDEMONIUM)) {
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

    private static boolean isUpgraded(ItemStack focus, FocusUpgradeType type) {
        return focus != null && !focus.isEmpty() && focus.getItem() instanceof ItemFocusBasic
                && ((ItemFocusBasic) focus.getItem()).isUpgradedWith(focus, type);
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
                return new FocusUpgradeType[]{Upgrades.HELLFIRE, Upgrades.PANDEMONIUM,
                        FocusUpgradeType.frugal};
            case 3:
            case 4:
            case 5:
                if (isUpgraded(stack, Upgrades.HELLFIRE)) {
                    return new FocusUpgradeType[]{FocusUpgradeType.potency,
                            FocusUpgradeType.frugal, FocusUpgradeType.enlarge};
                }
                if (isUpgraded(stack, Upgrades.PANDEMONIUM)) {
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
        boolean hellfire = isUpgraded(focus, Upgrades.HELLFIRE);
        boolean pandemonium = isUpgraded(focus, Upgrades.PANDEMONIUM);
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
