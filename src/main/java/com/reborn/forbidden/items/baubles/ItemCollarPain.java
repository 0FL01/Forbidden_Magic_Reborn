package com.reborn.forbidden.items.baubles;

import baubles.api.BaubleType;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.items.baubles.ItemAmuletVis;
import thaumcraft.common.items.wands.ItemWandCasting;

import java.util.List;
import java.text.DecimalFormat;

/**
 * Collar of Pain. A vis-storing amulet that holds 250 vis of every primal
 * aspect and fills itself from the damage its wearer takes.
 *
 * <p>It extends the Thaumcraft amulet so it keeps every ability the wiki grants
 * it: worn in the amulet slot, auto-synced, and passively topping up the held
 * wand. The original additionally fed any vis-using item lying in the backpack,
 * which is done in {@link #refillCarried(EntityPlayer, ItemStack)}.</p>
 */
public class ItemCollarPain extends ItemAmuletVis {

    /** 250 vis per aspect; vis is counted in centivis throughout Thaumcraft. */
    public static final int MAX_PER_ASPECT = 25000;

    /** Centivis gained per point of damage taken, i.e. 2 vis. */
    public static final double CENTIVIS_PER_DAMAGE = 200.0D;

    public ItemCollarPain() {
        setMaxStackSize(1);
    }

    @Override
    public int getMaxVis(ItemStack stack) {
        return MAX_PER_ASPECT;
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.EPIC;
    }

    /** The parent appends the metadata to the name; ours stays fixed. */
    @Override
    public String getTranslationKey(ItemStack stack) {
        return super.getTranslationKey();
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (isInCreativeTab(tab)) {
            // Vis lives in the item NBT (ItemAmuletVis "Aspects" tag); a bare
            // ItemStack shows up as all-zero, so pre-fill every primal.
            ItemStack stack = new ItemStack(this);
            for (Aspect aspect : Aspect.getPrimalAspects()) {
                if (aspect != null) {
                    storeVis(stack, aspect, MAX_PER_ASPECT);
                }
            }
            items.add(stack);
        }
    }

    @Override
    public BaubleType getBaubleType(ItemStack stack) {
        return BaubleType.AMULET;
    }

    @Override
    public void onWornTick(ItemStack stack, EntityLivingBase wearer) {
        // Parent behaviour first: the held wand is topped up every few ticks.
        super.onWornTick(stack, wearer);
        if (!(wearer instanceof EntityPlayer) || wearer.getEntityWorld().isRemote) {
            return;
        }
        if (wearer.ticksExisted % 20 != 0) {
            return;
        }
        refillCarried((EntityPlayer) wearer, stack);
    }

    /**
     * Pours stored vis into any wand, staff or sceptre carried in the backpack,
     * not just the one in hand, as the original does.
     */
    private void refillCarried(EntityPlayer player, ItemStack collar) {
        for (ItemStack carried : player.inventory.mainInventory) {
            if (transferTo(collar, carried)) {
                return;
            }
        }
        transferTo(collar, player.getHeldItemOffhand());
    }

    private boolean transferTo(ItemStack collar, ItemStack target) {
        if (target.isEmpty() || !(target.getItem() instanceof ItemWandCasting)) {
            return false;
        }
        boolean moved = false;
        for (Aspect aspect : Aspect.getPrimalAspects()) {
            int stored = getVis(collar, aspect);
            if (stored <= 0) {
                continue;
            }
            int room = ItemWandCasting.getMaxVis(target) - ItemWandCasting.getVis(target, aspect);
            if (room <= 0) {
                continue;
            }
            int move = Math.min(stored, room);
            storeVis(collar, aspect, stored - move);
            ItemWandCasting.addRealVis(target, aspect, move);
            moved = true;
        }
        return moved;
    }

    @Override
    public void addInformation(ItemStack stack, World world, List<String> tooltip, ITooltipFlag flag) {
        // Mirrors ItemWandCasting.addInformation: a gold capacity header, then
        // a compact coloured "75 | 75 | ..." line that expands to one entry
        // per primal aspect while sneaking. Same format, same codes.
        DecimalFormat formatter = new DecimalFormat("#####.##");
        boolean shift = thaumcraft.common.Thaumcraft.proxy != null
                && thaumcraft.common.Thaumcraft.proxy.isShiftKeyDown();

        tooltip.add(net.minecraft.util.text.TextFormatting.GOLD
                + I18n.translateToLocal("item.capacity.text") + " "
                + (getMaxVis(stack) / 100));

        String compactVis = "";
        int aspectCount = 0;
        for (Aspect aspect : Aspect.getPrimalAspects()) {
            if (aspect == null) {
                continue;
            }
            String amount = formatter.format(getVis(stack, aspect) / 100.0F);
            aspectCount++;
            if (shift) {
                tooltip.add(" \u00a7" + aspect.getChatcolor() + aspect.getName()
                        + net.minecraft.util.text.TextFormatting.RESET + " x" + amount
                        + net.minecraft.util.text.TextFormatting.GRAY + " / "
                        + net.minecraft.util.text.TextFormatting.RESET
                        + (getMaxVis(stack) / 100));
            } else {
                if (!compactVis.isEmpty()) {
                    compactVis += " | ";
                }
                compactVis += "\u00a7" + aspect.getChatcolor() + amount
                        + net.minecraft.util.text.TextFormatting.RESET;
            }
        }
        if (!shift && aspectCount > 0) {
            tooltip.add(compactVis);
        }

        tooltip.add(I18n.translateToLocal("tooltip.forbiddenmagicreborn.collar.hint"));
    }
}
