package com.reborn.forbidden;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

/**
 * Config mirrors the knobs the original Forbidden Magic exposed, minus the
 * cross-mod toggles that have no meaning without Botania / Blood Magic / AM2.
 */
public final class Config {

    public static boolean lustAspect = true;
    public static boolean gluttonyShard = true;
    public static boolean wrathCage = true;
    // Original ForbiddenRecipes / ForbiddenResearch gates.
    public static boolean enchanting = true;
    public static boolean greedyEnch = true;
    public static boolean emeraldTrans = true;
    public static int gluttony = 0;
    public static boolean infernalRodSelfCharge = true;

    // Botania conversion wands (original FM Config entries).
    public static boolean crossWand = true;
    // Original default: how much mana one 0.01 vis point costs.
    public static int manavis = 8;

    /** 1 in N nether mobs drops a shard. 0 disables drops entirely. */
    public static int shardDropRate = 8;

    public static int wrathCageVisCost = 2;

    /** Essentia drained per mob spawned by the wrath cage. */
    public static int wrathCageEssentiaPerSpawn = 1;

    /**
     * Redstone behaviour of the wrath cage.
     * 0 = ignored (always runs), 1 = needs a signal to run, 2 = a signal pauses it.
     * Defaults to 0 so a cage works as soon as it has a crystal and essentia;
     * mode 2 is what a vanilla spawner does and is easy to trip over by accident.
     */
    public static int wrathCageRedstoneMode = 0;

    /**
     * Mirrors the original mod's "support every mob" switch. Off by default:
     * imprinting crystals only accept the vanilla + Thaumcraft list. Turning it on
     * lets them record any non-boss mob from any installed mod, which the original
     * author warns can damage chunks or the save.
     */
    public static boolean allowAllMobs = false;

    /**
     * Maximum distance the blink focus can reach. Follows the original mod's
     * 1.7.10 source, which traces 128 blocks (the wiki page says 50).
     */
    public static int blinkRange = 128;

    /**
     * Ore dict names the Consuming enchant eats. Same default as the original:
     * dirt;sand;gravel;cobblestone;netherrack.
     */
    public static java.util.List<String> trash = new java.util.ArrayList<>();

    private static Configuration cfg;

    private Config() {
    }

    public static void load(File file) {
        cfg = new Configuration(file);
        try {
            cfg.load();

            lustAspect = cfg.getBoolean("lustAspect", "aspects", lustAspect,
                    "Register the Luxuria (lust) aspect. Disable if the word bothers you.");
            gluttonyShard = cfg.getBoolean("gluttonyShard", "items", gluttonyShard,
                    "Register the gluttony shard as a separate item.");
            wrathCage = cfg.getBoolean("wrathCage", "blocks", wrathCage,
                    "Enable the wrath cage spawner block.");
            enchanting = cfg.getBoolean("enchanting", "enchantments", enchanting,
                    "Enable the dark enchantments and their research (original gate).");
            greedyEnch = cfg.getBoolean("greedyEnch", "enchantments", greedyEnch,
                    "Enable the Capitalist (greedy) enchantment and its recipe (original gate).");
            emeraldTrans = cfg.getBoolean("emeraldTrans", "general", emeraldTrans,
                    "Enable the Emerald Transmutation research and recipe (original gate).");
            gluttony = cfg.getInt("gluttony", "general", gluttony, 0, 2,
                    "0 = cake uses egg/milk and ring uses diamond, 1 = no cake/ring recipes, 2 = both use the star block (original gate).");
            infernalRodSelfCharge = cfg.getBoolean("infernalRodSelfCharge", "wands", infernalRodSelfCharge,
                    "Let the infernal wand rod regenerate vis on its own.");

            crossWand = cfg.getBoolean("crossWand", "compatibility", crossWand,
                    "Disable to remove all Botania conversion wands.");
            manavis = cfg.getInt("manavis", "compatibility", manavis, 0, 1000,
                    "How much mana one 0.01 vis point is worth for the livingwood / dreamwood drain.");

            shardDropRate = cfg.getInt("shardDropRate", "drops", shardDropRate, 0, 1000,
                    "1 in N nether mobs drops a deadly shard. 0 disables.");
            wrathCageVisCost = cfg.getInt("wrathCageVisCost", "blocks", wrathCageVisCost, 0, 100,
                    "Vis drained per spawn cycle by the wrath cage.");

            wrathCageEssentiaPerSpawn = cfg.getInt("wrathCageEssentiaPerSpawn", "blocks",
                    wrathCageEssentiaPerSpawn, 1, 64,
                    "Essentia drained per mob spawned by the wrath cage.");

            wrathCageRedstoneMode = cfg.getInt("wrathCageRedstoneMode", "blocks", wrathCageRedstoneMode, 0, 2,
                    "Wrath cage redstone behaviour: 0 = ignore redstone (always runs), "
                            + "1 = only run while powered, 2 = a signal pauses it (vanilla spawner style).");

            allowAllMobs = cfg.getBoolean("allowAllMobs", "crystals", allowAllMobs,
                    "Let imprinting crystals record every non-boss mob from every installed mod. "
                            + "The original author warns this can corrupt chunks, the game or the save. "
                            + "Leave false to keep the vanilla + Thaumcraft list (42 species).");

            trash.clear();
            String garbage = cfg.get("enchantments", "garbageBlocks",
                    "dirt;sand;gravel;cobblestone;netherrack",
                    "List of OreDict names for garbage blocks, separated by semicolons, "
                            + "for the Consuming enchant to eat").getString();
            for (String block : garbage.split(";")) {
                if (!block.trim().isEmpty()) {
                    trash.add(block.trim());
                }
            }

            blinkRange = cfg.getInt("blinkRange", "wands", blinkRange, 8, 128,
                    "Maximum teleport distance of the blink focus. Matches the original 1.7.10 source (128).");
        } catch (Exception e) {
            throw new RuntimeException("Failed to load " + ForbiddenReborn.NAME + " config", e);
        } finally {
            if (cfg.hasChanged()) {
                cfg.save();
            }
        }
    }
}
