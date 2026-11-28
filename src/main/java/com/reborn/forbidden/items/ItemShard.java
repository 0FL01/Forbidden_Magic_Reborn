package com.reborn.forbidden.items;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Deadly shard. One item, seven metadata values, one per sin.
 * Metadata order matches the original mod so old recipes stay readable:
 * 0 wrath, 1 envy, 2 taint, 3 pride, 4 lust, 5 sloth, 6 greed.
 *
 * The tooltip is a per-sin Chinese description resolved from lang keys; it used to
 * be one hardcoded English line shared by all seven, which is why every shard had
 * the same purple sentence under its name.
 */
public class ItemShard extends ItemVariants {

    private static final String[] NAMES = {
            "wrath", "envy", "taint", "pride", "lust", "sloth", "greed"
    };

    public ItemShard() {
        super(NAMES.length);
    }

    public static String sinName(int meta) {
        return meta >= 0 && meta < NAMES.length ? NAMES[meta] : "unknown";
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return stack.getMetadata() == 2 ? EnumRarity.UNCOMMON : EnumRarity.COMMON;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings("deprecation")
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        String key = "tooltip.forbiddenmagicreborn.shard." + sinName(stack.getMetadata());
        tooltip.add(TextFormatting.GRAY + I18n.translateToLocal(key));
    }
}
