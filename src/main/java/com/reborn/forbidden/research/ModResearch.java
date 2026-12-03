package com.reborn.forbidden.research;

import com.reborn.forbidden.Config;
import com.reborn.forbidden.DarkAspects;
import com.reborn.forbidden.ForbiddenReborn;
import com.reborn.forbidden.recipes.ModRecipes;
import com.reborn.forbidden.registry.ModBlocks;
import com.reborn.forbidden.registry.ModItems;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.crafting.CrucibleRecipe;
import thaumcraft.api.crafting.InfusionEnchantmentRecipe;
import thaumcraft.api.crafting.InfusionRecipe;
import thaumcraft.api.research.ResearchCategories;
import thaumcraft.api.research.ResearchItem;
import thaumcraft.api.research.ResearchPage;

/**
 * The "Apocrypha" tab, rebuilt from the original mod's ForbiddenResearch.
 * Layout coordinates, aspect costs, parents, triggers and page order are all
 * copied from the original. Config gates mirror the original's (wrath cage,
 * lust, gluttony variant, emerald transmutation, enchanting).
 */
public final class ModResearch {

    public static final String CATEGORY = "FORBIDDEN";

    private ModResearch() {
    }

    /**
     * The category must exist before ANY ResearchItem registers into it —
     * the Botania entries register from ModRecipes (pre-postInit), so this
     * is hoisted out and called from preInit.
     */
    public static void registerCategory() {
        ResearchCategories.registerCategory(
                CATEGORY,
                new ResourceLocation(ForbiddenReborn.MODID, "textures/misc/tab_forbidden.png"),
                new ResourceLocation(ForbiddenReborn.MODID, "textures/misc/background.png")
        );
    }

    private static Object recipe(String name) {
        return ModRecipes.RECIPES.get(name);
    }

