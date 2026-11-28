package com.reborn.forbidden.recipes;

import java.util.ArrayList;

import com.reborn.forbidden.ForbiddenReborn;
import com.reborn.forbidden.registry.ModItems;
import com.reborn.forbidden.registry.ModWands;
import com.reborn.forbidden.research.ModResearch;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.oredict.OreDictionary;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.research.ResearchCategories;
import thaumcraft.api.research.ResearchItem;
import thaumcraft.api.research.ResearchPage;
import vazkii.botania.api.BotaniaAPI;

/**
 * Botania conversion wands, mirroring the original ForbiddenBotany
 * flowerPowerHippymancy() wand section 1:1:
 *
 * - Livingwood / dreamwood rod cores are infusion-crafted in their DORMANT
 *   form and must be dropped... rather, they awaken in a Botania mana pool
 *   (registerManaInfusionRecipe, 10000 mana).
 * - Inert manasteel caps come from the arcane workbench with six manasteel
 *   nuggets; 1000 mana in the pool activates them.
 * - Inert elementium caps use elven elementium nuggets and 27 of each primal;
 *   the active cap is an infusion of the inert one with pixie dust and the
 *   four elemental runes.
 * - Terrasteel caps are a plain shaped recipe from terrasteel nuggets.
 *
 * Two intentional fixes over the original source, which referenced
 * FMResource metas 5 and 9 that never existed (uncraftable recipes there):
 * the dreamwood staff recipe uses Botania's elementium ingot and the
 * elementium cap infusion uses Botania's pixie dust.
 */
public final class ModBotanyWands {

