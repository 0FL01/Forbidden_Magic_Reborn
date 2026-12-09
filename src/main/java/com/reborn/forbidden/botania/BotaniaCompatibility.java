package com.reborn.forbidden.botania;

import com.reborn.forbidden.recipes.ModBotanyWands;
import net.minecraftforge.fml.common.Loader;

/**
 * Entry point for the optional Botania module. Neither a public signature nor
 * the verification of this class requires a Botania API class.
 */
public final class BotaniaCompatibility {
    private BotaniaCompatibility() {}

    public static boolean registerSubtiles() {
        if (!Loader.isModLoaded("botania")) return false;
        ModBotaniaFlowers.registerSubtiles();
        return true;
    }

    public static void registerRecipes() {
        if (!Loader.isModLoaded("botania")) return;
        ModBotanyWands.register();
        ModBotaniaFlowers.registerRecipes();
    }
}