    public static void register() {
        registerCategory();

        // ---- Nether shards branch ----
        new ResearchItem("NETHERSHARDS", CATEGORY, new AspectList(), -8, -5, 0,
                new ItemStack(ModItems.shard, 1, ModItems.SHARD_WRATH))
                .setPages(
                        new ResearchPage("forbiddenmagicreborn.research_page.NETHERSHARDS.1"),
                        new ResearchPage("forbiddenmagicreborn.research_page.NETHERSHARDS.2"),
                        new ResearchPage("forbiddenmagicreborn.research_page.NETHERSHARDS.3"))
                .setStub()
                .setRound()
                .setAutoUnlock()
                .registerResearchItem();

        // Blocks.FIRE has no Item form in 1.12.2, so an ItemStack icon renders
        // as the missing texture — use the dedicated research icon instead.
        new ResearchItem("HELLFIRE", CATEGORY,
                new AspectList().add(Aspect.FIRE, 3).add(DarkAspects.NETHER, 4).add(Aspect.TRAVEL, 2),
                -8, -8, 1, new ResourceLocation(ForbiddenReborn.MODID, "textures/misc/hellfire.png"))
                .setPages(new ResearchPage("forbiddenmagicreborn.research_page.HELLFIRE.1"))
                .setParents("NETHERSHARDS")
                .setAspectTriggers(DarkAspects.NETHER)
                .setHidden()
                .setRound()
                .registerResearchItem();

        new ResearchItem("ROD_infernal", CATEGORY,
                new AspectList().add(DarkAspects.NETHER, 4).add(Aspect.FIRE, 3).add(Aspect.TOOL, 1),
                -11, -4, 3, new ItemStack(ModItems.wandCore, 1, ModItems.CORE_INFERNAL))
                .setPages(
                        new ResearchPage("forbiddenmagicreborn.research_page.ROD_INFERNAL.1"),
                        new ResearchPage((InfusionRecipe) recipe("WandRodInfernal")),
                        new ResearchPage("forbiddenmagicreborn.research_page.ROD_INFERNAL.2"))
                .setParents("NETHERSHARDS", "ROD_silverwood", "INFUSION")
                .setConcealed()
                .registerResearchItem();

        // Collar of Pain (original SUBCOLLAR, lust gated).
        if (Config.lustAspect) {
            new ResearchItem("ROD_profane", CATEGORY,
                    new AspectList().add(DarkAspects.LUST, 4).add(DarkAspects.NETHER, 4).add(Aspect.MAGIC, 3),
                    -9, -8, 2, new ItemStack(ModItems.wandCore, 1, ModItems.CORE_PROFANE))
                    .setPages(new ResearchPage("forbiddenmagicreborn.research_page.ROD_PROFANE.1"),
                            new ResearchPage((InfusionRecipe) recipe("WandRodProfane")))
                    .setParents("NETHERSHARDS", "INFUSION")
                    .setAspectTriggers(DarkAspects.LUST)
                    .setHidden()
                    .setRound()
                    .registerResearchItem();

            new ResearchItem("SUBCOLLAR", CATEGORY,
                    new AspectList().add(Aspect.AURA, 3).add(DarkAspects.LUST, 8).add(Aspect.MAGIC, 3)
                            .add(Aspect.TRAP, 6).add(Aspect.FLESH, 4),
                    -11, -5, 2, new ItemStack(ModItems.collarPain))
                    .setPages(
                            new ResearchPage("forbiddenmagicreborn.research_page.SUBCOLLAR.1"),
                            new ResearchPage((InfusionRecipe) recipe("SubCollar")))
                    .setParents("NETHERSHARDS", "VISAMULET", "INFUSION")
                    .setHidden()
                    .setAspectTriggers(DarkAspects.LUST)
                    .registerResearchItem();
        }

        new ResearchItem("SKULLAXE", CATEGORY,
                new AspectList().add(Aspect.WEAPON, 3).add(DarkAspects.WRATH, 4).add(DarkAspects.NETHER, 1),
                -11, -7, 2, new ItemStack(ModItems.skullAxe))
                .setPages(
                        new ResearchPage("forbiddenmagicreborn.research_page.SKULLAXE.1"),
                        new ResearchPage((InfusionRecipe) recipe("SkullAxe")))
                .setParents("NETHERSHARDS", "THAUMIUM", "INFUSION")
                .setConcealed()
                .registerResearchItem();

        // ---- Gluttony branch ----
        if (Config.gluttony == 0 || Config.gluttony == 2) {
            new ResearchItem("RINGFOOD", CATEGORY,
                    new AspectList().add(DarkAspects.GLUTTONY, 4).add(Aspect.HUNGER, 3).add(Aspect.LIFE, 2),
                    -11, -6, 2, new ItemStack(ModItems.ringNutrition))
                    .setPages(
                            new ResearchPage("forbiddenmagicreborn.research_page.RINGFOOD.1"),
                            new ResearchPage((thaumcraft.api.crafting.IArcaneRecipe) recipe("RingFood")))
                    .setParents("NETHERSHARDS")
                    .registerResearchItem();

            new ResearchItem("ARCANECAKE", CATEGORY,
                    new AspectList().add(DarkAspects.GLUTTONY, 6).add(Aspect.HUNGER, 3).add(Aspect.CRAFT, 2),
                    -12, -6, 2, new ItemStack(ModBlocks.arcaneCake))
                    .setPages(
                            new ResearchPage("forbiddenmagicreborn.research_page.ARCANECAKE.1"),
                            new ResearchPage((InfusionRecipe) recipe("ArcaneCake")))
                    .setParents("NETHERSHARDS", "INFUSION")
                    .setAspectTriggers(DarkAspects.GLUTTONY)
                    .setConcealed()
                    .registerResearchItem();
        }

        new ResearchItem("FOCUSBLINK", CATEGORY,
                new AspectList().add(Aspect.TRAVEL, 3).add(Aspect.ENTROPY, 3).add(DarkAspects.NETHER, 3)
                        .add(DarkAspects.SLOTH, 6),
                -11, -3, 2, new ItemStack(ModItems.blinkFocus))
                .setPages(
                        new ResearchPage("forbiddenmagicreborn.research_page.FOCUSBLINK.1"),
                        new ResearchPage((InfusionRecipe) recipe("FocusBlink")))
                .setParents("NETHERSHARDS", "INFUSION")
                .setConcealed()
                .registerResearchItem();

        new ResearchItem("MORPHTOOLS", CATEGORY,
                new AspectList().add(Aspect.TOOL, 2).add(DarkAspects.ENVY, 3).add(Aspect.EXCHANGE, 2),
                -9, -3, 4, new ItemStack(ModItems.morphPickaxe))
                .setPages(
                        new ResearchPage("forbiddenmagicreborn.research_page.MORPHTOOLS.1"),
                        new ResearchPage((InfusionRecipe) recipe("MorphPick")),
                        new ResearchPage((InfusionRecipe) recipe("MorphSword")),
                        new ResearchPage((InfusionRecipe) recipe("MorphShovel")),
                        new ResearchPage((InfusionRecipe) recipe("MorphAxe")))
                .setParentsHidden("THAUMIUM", "INFUSIONENCHANTMENT")
                .setParents("NETHERSHARDS")
                .setConcealed()
                .registerResearchItem();

        java.util.List<ResearchPage> forkPages = new java.util.ArrayList<>();
        forkPages.add(new ResearchPage("forbiddenmagicreborn.research_page.FORK.1"));
        forkPages.add(new ResearchPage((InfusionRecipe) recipe("Fork")));
        if (Config.wrathCage) {
            forkPages.add(new ResearchPage("WRATHCAGE", "forbiddenmagicreborn.research_page.FORK.wc"));
        }
        new ResearchItem("FORK", CATEGORY,
                new AspectList().add(DarkAspects.NETHER, 3).add(Aspect.MECHANISM, 1).add(Aspect.TOOL, 1),
                -6, -7, 0, new ItemStack(ModItems.diabolistFork))
                .setPages(forkPages.toArray(new ResearchPage[0]))
                .setParents("INFUSION", "NETHERSHARDS", "THAUMIUM")
                .setSecondary()
                .setConcealed()
                .registerResearchItem();

        // ---- Wrath cage ----
        if (Config.wrathCage) {
            new ResearchItem("WRATHCAGE", CATEGORY,
                    new AspectList().add(DarkAspects.WRATH, 5).add(Aspect.MECHANISM, 3).add(Aspect.BEAST, 2),
                    -6, -9, 4, new ItemStack(ModBlocks.wrathCage))
                    .setPages(
                            new ResearchPage("forbiddenmagicreborn.research_page.WRATHCAGE.1"),
                            new ResearchPage((InfusionRecipe) recipe("WrathCage")),
                            new ResearchPage("forbiddenmagicreborn.research_page.WRATHCAGE.2"),
                            new ResearchPage("forbiddenmagicreborn.research_page.WRATHCAGE.3"),
                            new ResearchPage((CrucibleRecipe) recipe("MobCrystal")))
                    .setParents("FORK")
                    .setParentsHidden("INFUSION", "THAUMIUM", "DISTILESSENTIA")
                    .setConcealed()
                    .registerResearchItem();
        }

        // ---- Scribing tools ----
        new ResearchItem("CRYSTALWELL", CATEGORY,
                new AspectList().add(Aspect.MIND, 3).add(Aspect.CRYSTAL, 2).add(Aspect.MAGIC, 1),
                -2, -8, 1, new ItemStack(ModItems.crystalwell))
                .setPages(
                        new ResearchPage("forbiddenmagicreborn.research_page.CRYSTALWELL.1"),
                        new ResearchPage((thaumcraft.api.crafting.IArcaneRecipe) recipe("Crystalwell")))
                .setParents("RESEARCH")
                .registerResearchItem();

        new ResearchItem("PRIMEWELL", CATEGORY,
                new AspectList().add(Aspect.MIND, 3).add(Aspect.ELDRITCH, 6).add(Aspect.CRAFT, 1),
                2, -8, 1, new ItemStack(ModItems.primewell))
                .setPages(
                        new ResearchPage("forbiddenmagicreborn.research_page.PRIMEWELL.1"),
                        new ResearchPage((net.minecraft.item.crafting.IRecipe) recipe("Primewell")))
                .setParents("PRIMPEARL")
                .setConcealed()
                .registerResearchItem();

        if (Config.emeraldTrans) {
            new ResearchItem("TRANSEMERALD", CATEGORY,
                    new AspectList().add(Aspect.CRYSTAL, 2).add(Aspect.EXCHANGE, 5).add(Aspect.GREED, 4),
                    0, -6, 3, new ItemStack(ModItems.resource, 1, ModItems.RES_EMERALD_FRAGMENT))
                    .setPages(
                            new ResearchPage("forbiddenmagicreborn.research_page.TRANSEMERALD.1"),
                            new ResearchPage((CrucibleRecipe) recipe("TransEmerald")))
                    .setSecondary()
                    .setConcealed()
                    .setParents("TRANSGOLD")
                    .registerResearchItem();
        }

        // ---- Umbral rose ----
        new ResearchItem("BLACKFLOWER", CATEGORY,
                new AspectList().add(Aspect.PLANT, 3).add(Aspect.SENSES, 2).add(Aspect.DARKNESS, 4),
                -2, -6, 1, new ItemStack(ModBlocks.inkFlower))
                .setPages(
                        new ResearchPage("forbiddenmagicreborn.research_page.BLACKFLOWER.1"),
                        new ResearchPage((CrucibleRecipe) recipe("BlackFlower")),
                        new ResearchPage((net.minecraft.item.crafting.IRecipe) recipe("BlackInk")))
                .setAspectTriggers(Aspect.SENSES)
                .registerResearchItem();

        new ResearchItem("RIDINGCROP", CATEGORY, new AspectList(), 0, -8, 0,
                new ItemStack(ModItems.ridingCrop))
                .setPages(
                        new ResearchPage("forbiddenmagicreborn.research_page.RIDINGCROP.1"),
                        new ResearchPage((net.minecraft.item.crafting.IRecipe) recipe("RidingCrop")))
                .setStub()
                .setRound()
                .setAutoUnlock()
                .registerResearchItem();

        // ---- Dark enchantments (config: enchanting, as the original) ----
        if (Config.enchanting) {
            new ResearchItem("CONSUMING", CATEGORY,
                    new AspectList().add(Aspect.VOID, 4).add(Aspect.ENTROPY, 3).add(Aspect.MAGIC, 2),
                    -4, -8, 1, enchantIcon("consuming"))
                    .setPages(
                            new ResearchPage("forbiddenmagicreborn.research_page.CONSUMING.1"),
                            new ResearchPage(enchantRecipe("CONSUMING")))
                    .setParents("INFUSIONENCHANTMENT")
                    .setSecondary()
                    .setConcealed()
                    .registerResearchItem();

            new ResearchItem("EDUCATIONAL", CATEGORY,
                    new AspectList().add(Aspect.MIND, 5).add(Aspect.WEAPON, 1).add(Aspect.MAGIC, 3),
                    -4, -7, 2, enchantIcon("educational"))
                    .setPages(
                            new ResearchPage("forbiddenmagicreborn.research_page.EDUCATIONAL.1"),
                            new ResearchPage(enchantRecipe("EDUCATIONAL")))
                    .setParents("INFUSIONENCHANTMENT")
                    .setSecondary()
                    .setConcealed()
                    .registerResearchItem();

            new ResearchItem("WRATH", CATEGORY,
                    new AspectList().add(DarkAspects.WRATH, 16).add(Aspect.WEAPON, 20).add(Aspect.MAGIC, 10),
                    -6, -3, 4, enchantIcon("wrath"))
                    .setPages(
                            new ResearchPage("forbiddenmagicreborn.research_page.WRATH.1"),
                            new ResearchPage(enchantRecipe("WRATH")))
                    .setParents("NETHERSHARDS", "INFUSIONENCHANTMENT")
                    .setConcealed()
                    .registerResearchItem();

            if (Config.greedyEnch) {
                new ResearchItem("GREEDY", CATEGORY,
                        new AspectList().add(Aspect.MAGIC, 2).add(Aspect.WEAPON, 1).add(Aspect.GREED, 3),
                        -6, -5, 2, enchantIcon("greedy"))
                        .setPages(
                                new ResearchPage("forbiddenmagicreborn.research_page.GREEDY.1"),
                                new ResearchPage(enchantRecipe("GREEDY")))
                        .setParents("NETHERSHARDS", "INFUSIONENCHANTMENT")
                        .setConcealed()
                        .registerResearchItem();
            }

            new ResearchItem("CORRUPTING", CATEGORY,
                    new AspectList().add(DarkAspects.NETHER, 5).add(Aspect.CRYSTAL, 2).add(Aspect.EXCHANGE, 1),
                    -6, -4, 1, enchantIcon("corrupting"))
                    .setPages(
                            new ResearchPage("forbiddenmagicreborn.research_page.CORRUPTING.1"),
                            new ResearchPage(enchantRecipe("CORRUPTING")))
                    .setParents("NETHERSHARDS", "INFUSIONENCHANTMENT")
                    .setConcealed()
                    .registerResearchItem();

            new ResearchItem("CLUSTER", CATEGORY,
                    new AspectList().add(Aspect.METAL, 1).add(Aspect.FIRE, 4).add(DarkAspects.ENVY, 3),
                    -10, -1, 3, enchantIcon("lucrative"))
                    .setPages(
                            new ResearchPage("forbiddenmagicreborn.research_page.CLUSTER.1"),
                            new ResearchPage(enchantRecipe("CLUSTER")))
                    .setParents("MORPHTOOLS", "ELEMENTALPICK")
                    .setSecondary()
                    .setConcealed()
                    .registerResearchItem();

            new ResearchItem("IMPACT", CATEGORY,
                    new AspectList().add(Aspect.ENTROPY, 8).add(Aspect.TOOL, 10).add(Aspect.MINE, 16)
                            .add(DarkAspects.ENVY, 10),
                    -9, -1, 3, enchantIcon("impact"))
                    .setPages(
                            new ResearchPage("forbiddenmagicreborn.research_page.IMPACT.1"),
                            new ResearchPage(enchantRecipe("IMPACT")))
                    .setParents("MORPHTOOLS", "ELEMENTALSHOVEL")
                    .setConcealed()
                    .registerResearchItem();

            new ResearchItem("VOIDTOUCHED", CATEGORY,
                    new AspectList().add(Aspect.ELDRITCH, 16).add(Aspect.TOOL, 10).add(Aspect.CRAFT, 8)
                            .add(DarkAspects.ENVY, 32),
                    -8, -1, 4, enchantIcon("voidtouched"))
                    .setPages(
                            new ResearchPage("forbiddenmagicreborn.research_page.VOIDTOUCHED.1"),
                            new ResearchPage(enchantRecipe("VOIDTOUCHED")))
                    .setParents("MORPHTOOLS", "VOIDMETAL")
                    .setConcealed()
                    .registerResearchItem();
        }

        // ---- Schools of magic (any compatible magic mod present) ----
        if (net.minecraftforge.fml.common.Loader.isModLoaded("botania")) {
            new ResearchItem("SCHOOLS", CATEGORY, new AspectList(), -1, 1, 0,
                    new ItemStack(Blocks.ENCHANTING_TABLE))
                    .setPages(new ResearchPage("forbiddenmagicreborn.research_page.SCHOOLS.1"))
                    .setRound()
                    .setStub()
                    .setAutoUnlock()
                    .registerResearchItem();
        }

        // ---- Taint branch ----
        new ResearchItem("TAINTSHOVEL", CATEGORY,
                new AspectList().add(Aspect.CRYSTAL, 3).add(Aspect.TAINT, 2).add(Aspect.TOOL, 1),
                -8, 1, 2, new ItemStack(ModItems.taintShovel))
                .setPages(
                        new ResearchPage("forbiddenmagicreborn.research_page.TAINTSHOVEL.1"),
                        new ResearchPage((InfusionRecipe) recipe("TaintShovel")),
                        new ResearchPage("forbiddenmagicreborn.research_page.TAINTSHOVEL.2"))
                .setParents("THAUMIUM", "INFUSION", "ETHEREALBLOOM")
                .setConcealed()
                .registerResearchItem();

        new ResearchItem("TAINTPICK", CATEGORY,
                new AspectList().add(Aspect.TOOL, 2).add(Aspect.TAINT, 4).add(Aspect.ENTROPY, 3),
                -10, 1, 2, new ItemStack(ModItems.taintPickaxe))
                .setPages(
                        new ResearchPage("forbiddenmagicreborn.research_page.TAINTPICK.1"),
                        new ResearchPage((InfusionRecipe) recipe("TaintPick")))
                .setParents("THAUMIUM", "INFUSION")
                .setConcealed()
                .registerResearchItem();

        new ResearchItem("ROD_tainted", CATEGORY,
                new AspectList().add(Aspect.MAGIC, 4).add(Aspect.TAINT, 5).add(Aspect.TOOL, 2),
                -8, 3, 3, new ItemStack(ModItems.wandCore, 1, ModItems.CORE_TAINTED))
                .setPages(
                        new ResearchPage("forbiddenmagicreborn.research_page.ROD_TAINTED.1"),
                        new ResearchPage((InfusionRecipe) recipe("WandRodTainted")))
                .setParents("ROD_silverwood", "TAINTSHOVEL", "INFUSION")
                .setConcealed()
                .registerResearchItem();

        new ResearchItem("TAINTTREE", CATEGORY,
                new AspectList().add(Aspect.TREE, 4).add(Aspect.TAINT, 6).add(Aspect.POISON, 2)
                        .add(Aspect.PLANT, 3),
                -11, 3, 3, new ItemStack(ModBlocks.taintSapling))
                .setPages(
                        new ResearchPage("forbiddenmagicreborn.research_page.TAINTTREE.1"),
                        new ResearchPage((CrucibleRecipe) recipe("TaintTree")),
                        new ResearchPage((net.minecraft.item.crafting.IRecipe) recipe("TaintPlank")),
                        new ResearchPage(new ItemStack(ModBlocks.taintLog, 1, 0)))
                .setParents("THAUMIUM", "INFUSION", "ETHEREALBLOOM")
                .setConcealed()
                .registerResearchItem();

        new ResearchItem("TAINTSTONE", CATEGORY,
                new AspectList().add(Aspect.EARTH, 4).add(Aspect.TAINT, 6).add(Aspect.ORDER, 2),
                -10, 3, 2, new ItemStack(ModBlocks.taintBrick))
                .setPages(
                        new ResearchPage("forbiddenmagicreborn.research_page.TAINTSTONE.1"),
                        new ResearchPage((thaumcraft.api.crafting.IArcaneRecipe) recipe("TaintStone")),
                        new ResearchPage((net.minecraft.item.crafting.IRecipe) recipe("TaintBrick")))
                .setParents("THAUMIUM", "INFUSION", "ETHEREALBLOOM")
                .setConcealed()
                .registerResearchItem();
    }

    private static ResourceLocation enchantIcon(String name) {
        return new ResourceLocation(ForbiddenReborn.MODID, "textures/misc/" + name + ".png");
    }

    private static InfusionEnchantmentRecipe enchantRecipe(String research) {
        // The infusion enchantment recipes are registered by
        // DarkEnchantments.registerInfusionRecipes before research runs.
        for (Object entry : ThaumcraftApi.getCraftingRecipes()) {
            if (entry instanceof InfusionEnchantmentRecipe) {
                InfusionEnchantmentRecipe ench = (InfusionEnchantmentRecipe) entry;
                if (research.equals(ench.research)) {
                    return ench;
                }
            }
        }
        return null;
    }
}
