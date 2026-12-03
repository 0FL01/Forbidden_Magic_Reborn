package com.reborn.forbidden.mixin.client;

import com.reborn.forbidden.client.search.PinyinSearch;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Pinyin support for the creative inventory search.
 *
 * GuiContainerCreative.updateCreativeSearch (SRG func_147053_i) filters every
 * tooltip line with exactly one literal String.contains call — no hook exists
 * for scripts that don't overlap (typing "ju" can never match 菊). This
 * redirect keeps the vanilla literal check and ORs in a pinyin reading match,
 * so Chinese/English/pinyin all work in the search bar of any search-bar tab
 * (ours, and vanilla's search tab too).
 *
 * Runtime names are written literally (remap = false, no refmap needed):
 * class names in the 1.12.2 SRG environment keep their MCP paths and methods
 * use func_ SRG names, which is exactly what FML's deobfuscating remapper
 * leaves in memory.
 */
@Mixin(value = GuiContainerCreative.class, remap = false)
public abstract class GuiContainerCreativeMixin {

    @Redirect(
            method = {"func_147053_i", "updateCreativeSearch"},
            require = 0,
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/lang/String;contains(Ljava/lang/CharSequence;)Z",
                    remap = false),
            remap = false)
    private boolean forbiddenreborn$pinyinSearch(String tooltipLine, CharSequence query) {
        return tooltipLine.contains(query)
                || PinyinSearch.matches(tooltipLine, query.toString());
    }
}
