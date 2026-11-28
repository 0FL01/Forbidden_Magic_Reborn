package com.reborn.forbidden.botania;

import com.reborn.forbidden.ForbiddenReborn;
import com.reborn.forbidden.registry.ModItems;
import com.reborn.forbidden.recipes.ModBotanyWands;
import com.reborn.forbidden.research.ModResearch;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.research.ResearchItem;
import thaumcraft.api.research.ResearchPage;
import thaumcraft.common.config.ConfigItems;
import vazkii.botania.api.BotaniaAPI;
import vazkii.botania.api.subtile.signature.BasicSignature;

/**
 * The three Forbidden Magic mystery flowers, following the original
 * ForbiddenBotany registration order: whisperweed (research points from mana,
 * chance of temporary warp), euclidaisy (wisp essence from mana,
 * aura-favoured) and tainthistle (burns nearby flux goo for mana).
 *
 * Recipes mirror the original arcane/infusion setups; the original source
 * referenced FMResource metas that never existed, so those were repaired the
 * same way as in ModBotanyWands (knowledge fragment / amber / pixie dust
 * stand in for the broken stacks).
 */
public final class ModBotaniaFlowers {

    private ModBotaniaFlowers() {
    }

    /** Subtile registration: preInit, alongside Botania's own registrations. */
    public static void registerSubtiles() {
        if (!Loader.isModLoaded("botania")) {
            return;
        }
        BotaniaAPI.registerSubTile("whisperweed", SubTileWhisperweed.class);
        BotaniaAPI.registerSubTileSignature(SubTileWhisperweed.class, new BasicSignature("whisperweed"));
        BotaniaAPI.addSubTileToCreativeMenu("whisperweed");

        BotaniaAPI.registerSubTile("euclidaisy", SubTileEuclidaisy.class);
        BotaniaAPI.registerSubTileSignature(SubTileEuclidaisy.class, new BasicSignature("euclidaisy"));
        BotaniaAPI.addSubTileToCreativeMenu("euclidaisy");

        BotaniaAPI.registerSubTile("tainthistle", SubTileTainthistle.class);
        BotaniaAPI.registerSubTileSignature(SubTileTainthistle.class, new BasicSignature("tainthistle"));
        BotaniaAPI.addSubTileToCreativeMenu("tainthistle");
    }

