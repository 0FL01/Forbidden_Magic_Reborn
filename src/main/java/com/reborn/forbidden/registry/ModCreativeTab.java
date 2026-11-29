package com.reborn.forbidden.registry;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

import java.util.function.Supplier;

/**
 * Dedicated creative tab for this mod.
 *
 * In 1.12.2 / MCP stable_39 the only abstract member of CreativeTabs is
 * createIcon() (SRG func_78016_d), and it returns an ItemStack - no client-only
 * types are involved, so this class loads fine on a dedicated server.
 *
 * Background: CreativeTabs defaults to "items.png", which no longer exists in
 * 1.12.2. Without overriding it the tab renders against a missing texture, so we
 * point it at the search-tab background that ships with vanilla.
 *
 * The icon is supplied lazily because registry entries are created before the
 * items they point at exist.
 */
public class ModCreativeTab extends CreativeTabs {

    private final Supplier<ItemStack> icon;

    public ModCreativeTab(String label, Supplier<ItemStack> icon) {
        super(label);
        this.icon = icon;
        setBackgroundImageName("item_search.png");
    }

    @Override
    public ItemStack createIcon() {
        ItemStack stack = icon == null ? null : icon.get();
        return stack == null ? ItemStack.EMPTY : stack;
    }

    /**
     * Without this the tab only *paints* the search-box graphic from
     * item_search.png — GuiContainerCreative never creates the text field, so
     * nothing can be typed into it. With it, the vanilla search field appears
     * and filters this tab's items by tooltip text (Chinese and English both
     * work, since tooltips are localized).
     */
    @Override
    public boolean hasSearchBar() {
        return true;
    }
}
