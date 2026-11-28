package com.reborn.forbidden.items;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Gluttony shard. The original is edible - one hunger point - and always edible,
 * so it can be eaten on a full stomach, which is also how it is farmed: eat in the
 * Nether with the hunger bar already full and one may drop.
 */
public class ItemGluttonyShard extends ItemFood {

    public ItemGluttonyShard() {
        super(1, 0.1F, false);
        setAlwaysEdible();
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings("deprecation")
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(TextFormatting.GRAY + I18n.translateToLocal("tooltip.forbiddenmagicreborn.shard.gluttony"));
    }
}
