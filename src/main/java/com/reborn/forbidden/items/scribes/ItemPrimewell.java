package com.reborn.forbidden.items.scribes;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import thaumcraft.api.IScribeTools;
import thaumcraft.common.config.ConfigItems;

import java.util.List;

/**
 * Primal Scribing Tools. Same as the crystal well, except the ink never runs
 * out: {@link #setDamage} is forced to zero, so nothing can wear it down.
 */
public class ItemPrimewell extends Item implements IScribeTools {

    public ItemPrimewell() {
        setMaxStackSize(1);
        setMaxDamage(100);
        setNoRepair();
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.EPIC;
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {
        super.setDamage(stack, 0);
    }

    /** Same table-to-research-table interaction as the ordinary inkwell. */
    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side,
                                           float hitX, float hitY, float hitZ, EnumHand hand) {
        return ConfigItems.itemInkwell.onItemUseFirst(player, world, pos, side, hitX, hitY, hitZ, hand);
    }

    @Override
    public void addInformation(ItemStack stack, World world, List<String> tooltip,
                               net.minecraft.client.util.ITooltipFlag flag) {
        tooltip.add(I18n.translateToLocal("tooltip.forbiddenmagicreborn.primewell.endless"));
    }
}
