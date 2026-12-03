package com.reborn.forbidden.recipes;

import java.util.ArrayList;
import java.util.List;

import com.reborn.forbidden.ForbiddenReborn;
import com.reborn.forbidden.registry.ModItems;
import com.reborn.forbidden.research.ModResearch;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.oredict.OreDictionary;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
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
 *
 * Research registration is INDEPENDENT of the recipe component lookups: a
 * missing Botania item must skip at most the recipes, never silently delete
 * the whole thaumonomicon branch.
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

        // Botania r1.10-364.4 registers NO nugget oredict entries (the original
        // 1.7.10 Botania did, which is what the original FM recipes relied on).
        // Its nuggets are metas of botania:manaresource — register them so the
        // nuggetTerrasteel / nuggetManasteel / nuggetElvenElementium recipes are
        // craftable.
        registerBotaniaNuggetOre("nuggetManasteel", "manasteelNugget");
        registerBotaniaNuggetOre("nuggetTerrasteel", "terrasteelNugget");
        registerBotaniaNuggetOre("nuggetElvenElementium", "elementiumNugget");

        List<ResearchPage> dreamwood = new ArrayList<>();
        dreamwood.add(new ResearchPage("forbiddenmagicreborn.research_page.ROD_DREAMWOOD_STAFF.1"));
        List<ResearchPage> elementium = new ArrayList<>();
        elementium.add(new ResearchPage("forbiddenmagicreborn.research_page.CAP_ELEMENTIUM.1"));
        registerRecipes(dreamwood, elementium);
        registerResearch(dreamwood, elementium);

        ForbiddenReborn.LOG.info("[FMR] Botania wand compat done");
    }

    // ---- research: registered unconditionally -------------------------------

    private static void registerResearch(List<ResearchPage> dreamwood, List<ResearchPage> elementium) {
        new ResearchItem("BOTANY", ModResearch.CATEGORY, new AspectList(), -3, 3, 0,
                fallbackIcon(botaniaItem("lexicon")))
                .setPages(new ResearchPage("forbiddenmagicreborn.research_page.BOTANY.1"))
                .setParents("SCHOOLS")
                .setRound()
                .setStub()
                .setAutoUnlock()
                .registerResearchItem();

        new ResearchItem("ROD_livingwood", ModResearch.CATEGORY,
                new AspectList().add(Aspect.TREE, 8).add(Aspect.MAGIC, 4).add(Aspect.PLANT, 6),
                -1, 3, 3, new ItemStack(ModItems.wandCore, 1, ModItems.CORE_LIVINGWOOD))
                .setPages(new ResearchPage("forbiddenmagicreborn.research_page.ROD_LIVINGWOOD.1"))
                .setParents("BOTANY", "ROD_silverwood", "INFUSION")
                .setConcealed()
                .registerResearchItem();
        ThaumcraftApi.addWarpToResearch("ROD_livingwood", 2);

        new ResearchItem("CAP_manasteel", ModResearch.CATEGORY,
                new AspectList().add(Aspect.AURA, 6).add(Aspect.MAGIC, 4).add(Aspect.METAL, 4),
                1, 2, 2, new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_MANASTEEL))
                .setPages(new ResearchPage("forbiddenmagicreborn.research_page.CAP_MANASTEEL.1"))
                .setParents("ROD_livingwood")
                .setConcealed()
                .registerResearchItem();

        new ResearchItem("ROD_dreamwood_staff", ModResearch.CATEGORY,
                new AspectList().add(Aspect.TREE, 16).add(Aspect.MAGIC, 8).add(Aspect.ELDRITCH, 6),
                1, 3, 2, new ItemStack(ModItems.wandCore, 1, ModItems.CORE_DREAMWOOD_STAFF))
                .setPages(dreamwood.toArray(new ResearchPage[0]))
                .setParents("ROD_livingwood", "ROD_silverwood_staff")
                .setSiblings("ROD_dreamwood")
                .setConcealed()
                .registerResearchItem();
        // The dreamwood rod research was virtual (shown under the staff entry).
        new ResearchItem("ROD_dreamwood", ModResearch.CATEGORY).setVirtual().registerResearchItem();

        new ResearchItem("CAP_elementium", ModResearch.CATEGORY,
                new AspectList().add(Aspect.FIRE, 8).add(Aspect.MAGIC, 12)
                        .add(Aspect.WATER, 8).add(Aspect.AIR, 8).add(Aspect.EARTH, 8),
                3, 3, 4, new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_ELEMENTIUM_INERT))
                .setPages(elementium.toArray(new ResearchPage[0]))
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

        ForbiddenReborn.LOG.info("[FMR] Botania wand research registered");
    }

    /** Never hand the thaumonomicon an empty icon stack — fall back to a book. */
    private static ItemStack fallbackIcon(ItemStack stack) {
        return stack.isEmpty() ? new ItemStack(net.minecraft.init.Items.WRITABLE_BOOK) : stack;
    }

    // ---- recipes: registered when every component resolves ------------------

    private static void registerRecipes(List<ResearchPage> dreamwood, List<ResearchPage> elementium) {
        ItemStack manaNugget = firstOre("nuggetManasteel");
        ItemStack elementiumNugget = firstOre("nuggetElvenElementium");
        ItemStack livingLog = blockStack("botania", "livingwood");
        ItemStack dreamLog = blockStack("botania", "dreamwood");
        ItemStack elementiumIngot = botaniaMaterial("elementium");
        ItemStack pixieDust = botaniaMaterial("pixieDust");

        java.util.List<String> missing = new ArrayList<>();
        if (livingLog.isEmpty()) missing.add("botania:livingwood");
        if (dreamLog.isEmpty()) missing.add("botania:dreamwood");
        if (manaNugget.isEmpty()) missing.add("ore:nuggetManasteel");
        if (elementiumNugget.isEmpty()) missing.add("ore:nuggetElvenElementium");
        if (elementiumIngot.isEmpty()) missing.add("botania:elementium (manaresource meta 7)");
        if (pixieDust.isEmpty()) missing.add("botania:pixieDust (manaresource meta 8)");
        if (!missing.isEmpty()) {
            ForbiddenReborn.LOG.warn("[FMR] Botania wand recipes skipped, missing components: {}",
                    String.join(", ", missing));
            return;
        }

        // --- original component sets (original keys, original page order) ----
        AspectList rodAspects = new AspectList().add(Aspect.MAGIC, 16).add(Aspect.TREE, 32)
                .add(Aspect.LIFE, 16).add(Aspect.SENSES, 8).add(Aspect.PLANT, 8);
        ItemStack[] rodComponents = {
                manaNugget.copy(), rune(8), rune(0), rune(1), rune(2),
                rune(3), rune(4), rune(5), rune(6), rune(7) };

        ThaumcraftApi.addInfusionCraftingRecipe("ROD_livingwood",
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_LIVINGWOOD_INERT), 3,
                rodAspects, livingLog, rodComponents);

        // Livingwood awakening: dormant rod core -> livingwood rod core, 10000 mana.
        BotaniaAPI.registerManaInfusionRecipe(
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_LIVINGWOOD),
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_LIVINGWOOD_INERT), 10000);

        ThaumcraftApi.addArcaneCraftingRecipe("CAP_manasteel",
                new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_MANASTEEL_INERT),
                sixPrimals(6),
                "NNN", "N N", 'N', "nuggetManasteel");

        // Manasteel cap activation: 1000 mana.
        BotaniaAPI.registerManaInfusionRecipe(
                new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_MANASTEEL),
                new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_MANASTEEL_INERT), 1000);

        dreamwood.add(new ResearchPage(ThaumcraftApi.addInfusionCraftingRecipe("ROD_dreamwood_staff",
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_DREAMWOOD_INERT), 3,
                rodAspects.copy(), dreamLog, rodComponents)));

        dreamwood.add(new ResearchPage(ThaumcraftApi.addArcaneCraftingRecipe("ROD_dreamwood_staff",
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_DREAMWOOD_STAFF),
                sixPrimals(26),
                "  D", " B ", "B  ",
                'B', new ItemStack(ModItems.wandCore, 1, ModItems.CORE_DREAMWOOD),
                'D', elementiumIngot)));

        // Dreamwood awakening: 10000 mana.
        BotaniaAPI.registerManaInfusionRecipe(
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_DREAMWOOD),
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_DREAMWOOD_INERT), 10000);

        elementium.add(new ResearchPage(ThaumcraftApi.addArcaneCraftingRecipe("CAP_elementium",
                new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_ELEMENTIUM_INERT),
                sixPrimals(27),
                "NNN", "N N", 'N', "nuggetElvenElementium")));
        elementium.add(new ResearchPage(ThaumcraftApi.addInfusionCraftingRecipe("CAP_elementium",
                new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_ELEMENTIUM), 1,
                new AspectList().add(Aspect.EARTH, 18).add(Aspect.FIRE, 18)
                        .add(Aspect.WATER, 18).add(Aspect.AIR, 18),
                new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_ELEMENTIUM_INERT),
                new ItemStack[] { pixieDust.copy(), rune(0), rune(1), rune(2), rune(3) })));

        ForbiddenReborn.LOG.info("[FMR] Botania wand recipes registered");
    }

    // ---- helpers ------------------------------------------------------------

    private static AspectList sixPrimals(int each) {
        return new AspectList().add(Aspect.ORDER, each).add(Aspect.ENTROPY, each)
                .add(Aspect.FIRE, each).add(Aspect.WATER, each)
                .add(Aspect.AIR, each).add(Aspect.EARTH, each);
    }

    /** Botania rune item metas: 0 water .. 7 winter, 8 mana .. 15 pride. */
    private static ItemStack rune(int meta) {
        ItemStack rune = botaniaItem("rune");
        return rune.isEmpty() ? rune : new ItemStack(rune.getItem(), 1, meta);
    }

    private static void registerBotaniaNuggetOre(String oreName, String variant) {
        ItemStack nugget = botaniaMaterial(variant);
        if (!nugget.isEmpty()) {
            OreDictionary.registerOre(oreName, nugget);
        } else {
            ForbiddenReborn.LOG.warn("[FMR] could not resolve Botania material '{}' for oredict {}", variant, oreName);
        }
    }

    /**
     * A Botania material by its item name (manasteel, pixieDust, terrasteel,
     * elementium, the nuggets...). Newer Botania builds ship these as separate
     * items; r1.10-364.4 packs them all into metas of botania:manaresource,
     * where each meta's unlocalized name is "item.botania:<variant>".
     */
    public static ItemStack botaniaMaterial(String variant) {
        ItemStack direct = botaniaItem(variant);
        if (!direct.isEmpty()) {
            return direct;
        }
        ItemStack manaResource = botaniaItem("manaResource");
        if (manaResource.isEmpty()) {
            return ItemStack.EMPTY;
        }
        net.minecraft.item.Item item = manaResource.getItem();
        for (int meta = 0; meta < 24; meta++) {
            ItemStack stack = new ItemStack(item, 1, meta);
            String key = item.getTranslationKey(stack);    // item.botania:pixieDust (or item.pixieDust)
            String tail = key.substring(key.indexOf('.') + 1);
            int colon = tail.indexOf(':');
            if (colon >= 0) {
                tail = tail.substring(colon + 1);
            }
            if (tail.equalsIgnoreCase(variant)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack firstOre(String name) {
        java.util.List<ItemStack> ores = OreDictionary.getOres(name);
        return ores.isEmpty() ? ItemStack.EMPTY : ores.get(0).copy();
    }

    private static ItemStack blockStack(String mod, String block) {
        Block b = Block.getBlockFromName(mod + ":" + block);
        if (b == null) {
            b = Block.getBlockFromName(mod + ":" + block.toLowerCase(java.util.Locale.ROOT));
        }
        if (b == null) {
            // Last resort: scan the block registry (survives any casing change
            // a runtime patch like CatServer applies to registry keys).
            for (ResourceLocation key : net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getKeys()) {
                if (mod.equals(key.getNamespace()) && key.getPath().equalsIgnoreCase(block)) {
                    b = net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(key);
                    break;
                }
            }
        }
        return b == null ? ItemStack.EMPTY : new ItemStack(b);
    }

    public static ItemStack botaniaItem(String name) {
        net.minecraft.item.Item item = net.minecraft.item.Item.getByNameOrId("botania:" + name);
        if (item == null) {
            // CatServer / dedicated servers lowercase registry keys, so names
            // with capitals (pixieDust) resolve only via the lowercase form.
            item = net.minecraft.item.Item.getByNameOrId(
                    "botania:" + name.toLowerCase(java.util.Locale.ROOT));
        }
        if (item == null) {
            // Last resort: scan the item registry — handles any casing variant
            // (pixiedust, pixie_dust, pixieDust) without guessing spellings.
            String wanted = name.toLowerCase(java.util.Locale.ROOT).replace("_", "");
            for (ResourceLocation key : net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getKeys()) {
                if ("botania".equals(key.getNamespace())) {
                    String path = key.getPath().toLowerCase(java.util.Locale.ROOT).replace("_", "");
                    if (path.equals(wanted)) {
                        item = net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(key);
                        break;
                    }
                }
            }
        }
        if (item != null) {
            return new ItemStack(item);
        }
        // Blocks without a same-named ItemBlock (livingwood, dreamwood, the
        // special flowers...) still need to resolve for recipes.
        String lower = name.toLowerCase(java.util.Locale.ROOT);
        net.minecraft.block.Block block = net.minecraft.block.Block.getBlockFromName("botania:" + name);
        if (block == null) {
            block = net.minecraft.block.Block.getBlockFromName("botania:" + lower);
        }
        return block == null ? ItemStack.EMPTY : new ItemStack(block);
    }
}