    /** Flower recipes + research: postInit, once the Thaumcraft research exists. */
    public static void registerRecipes() {
        if (!Loader.isModLoaded("botania")) {
            return;
        }

        ItemStack pinkPetal = petal(6);
        ItemStack grayPetal = petal(7);
        ItemStack purplePetal = petal(10);
        ItemStack terrasteel = ModBotanyWands.botaniaItem("terrasteel");
        ItemStack pixieDust = ModBotanyWands.botaniaItem("pixieDust");
        ItemStack quicksilver = thaumResource(3);           // FOREVA meta for quicksilver
        ItemStack knowledgeFragment = thaumResource(9);
        ItemStack amber = thaumResource(6);
        ItemStack taintTendril = thaumResource(12);
        ItemStack runeWrath = rune(12);
        ItemStack runeWinter = rune(11);
        ItemStack runeGluttony = rune(14);
        ItemStack runeAutumn = rune(10);
        ItemStack runeSpring = rune(8);

        if (pinkPetal.isEmpty() || grayPetal.isEmpty() || purplePetal.isEmpty()
                || terrasteel.isEmpty() || pixieDust.isEmpty() || quicksilver.isEmpty()
                || knowledgeFragment.isEmpty() || amber.isEmpty() || taintTendril.isEmpty()
                || runeWrath.isEmpty() || runeWinter.isEmpty() || runeGluttony.isEmpty()
                || runeAutumn.isEmpty() || runeSpring.isEmpty()) {
            ForbiddenReborn.LOG.warn("[FMR] Botania flower recipes skipped: expected items missing");
            return;
        }

        // --- whisperweed: shapeless arcane craft, original component set ------
        // (the original's FMResource meta 6 stack was broken; knowledge fragment
        // and amber are the 1.12.2 equivalents of what the original referenced)
        ItemStack whisperFlower = specialFlower("whisperweed");
        ThaumcraftApi.addShapelessArcaneCraftingRecipe("WHISPERWEED", whisperFlower,
                sixPrimals(10),
                new ItemStack(Blocks.TALLGRASS, 1, 1),
                new ItemStack(ModItems.resource, 1, ModItems.RES_MANA_NUGGET),
                knowledgeFragment.copy(),
                amber.copy(),
                grayPetal.copy(),
                purplePetal.copy(),
                runeGluttony.copy());
        new ResearchItem("WHISPERWEED", ModResearch.CATEGORY,
                new AspectList().add(Aspect.PLANT, 8).add(Aspect.MIND, 10).add(Aspect.SENSES, 4),
                -4, 5, 1, whisperFlower)
                .setPages(new ResearchPage("forbiddenmagicreborn.research_page.WHISPERWEED.1"))
                .setParents("BOTANY")
                .setConcealed()
                .registerResearchItem();

        // --- euclidaisy: infusion, original components (TC resource 14 was the
        // 1.7.10 quicksilver, FOREVA meta 3; the broken resource meta 6 stack
        // became pixie dust) -------------------------------------------------
        ItemStack euclidFlower = specialFlower("euclidaisy");
        ThaumcraftApi.addInfusionCraftingRecipe("EUCLIDAISY", euclidFlower, 8,
                new AspectList().add(Aspect.AURA, 8).add(Aspect.ELDRITCH, 10).add(Aspect.MAGIC, 8),
                pinkPetal.copy(),
                new ItemStack[] { quicksilver.copy(), terrasteel.copy(), pixieDust.copy(),
                        pinkPetal.copy(), pinkPetal.copy(), runeWrath.copy(), runeWinter.copy() });
        new ResearchItem("EUCLIDAISY", ModResearch.CATEGORY,
                new AspectList().add(Aspect.PLANT, 8).add(Aspect.MAGIC, 4).add(Aspect.AURA, 12),
                -3, 5, 2, euclidFlower)
                .setPages(new ResearchPage("forbiddenmagicreborn.research_page.EUCLIDAISY.1"))
                .setParents("BOTANY", "INFUSION")
                .setConcealed()
                .registerResearchItem();

        // --- tainthistle: infusion, original components -----------------------
        ItemStack thistleFlower = specialFlower("tainthistle");
        ThaumcraftApi.addInfusionCraftingRecipe("TAINTHISTLE", thistleFlower, 4,
                new AspectList().add(Aspect.TAINT, 8).add(Aspect.HUNGER, 4)
                        .add(Aspect.AIR, 4).add(Aspect.WATER, 4),
                taintTendril.copy(),
                new ItemStack[] { purplePetal.copy(), purplePetal.copy(), purplePetal.copy(),
                        runeAutumn.copy(), runeSpring.copy() });
        new ResearchItem("TAINTHISTLE", ModResearch.CATEGORY,
                new AspectList().add(Aspect.PLANT, 8).add(Aspect.TAINT, 10).add(Aspect.MAGIC, 4),
                -2, 5, 2, thistleFlower)
                .setPages(new ResearchPage("forbiddenmagicreborn.research_page.TAINTHISTLE.1"))
                .setParents("BOTANY", "INFUSION")
                .setConcealed()
                .registerResearchItem();

        ForbiddenReborn.LOG.info("[FMR] Botania mystery flowers registered");
    }

    private static AspectList sixPrimals(int each) {
        return new AspectList().add(Aspect.ORDER, each).add(Aspect.ENTROPY, each)
                .add(Aspect.FIRE, each).add(Aspect.WATER, each)
                .add(Aspect.AIR, each).add(Aspect.EARTH, each);
    }

    private static ItemStack specialFlower(String type) {
        net.minecraft.item.Item flower = net.minecraft.item.Item.getByNameOrId("botania:specialFlower");
        if (flower == null) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(flower);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("type", type);
        stack.setTagCompound(tag);
        return stack;
    }

    private static ItemStack petal(int color) {
        ItemStack petal = ModBotanyWands.botaniaItem("petal");
        return petal.isEmpty() ? petal : new ItemStack(petal.getItem(), 1, color);
    }

    private static ItemStack rune(int meta) {
        ItemStack rune = ModBotanyWands.botaniaItem("rune");
        return rune.isEmpty() ? rune : new ItemStack(rune.getItem(), 1, meta);
    }

    private static ItemStack thaumResource(int meta) {
        return ConfigItems.itemResource == null ? ItemStack.EMPTY
                : new ItemStack(ConfigItems.itemResource, 1, meta);
    }
}
