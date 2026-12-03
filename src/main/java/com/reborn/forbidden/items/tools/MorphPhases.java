package com.reborn.forbidden.items.tools;

import com.reborn.forbidden.enchants.DarkEnchantments;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;

/**
 * Shared "chameleon" logic for the Morph tools: three interchangeable slots of
 * enchantments plus display name, cycled by sneak-right-clicking at a cost of
 * 5 durability. Phase is stored in the item's own NBT as {@code phase}.
 */
public final class MorphPhases {

    private static final int PHASES = 3;
    private static final SoundEvent WAND_FAIL =
            new SoundEvent(new ResourceLocation("thaumcraft", "wandfail"));

    private MorphPhases() {
    }

    /**
     * Impact enchantment: remember which face was hit so the 3x3 plate is
     * perpendicular to the mining direction, exactly like the original kept
     * a field on the item instance.
     */
    static void recordImpactSide(ItemStack stack, World world, EntityPlayer player) {
        net.minecraft.util.math.RayTraceResult hit = player.rayTrace(6.0D, 1.0F);
        if (hit != null && hit.typeOfHit == net.minecraft.util.math.RayTraceResult.Type.BLOCK) {
            stack.getOrCreateSubCompound("ImpactSide").setByte("side", (byte) hit.sideHit.getIndex());
        }
    }

    /**
     * Impact enchantment: mine the 3x3 block plate facing the mined block.
     * Ported from the original onBlockDestroyed.
     */
    static void applyImpact(ItemStack stack, World world, net.minecraft.block.state.IBlockState state,
                            BlockPos pos, EntityLivingBase breaker) {
        if (world.isRemote || !(breaker instanceof EntityPlayer)) {
            return;
        }
        if (EnchantmentHelper.getEnchantmentLevel(DarkEnchantments.impact, stack) <= 0) {
            return;
        }
        if (!net.minecraftforge.common.ForgeHooks.isToolEffective(world, pos, stack)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) breaker;
        int side = stack.getOrCreateSubCompound("ImpactSide").getByte("side");
        for (int aa = -1; aa <= 1; ++aa) {
            for (int bb = -1; bb <= 1; ++bb) {
                if (aa == 0 && bb == 0) {
                    continue;
                }
                int dx = 0;
                int dy = 0;
                int dz = 0;
                if (side <= 1) {
                    dx = aa;
                    dz = bb;
                } else if (side <= 3) {
                    dx = aa;
                    dy = bb;
                } else {
                    dz = aa;
                    dy = bb;
                }
                BlockPos target = pos.add(dx, dy, dz);
                if (!world.canMineBlockBody(player, target)) {
                    continue;
                }
                net.minecraft.block.state.IBlockState neighbour = world.getBlockState(target);
                if (neighbour.getBlockHardness(world, target) >= 0.0F
                        && net.minecraftforge.common.ForgeHooks.isToolEffective(world, target, stack)
                        && thaumcraft.common.lib.utils.BlockUtils.harvestBlock(world, target, player, true, 2)) {
                    stack.damageItem(1, player);
                    if (stack.isEmpty()) {
                        return;
                    }
                }
            }
        }
    }

    /** Voidtouched enchantment: repairs one point every 10 ticks, as original. */
    static void applyVoidRepair(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (world.isRemote || !(entity instanceof EntityLivingBase) || entity.ticksExisted % 10 != 0) {
            return;
        }
        if (EnchantmentHelper.getEnchantmentLevel(DarkEnchantments.voidtouched, stack) > 0
                && stack.isItemDamaged()) {
            stack.damageItem(-1, (EntityLivingBase) entity);
        }
    }

    /** Voidtouched enchantment: the void marks the bearer (IWarpingGear hook). */
    public static int getWarp(ItemStack stack, EntityPlayer player) {
        return EnchantmentHelper.getEnchantmentLevel(DarkEnchantments.voidtouched, stack) > 0 ? 1 : 0;
    }

    static void cycle(ItemStack stack, EntityPlayer player, EnumHand hand, World world) {
        if (!player.isSneaking() || stack.isEmpty()) {
            return;
        }
        if (stack.getMaxDamage() - stack.getItemDamage() <= 5) {
            return;
        }
        // A freshly crafted, unenchanted morph tool has no NBT yet — create it
        // so cycling still works (original FM cycles regardless of enchants).
        NBTTagCompound tags = stack.getTagCompound();
        if (tags == null) {
            tags = new NBTTagCompound();
            stack.setTagCompound(tags);
        }
        int phase = tags.getByte("phase") & 0xFF;

        stash(tags, phase);
        phase = (phase + 1) % PHASES;
        tags.setByte("phase", (byte) phase);
        restore(tags, phase);

        stack.damageItem(5, player);
        player.swingArm(hand);
        world.playSound(null, player.posX, player.posY, player.posZ, WAND_FAIL,
                SoundCategory.PLAYERS, 0.2F, 0.2F + world.rand.nextFloat() * 0.2F);
    }

    private static void stash(NBTTagCompound tags, int phase) {
        if (tags.hasKey("ench")) {
            tags.setTag("enchants" + phase, tags.getTag("ench"));
        } else {
            tags.removeTag("enchants" + phase);
        }
        nameSlot(tags, phase, false);
    }

    private static void restore(NBTTagCompound tags, int phase) {
        if (tags.hasKey("enchants" + phase)) {
            tags.setTag("ench", tags.getTag("enchants" + phase));
        } else {
            tags.removeTag("ench");
        }
        nameSlot(tags, phase, true);
    }

    /** Move the custom name into or out of the slot's own key. */
    private static void nameSlot(NBTTagCompound tags, int phase, boolean toLive) {
        if (!tags.hasKey("display")) {
            return;
        }
        NBTTagCompound display = tags.getCompoundTag("display");
        String slot = "Name" + phase;
        if (toLive) {
            if (display.hasKey(slot)) {
                display.setString("Name", display.getString(slot));
            } else {
                display.removeTag("Name");
            }
        } else if (display.hasKey("Name") && !display.getString("Name").isEmpty()) {
            display.setString(slot, display.getString("Name"));
        } else {
            display.removeTag(slot);
        }
    }

    /** Used by the client colour handler to tint the eye overlay, exactly like
     *  the 1.7.10 {@code getColorFromItemStack}. */
    public static int phaseColour(ItemStack stack) {
        if (!stack.hasTagCompound()) {
            return 0x980000;
        }
        int phase = stack.getTagCompound().getByte("phase") & 0xFF;
        if (phase == 1) {
            return 0x0010CC;
        }
        if (phase == 2) {
            return 0xE5DA00;
        }
        return 0x980000;
    }

    static NBTTagList emptyList() {
        return new NBTTagList();
    }
}