    /**
     * Vanilla recipe registration must happen during
     * RegistryEvent.Register&lt;IRecipe&gt; (fired during the init phase), not in
     * postInit where the Thaumcraft recipe lists are filled.
     */
    @net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = ForbiddenReborn.MODID)
    public static class RecipeRegister {

        public static net.minecraft.item.crafting.IRecipe terrasteelCapRecipe;

        @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
        public static void onRegisterRecipes(
                net.minecraftforge.event.RegistryEvent.Register<net.minecraft.item.crafting.IRecipe> event) {
            if (!Loader.isModLoaded("botania")) {
                return;
            }
            net.minecraftforge.oredict.ShapedOreRecipe recipe =
                    new net.minecraftforge.oredict.ShapedOreRecipe(
                            new ResourceLocation(ForbiddenReborn.MODID, "cap_terrasteel"),
                            new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_TERRASTEEL),
                            "NNN", "N N", 'N', "nuggetTerrasteel");
            recipe.setRegistryName(ForbiddenReborn.MODID, "cap_terrasteel");
            event.getRegistry().register(recipe);
            terrasteelCapRecipe = recipe;
        }

        private RecipeRegister() {
        }
    }

    private ModBotanyWands() {
    }

    public static void register() {
        if (!Loader.isModLoaded("botania")) {
            return;
        }

        // FM's own nugget items join Botania's on the ore dictionary, so the
        // recipes below accept either (original behaviour).
        OreDictionary.registerOre("nuggetManasteel",
                new ItemStack(ModItems.resource, 1, ModItems.RES_MANA_NUGGET));
        OreDictionary.registerOre("nuggetElvenElementium",
                new ItemStack(ModItems.resource, 1, ModItems.RES_ELEMENTIUM_NUGGET));

        ItemStack manaNugget = firstOre("nuggetManasteel");
        ItemStack elementiumNugget = firstOre("nuggetElvenElementium");
        ItemStack livingLog = blockStack("botania", "livingwood");
        ItemStack dreamLog = blockStack("botania", "dreamwood");
        ItemStack elementiumIngot = botaniaItem("elementium");
        ItemStack pixieDust = botaniaItem("pixieDust");

        if (livingLog.isEmpty() || dreamLog.isEmpty() || manaNugget.isEmpty()
                || elementiumNugget.isEmpty() || elementiumIngot.isEmpty() || pixieDust.isEmpty()) {
            ForbiddenReborn.LOG.warn("[FMR] Botania wand recipes skipped: expected items missing");
            return;
        }

        // --- research entries (original keys, original page order) ----------
        new ResearchItem("BOTANY", ModResearch.CATEGORY, new AspectList(), -3, 3, 0,
                botaniaItem("lexicon"))
                .setPages(new ResearchPage("forbiddenmagicreborn.research_page.BOTANY.1"))
                .setParents("SCHOOLS")
                .setRound()
                .setStub()
                .setAutoUnlock()
                .registerResearchItem();

        AspectList rodAspects = new AspectList().add(Aspect.MAGIC, 16).add(Aspect.TREE, 32)
                .add(Aspect.LIFE, 16).add(Aspect.SENSES, 8).add(Aspect.PLANT, 8);
        ItemStack[] rodComponents = {
                manaNugget.copy(), rune(8), rune(0), rune(1), rune(2),
                rune(3), rune(4), rune(5), rune(6), rune(7) };

        ThaumcraftApi.addInfusionCraftingRecipe("ROD_livingwood",
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_LIVINGWOOD_INERT), 3,
                rodAspects, livingLog, rodComponents);
        new ResearchItem("ROD_livingwood", ModResearch.CATEGORY,
                new AspectList().add(Aspect.TREE, 8).add(Aspect.MAGIC, 4).add(Aspect.PLANT, 6),
                -1, 3, 3, new ItemStack(ModItems.wandCore, 1, ModItems.CORE_LIVINGWOOD))
                .setPages(new ResearchPage("forbiddenmagicreborn.research_page.ROD_LIVINGWOOD.1"))
                .setParents("BOTANY", "ROD_silverwood", "INFUSION")
                .setConcealed()
                .registerResearchItem();
        ThaumcraftApi.addWarpToResearch("ROD_livingwood", 2);

        // Livingwood awakening: dormant rod core -> livingwood rod core, 10000 mana.
        BotaniaAPI.registerManaInfusionRecipe(
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_LIVINGWOOD),
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_LIVINGWOOD_INERT), 10000);

        ThaumcraftApi.addArcaneCraftingRecipe("CAP_manasteel",
                new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_MANASTEEL_INERT),
                sixPrimals(6),
                "NNN", "N N", 'N', "nuggetManasteel");
        new ResearchItem("CAP_manasteel", ModResearch.CATEGORY,
                new AspectList().add(Aspect.AURA, 6).add(Aspect.MAGIC, 4).add(Aspect.METAL, 4),
                1, 2, 2, new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_MANASTEEL))
                .setPages(new ResearchPage("forbiddenmagicreborn.research_page.CAP_MANASTEEL.1"))
                .setParents("ROD_livingwood")
                .setConcealed()
                .registerResearchItem();

        // Manasteel cap activation: 1000 mana.
        BotaniaAPI.registerManaInfusionRecipe(
                new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_MANASTEEL),
                new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_MANASTEEL_INERT), 1000);

        ThaumcraftApi.addInfusionCraftingRecipe("ROD_dreamwood",
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_DREAMWOOD_INERT), 3,
                rodAspects.copy(), dreamLog, rodComponents);

        ThaumcraftApi.addArcaneCraftingRecipe("ROD_dreamwood_staff",
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_DREAMWOOD_STAFF),
                sixPrimals(26),
                "__D", "_B_", "B__",
                'B', new ItemStack(ModItems.wandCore, 1, ModItems.CORE_DREAMWOOD),
                'D', elementiumIngot);
        new ResearchItem("ROD_dreamwood_staff", ModResearch.CATEGORY,
                new AspectList().add(Aspect.TREE, 16).add(Aspect.MAGIC, 8).add(Aspect.ELDRITCH, 6),
                1, 3, 2, new ItemStack(ModItems.wandCore, 1, ModItems.CORE_DREAMWOOD_STAFF))
                .setPages(new ResearchPage("forbiddenmagicreborn.research_page.ROD_DREAMWOOD_STAFF.1"))
                .setParents("ROD_livingwood", "ROD_silverwood_staff")
                .setSiblings("ROD_dreamwood")
                .setConcealed()
                .registerResearchItem();
        // The dreamwood rod research was virtual (shown under the staff entry).
        new ResearchItem("ROD_dreamwood", ModResearch.CATEGORY).setVirtual().registerResearchItem();

        // Dreamwood awakening: 10000 mana.
        BotaniaAPI.registerManaInfusionRecipe(
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_DREAMWOOD),
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_DREAMWOOD_INERT), 10000);

        ThaumcraftApi.addArcaneCraftingRecipe("CAP_elementium_inert",
                new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_ELEMENTIUM_INERT),
                sixPrimals(27),
                "NNN", "N N", 'N', "nuggetElvenElementium");
        ThaumcraftApi.addInfusionCraftingRecipe("CAP_elementium",
                new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_ELEMENTIUM), 1,
                new AspectList().add(Aspect.EARTH, 18).add(Aspect.FIRE, 18)
                        .add(Aspect.WATER, 18).add(Aspect.AIR, 18),
                new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_ELEMENTIUM_INERT),
                new ItemStack[] { pixieDust.copy(), rune(0), rune(1), rune(2), rune(3) });
        new ResearchItem("CAP_elementium", ModResearch.CATEGORY,
                new AspectList().add(Aspect.FIRE, 8).add(Aspect.MAGIC, 12)
                        .add(Aspect.WATER, 8).add(Aspect.AIR, 8).add(Aspect.EARTH, 8),
                3, 3, 4, new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_ELEMENTIUM_INERT))
                .setPages(new ResearchPage("forbiddenmagicreborn.research_page.CAP_ELEMENTIUM.1"))
                .setParents("ROD_dreamwood_staff")
                .setConcealed()
                .registerResearchItem();

        // The original used a plain ShapedOreRecipe for the terrasteel cap.
        // Vanilla recipes must register during RegistryEvent.Register<IRecipe>
        // (init phase), so the actual registration lives in RecipeRegister.
        new ResearchItem("CAP_terrasteel", ModResearch.CATEGORY,
                new AspectList().add(Aspect.ENERGY, 1).add(Aspect.METAL, 1),
                3, 2, 1, new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_TERRASTEEL))
                .setPages(new ResearchPage("forbiddenmagicreborn.research_page.CAP_TERRASTEEL.1"),
                        RecipeRegister.terrasteelCapRecipe == null
                                ? new ResearchPage(new ItemStack(ModItems.wandCap, 1,
                                        ModItems.CAP_META_TERRASTEEL))
                                : new ResearchPage(RecipeRegister.terrasteelCapRecipe))
                .setParents("CAP_manasteel")
                .setConcealed()
                .registerResearchItem();

        int count = 0;
        for (Object recipe : ThaumcraftApi.getCraftingRecipes()) {
            if (recipe instanceof thaumcraft.api.crafting.InfusionRecipe
                    || recipe instanceof thaumcraft.api.crafting.IArcaneRecipe) {
                count++;
            }
        }
        ForbiddenReborn.LOG.info("[FMR] Botania wand compat registered (TC recipes total={})", count);
    }

    private static AspectList sixPrimals(int each) {
        return new AspectList().add(Aspect.ORDER, each).add(Aspect.ENTROPY, each)
                .add(Aspect.FIRE, each).add(Aspect.WATER, each)
                .add(Aspect.AIR, each).add(Aspect.EARTH, each);
    }

    /** Botania runes share their meta order across 1.7.10 / 1.12.2. */
    private static ItemStack rune(int meta) {
        ItemStack rune = botaniaItem("rune");
        return rune.isEmpty() ? rune : new ItemStack(rune.getItem(), 1, meta);
    }

    private static ItemStack firstOre(String name) {
        java.util.List<ItemStack> ores = OreDictionary.getOres(name);
        return ores.isEmpty() ? ItemStack.EMPTY : ores.get(0).copy();
    }

    private static ItemStack blockStack(String mod, String block) {
        Block b = Block.getBlockFromName(mod + ":" + block);
        return b == null ? ItemStack.EMPTY : new ItemStack(b);
    }

    public static ItemStack botaniaItem(String name) {
        net.minecraft.item.Item item = net.minecraft.item.Item.getByNameOrId("botania:" + name);
        if (item != null) {
            return new ItemStack(item);
        }
        // Blocks without a same-named ItemBlock (livingwood, dreamwood, the
        // special flowers...) still need to resolve for recipes.
        net.minecraft.block.Block block = net.minecraft.block.Block.getBlockFromName("botania:" + name);
        return block == null ? ItemStack.EMPTY : new ItemStack(block);
    }
}
