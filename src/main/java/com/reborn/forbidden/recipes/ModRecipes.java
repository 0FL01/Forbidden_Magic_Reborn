package com.reborn.forbidden.recipes;

import com.reborn.forbidden.Config;
import com.reborn.forbidden.DarkAspects;
import com.reborn.forbidden.registry.ModBlocks;
import com.reborn.forbidden.items.ItemMobCrystal;
import com.reborn.forbidden.registry.ModItems;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.crafting.CrucibleRecipe;
import thaumcraft.api.crafting.InfusionRecipe;
import thaumcraft.common.config.ConfigBlocks;
import thaumcraft.common.config.ConfigItems;

/**
 * Every recipe below is copied 1:1 from the original mod's ForbiddenRecipes
 * (recipe types, aspect costs, instability values, component lists). The
 * 1.7.10 ItemApi/BlockApi lookups are mapped to FOREVA's ConfigItems /
 * ConfigBlocks fields, and deadlyShard metas map to ModItems.SHARD_*.
 *
 * Original mappings used here:
 *   itemResource 3 = quicksilver, 5 = zombie brain, 11 = taint slime,
 *   12 = taint tendril, 14 = dust (salis mundus), 16 = void ingot
 *   itemShard 4 = order shard, 5 = entropy shard
 *   blockMagicalLog 0 = greatwood log, 1 = silverwood log
 *   itemBaubleBlanks 1 = ring blank, 2 = amulet blank
 *   itemEldritchObject 3 = primordial pearl
 *   blockCosmeticSolid 4 = warded stone
 */
public final class ModRecipes {

    /** Recipe objects by name, so research pages can embed them. */
    public static final java.util.Map<String, Object> RECIPES = new java.util.HashMap<>();

    private ModRecipes() {
    }

    public static void register() {
        registerOreDict();
        taintTools();
        taintBlocks();
        infernalism();
        gluttony();
        wrathCage();
        enchantments();
        blackFlower();
        crystalwells();
        ridingCrop();
        survivalRecipes();
        ModBotanyWands.register();
        com.reborn.forbidden.botania.ModBotaniaFlowers.registerRecipes();
    }

    /** Original ore dict registrations (ForbiddenRecipes lines 35-36, 108). */
    private static void registerOreDict() {
        OreDictionary.registerOre("resourceTaint",
                new ItemStack(ConfigItems.itemResource, 1, 11));
        OreDictionary.registerOre("resourceTaint",
                new ItemStack(ModItems.shard, 1, ModItems.SHARD_TAINT));
        OreDictionary.registerOre("logWood",
                new ItemStack(ConfigBlocks.blockMagicalLog, 1, OreDictionary.WILDCARD_VALUE));
    }

    // ---- Taint tools: infusion, exactly as the original wrote them ----

    private static void taintTools() {
        InfusionRecipe taintShovel = ThaumcraftApi.addInfusionCraftingRecipe("TAINTSHOVEL",
                new ItemStack(ModItems.taintShovel), 5,
                new AspectList().add(Aspect.HEAL, 8).add(Aspect.CRYSTAL, 24).add(Aspect.MINE, 12),
                new ItemStack(ConfigItems.itemShovelThaumium),
                new ItemStack[]{
                        new ItemStack(ConfigItems.itemShard, 1, 4),
                        new ItemStack(ConfigItems.itemShard, 1, 4),
                        new ItemStack(Items.DIAMOND),
                        new ItemStack(ConfigBlocks.blockMagicalLog, 1, 1)});
        RECIPES.put("TaintShovel", taintShovel);

        InfusionRecipe taintPick = ThaumcraftApi.addInfusionCraftingRecipe("TAINTPICK",
                new ItemStack(ModItems.taintPickaxe), 1,
                new AspectList().add(Aspect.ENTROPY, 8).add(Aspect.MINE, 8).add(Aspect.TAINT, 12),
                new ItemStack(ConfigItems.itemPickThaumium),
                new ItemStack[]{
                        new ItemStack(ConfigItems.itemShard, 1, 5),
                        new ItemStack(ConfigItems.itemShard, 1, 5),
                        new ItemStack(Items.DIAMOND),
                        new ItemStack(ConfigBlocks.blockMagicalLog, 1, 0)});
        RECIPES.put("TaintPick", taintPick);

        InfusionRecipe rodTainted = ThaumcraftApi.addInfusionCraftingRecipe("ROD_tainted",
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_TAINTED), 5,
                new AspectList().add(Aspect.TAINT, 24).add(Aspect.MAGIC, 12).add(Aspect.ENTROPY, 12),
                new ItemStack(ConfigItems.itemResource, 1, 12),
                new ItemStack[]{
                        new ItemStack(ConfigItems.itemResource, 1, 14),
                        shard(ModItems.SHARD_TAINT), shard(ModItems.SHARD_TAINT),
                        shard(ModItems.SHARD_TAINT), shard(ModItems.SHARD_TAINT),
                        shard(ModItems.SHARD_TAINT), shard(ModItems.SHARD_TAINT)});
        RECIPES.put("WandRodTainted", rodTainted);
    }

    // ---- Tainted blocks ----

    private static void taintBlocks() {
        CrucibleRecipe taintTree = ThaumcraftApi.addCrucibleRecipe("TAINTTREE",
                new ItemStack(ModBlocks.taintSapling),
                new ItemStack(Blocks.SAPLING),
                new AspectList().add(Aspect.TAINT, 10).add(Aspect.POISON, 4));
        RECIPES.put("TaintTree", taintTree);

        RECIPES.put("TaintPlank", shaped("taint_planks", new ItemStack(ModBlocks.taintPlanks, 4), "#", '#', ModBlocks.taintLog));

        thaumcraft.api.crafting.IArcaneRecipe taintStone = ThaumcraftApi.addArcaneCraftingRecipe("TAINTSTONE",
                new ItemStack(ModBlocks.taintStone, 9),
                new AspectList().add(Aspect.ENTROPY, 2).add(Aspect.ORDER, 1),
                "SSS", "SXS", "SSS",
                'S', new ItemStack(Blocks.STONE), 'X', "resourceTaint");
        RECIPES.put("TaintStone", taintStone);

        RECIPES.put("TaintBrick", shaped("taint_bricks", new ItemStack(ModBlocks.taintBrick, 4),
                "##", "##", '#', new ItemStack(ModBlocks.taintStone, 1, 0)));
    }

    // ---- Infernalism: shards research branch ----

    private static void infernalism() {
        InfusionRecipe skullAxe = ThaumcraftApi.addInfusionCraftingRecipe("SKULLAXE",
                new ItemStack(ModItems.skullAxe), 1,
                new AspectList().add(DarkAspects.WRATH, 8).add(Aspect.WEAPON, 8).add(DarkAspects.NETHER, 8),
                new ItemStack(ConfigItems.itemAxeThaumium),
                new ItemStack[]{
                        shard(ModItems.SHARD_WRATH), shard(ModItems.SHARD_WRATH),
                        new ItemStack(Items.DIAMOND), new ItemStack(Items.SKULL, 1, 1)});
        RECIPES.put("SkullAxe", skullAxe);
        ThaumcraftApi.addWarpToResearch("SKULLAXE", 1);

        InfusionRecipe rodInfernal = ThaumcraftApi.addInfusionCraftingRecipe("ROD_infernal",
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_INFERNAL), 5,
                new AspectList().add(DarkAspects.NETHER, 32).add(Aspect.MAGIC, 12).add(DarkAspects.PRIDE, 12),
                new ItemStack(Items.BLAZE_ROD),
                new ItemStack[]{
                        new ItemStack(ConfigItems.itemResource, 1, 14),
                        shard(ModItems.SHARD_PRIDE), shard(ModItems.SHARD_PRIDE),
                        new ItemStack(Blocks.SOUL_SAND), new ItemStack(Items.SKULL, 1, 1),
                        new ItemStack(Items.QUARTZ), new ItemStack(Items.BLAZE_POWDER)});
        RECIPES.put("WandRodInfernal", rodInfernal);

        InfusionRecipe focusBlink = ThaumcraftApi.addInfusionCraftingRecipe("FOCUSBLINK",
                new ItemStack(ModItems.blinkFocus), 3,
                new AspectList().add(Aspect.TRAVEL, 25).add(DarkAspects.NETHER, 10)
                        .add(DarkAspects.SLOTH, 10).add(Aspect.ENTROPY, 25),
                new ItemStack(Items.ENDER_PEARL),
                new ItemStack[]{
                        new ItemStack(Items.QUARTZ), shard(ModItems.SHARD_SLOTH),
                        new ItemStack(Items.QUARTZ), shard(ModItems.SHARD_SLOTH),
                        new ItemStack(Items.QUARTZ), shard(ModItems.SHARD_SLOTH)});
        RECIPES.put("FocusBlink", focusBlink);

        ItemStack[] morphComps = {
                shard(ModItems.SHARD_ENVY), shard(ModItems.SHARD_ENVY),
                new ItemStack(Items.DIAMOND),
                new ItemStack(ConfigItems.itemResource, 1, 3),
                new ItemStack(ConfigBlocks.blockMagicalLog, 1, 1)};
        AspectList morphAspects = new AspectList().add(Aspect.EXCHANGE, 32)
                .add(DarkAspects.ENVY, 16).add(Aspect.TOOL, 16);
        RECIPES.put("MorphPick", ThaumcraftApi.addInfusionCraftingRecipe("MORPHTOOLS",
                new ItemStack(ModItems.morphPickaxe), 6,
                copy(morphAspects), new ItemStack(ConfigItems.itemPickThaumium), morphComps));
        RECIPES.put("MorphShovel", ThaumcraftApi.addInfusionCraftingRecipe("MORPHTOOLS",
                new ItemStack(ModItems.morphShovel), 6,
                copy(morphAspects), new ItemStack(ConfigItems.itemShovelThaumium), morphComps));
        RECIPES.put("MorphAxe", ThaumcraftApi.addInfusionCraftingRecipe("MORPHTOOLS",
                new ItemStack(ModItems.morphAxe), 6,
                copy(morphAspects), new ItemStack(ConfigItems.itemAxeThaumium), morphComps));
        RECIPES.put("MorphSword", ThaumcraftApi.addInfusionCraftingRecipe("MORPHTOOLS",
                new ItemStack(ModItems.morphSword), 6,
                new AspectList().add(Aspect.EXCHANGE, 32).add(DarkAspects.ENVY, 16).add(Aspect.WEAPON, 16),
                new ItemStack(ConfigItems.itemSwordThaumium), morphComps));

        InfusionRecipe fork = ThaumcraftApi.addInfusionCraftingRecipe("FORK",
                new ItemStack(ModItems.diabolistFork), 1,
                new AspectList().add(DarkAspects.NETHER, 8).add(Aspect.MECHANISM, 8).add(Aspect.ENERGY, 8),
                new ItemStack(ConfigItems.itemSwordThaumium),
                new ItemStack[]{new ItemStack(Items.QUARTZ), new ItemStack(Items.QUARTZ),
                        new ItemStack(Items.QUARTZ), new ItemStack(Items.REDSTONE)});
        RECIPES.put("Fork", fork);

        // Collar of Pain (original SUBCOLLAR; lust gated).
        if (Config.lustAspect) {
            RECIPES.put("WandRodProfane", ThaumcraftApi.addInfusionCraftingRecipe("ROD_profane",
                    new ItemStack(ModItems.wandCore, 1, ModItems.CORE_PROFANE), 5,
                    new AspectList().add(DarkAspects.NETHER, 24).add(DarkAspects.LUST, 16).add(Aspect.MAGIC, 12),
                    new ItemStack(ConfigBlocks.blockMagicalLog, 1, 0),
                    new ItemStack[]{shard(ModItems.SHARD_LUST), new ItemStack(Items.PAPER),
                            shard(ModItems.SHARD_LUST), new ItemStack(Blocks.SOUL_SAND),
                            new ItemStack(ConfigItems.itemResource, 1, 14)}));

            InfusionRecipe subCollar = ThaumcraftApi.addInfusionCraftingRecipe("SUBCOLLAR",
                    new ItemStack(ModItems.collarPain), 1,
                    new AspectList().add(DarkAspects.LUST, 8).add(Aspect.TRAP, 8)
                            .add(DarkAspects.NETHER, 4).add(Aspect.FLESH, 4),
                    new ItemStack(ConfigItems.itemAmuletVis, 1, 1),
                    new ItemStack[]{
                            shard(ModItems.SHARD_LUST), shard(ModItems.SHARD_LUST),
                            shard(ModItems.SHARD_LUST), new ItemStack(Items.LEAD),
                            new ItemStack(ConfigItems.itemBaubleBlanks, 1, 2)});
            RECIPES.put("SubCollar", subCollar);
        }
    }

    // ---- Gluttony: cake and ring (variant A = gluttony 0, the default) ----

    private static void gluttony() {
        if (Config.gluttony == 0) {
            InfusionRecipe arcaneCake = ThaumcraftApi.addInfusionCraftingRecipe("ARCANECAKE",
                    new ItemStack(ModBlocks.arcaneCake), 3,
                    new AspectList().add(DarkAspects.GLUTTONY, 12).add(Aspect.HUNGER, 24)
                            .add(Aspect.CRAFT, 24),
                    new ItemStack(Items.CAKE),
                    new ItemStack[]{new ItemStack(ConfigItems.itemResource, 1, 14),
                            new ItemStack(Items.EGG), new ItemStack(Items.MILK_BUCKET),
                            new ItemStack(Items.EGG),
                            new ItemStack(ModItems.gluttonyShard), new ItemStack(ModItems.gluttonyShard)});
            RECIPES.put("ArcaneCake", arcaneCake);
            RECIPES.put("RingFood", ThaumcraftApi.addArcaneCraftingRecipe("RINGFOOD",
                    new ItemStack(ModItems.ringNutrition),
                    new AspectList().add(Aspect.ENTROPY, 10).add(Aspect.WATER, 20).add(Aspect.EARTH, 20),
                    " D ", "SXS", " S ",
                    'S', new ItemStack(ModItems.gluttonyShard),
                    'X', new ItemStack(ConfigItems.itemBaubleBlanks, 1, 1),
                    'D', new ItemStack(Items.DIAMOND)));
        } else if (Config.gluttony == 2) {
            InfusionRecipe arcaneCake = ThaumcraftApi.addInfusionCraftingRecipe("ARCANECAKE",
                    new ItemStack(ModBlocks.arcaneCake), 3,
                    new AspectList().add(DarkAspects.GLUTTONY, 12).add(Aspect.HUNGER, 24)
                            .add(Aspect.CRAFT, 24),
                    new ItemStack(Items.CAKE),
                    new ItemStack[]{new ItemStack(ConfigItems.itemResource, 1, 14),
                            new ItemStack(ModBlocks.starBlock), new ItemStack(ModBlocks.starBlock),
                            new ItemStack(Items.EGG),
                            new ItemStack(ModItems.gluttonyShard), new ItemStack(ModItems.gluttonyShard)});
            RECIPES.put("ArcaneCake", arcaneCake);
            RECIPES.put("RingFood", ThaumcraftApi.addArcaneCraftingRecipe("RINGFOOD",
                    new ItemStack(ModItems.ringNutrition),
                    new AspectList().add(Aspect.ENTROPY, 10).add(Aspect.WATER, 20).add(Aspect.EARTH, 20),
                    " D ", "SXS", " S ",
                    'S', new ItemStack(ModItems.gluttonyShard),
                    'X', new ItemStack(ConfigItems.itemBaubleBlanks, 1, 1),
                    'D', new ItemStack(ModBlocks.starBlock)));
        }
    }

    // ---- Wrath cage ----

    private static void wrathCage() {
        if (!Config.wrathCage) {
            return;
        }
        InfusionRecipe wrathCageRecipe = ThaumcraftApi.addInfusionCraftingRecipe("WRATHCAGE",
                new ItemStack(ModBlocks.wrathCage), 10,
                new AspectList().add(DarkAspects.WRATH, 32).add(Aspect.MAGIC, 32)
                        .add(Aspect.BEAST, 32).add(Aspect.MECHANISM, 16),
                new ItemStack(ConfigBlocks.blockCosmeticSolid, 1, 4),
                new ItemStack[]{
                        shard(ModItems.SHARD_WRATH), shard(ModItems.SHARD_WRATH),
                        shard(ModItems.SHARD_WRATH), shard(ModItems.SHARD_WRATH),
                        new ItemStack(Items.DIAMOND), new ItemStack(Items.DIAMOND),
                        new ItemStack(Items.DIAMOND), new ItemStack(Items.DIAMOND),
                        new ItemStack(ConfigBlocks.blockJar), new ItemStack(ConfigBlocks.blockJar),
                        new ItemStack(ConfigBlocks.blockJar)});
        RECIPES.put("WrathCage", wrathCageRecipe);

        // Blank mob crystal: diamond steeped in mind and energy.
        CrucibleRecipe mobCrystal = ThaumcraftApi.addCrucibleRecipe("WRATHCAGE",
                ItemMobCrystal.blank(),
                new ItemStack(Items.DIAMOND),
                new AspectList().add(Aspect.MIND, 10).add(Aspect.ENERGY, 10));
        RECIPES.put("MobCrystal", mobCrystal);
    }

    // ---- Emerald transmutation ----

    private static void enchantments() {
        if (Config.emeraldTrans) {
            // Original used the "nuggetEmerald" ore dict, which no mod in this
            // pack provides; a full emerald is used instead (documented
            // deviation). One emerald yields four emerald fragments.
            CrucibleRecipe transEmerald = ThaumcraftApi.addCrucibleRecipe("TRANSEMERALD",
                    new ItemStack(ModItems.resource, 4, ModItems.RES_EMERALD_FRAGMENT),
                    new ItemStack(Items.EMERALD),
                    new AspectList().add(Aspect.CRYSTAL, 2).add(Aspect.GREED, 2));
            RECIPES.put("TransEmerald", transEmerald);
        }
    }

    // ---- Umbral rose and shadow ink ----

    private static void blackFlower() {
        CrucibleRecipe blackFlower = ThaumcraftApi.addCrucibleRecipe("BLACKFLOWER",
                new ItemStack(ModBlocks.roseBush),
                new ItemStack(Blocks.DOUBLE_PLANT, 1, 4),
                new AspectList().add(Aspect.DARKNESS, 8).add(Aspect.LIFE, 5));
        RECIPES.put("BlackFlower", blackFlower);
        // BlackInk: one umbral rose grinds into two vials of shadow ink.
        RECIPES.put("BlackInk", shaped("shadow_ink", new ItemStack(ModItems.resource, 2, ModItems.RES_SHADOW_INK),
                "#", '#', ModBlocks.inkFlower));
    }

    // ---- Scribing tools ----

    private static void crystalwells() {
        RECIPES.put("Crystalwell", ThaumcraftApi.addShapelessArcaneCraftingRecipe("CRYSTALWELL",
                new ItemStack(ModItems.crystalwell),
                new AspectList().add(Aspect.WATER, 1).add(Aspect.ORDER, 1),
                new ItemStack(ConfigItems.itemInkwell, 1, 32767), "dyeBlack",
                new ItemStack(ConfigItems.itemShard, 1, 32767),
                new ItemStack(ConfigItems.itemShard, 1, 32767)));
        // Primewell: the primordial pearl is a catalyst and must survive the
        // craft, so this stays a plain recipe (arcane recipes cannot return it).
        CatalystShapelessRecipe primewellRecipe = new CatalystShapelessRecipe(
                new ItemStack(ModItems.primewell), ConfigItems.itemEldritchObject, 3,
                new ItemStack(Items.FEATHER),
                new ItemStack(ConfigItems.itemEldritchObject, 1, 3),
                new ItemStack(Items.GLASS_BOTTLE));
        primewellRecipe.setRegistryName(
                new ResourceLocation(com.reborn.forbidden.ForbiddenReborn.MODID, "primewell"));
        ForgeRegistries.RECIPES.register(primewellRecipe);
        RECIPES.put("Primewell", primewellRecipe);
    }

    // ---- Misc ----

    private static void ridingCrop() {
        RECIPES.put("RidingCrop", shaped("riding_crop", new ItemStack(ModItems.ridingCrop),
                "X", "#", "#", '#', new ItemStack(Items.STICK), 'X', new ItemStack(Items.LEATHER)));
    }

    /**
     * Support recipes with no original counterpart that the pack still needs:
     * tainted log smelting and the beacon-base star block (an explicit user
     * request), plus the emerald smelting bonus from the original's infernal
     * furnace.
     */
    private static void survivalRecipes() {
        net.minecraftforge.fml.common.registry.GameRegistry.addSmelting(
                ModBlocks.taintLog, new ItemStack(ModItems.taintCoal), 0.15F);
        ThaumcraftApi.addSmeltingBonus(new ItemStack(Items.EMERALD),
                new ItemStack(ModItems.resource, 1, ModItems.RES_EMERALD_FRAGMENT));
        shaped("star_block", new ItemStack(ModBlocks.starBlock),
                "###", "###", "###", '#', new ItemStack(Items.NETHER_STAR));
        shapeless("star_block_back", new ItemStack(Items.NETHER_STAR, 9), ModBlocks.starBlock);
    }

    // ---- helpers ----

    private static ItemStack shard(int meta) {
        return new ItemStack(ModItems.shard, 1, meta);
    }

    private static AspectList copy(AspectList list) {
        AspectList out = new AspectList();
        for (Aspect aspect : list.getAspects()) {
            if (aspect != null) {
                out.add(aspect, list.getAmount(aspect));
            }
        }
        return out;
    }

    private static ShapedOreRecipe shaped(String name, ItemStack result, Object... recipe) {
        ShapedOreRecipe r = new ShapedOreRecipe(null, result, recipe);
        r.setRegistryName(new ResourceLocation(com.reborn.forbidden.ForbiddenReborn.MODID, name));
        ForgeRegistries.RECIPES.register(r);
        return r;
    }

    private static ShapelessOreRecipe shapeless(String name, ItemStack result, Object... inputs) {
        ShapelessOreRecipe r = new ShapelessOreRecipe(null, result, inputs);
        r.setRegistryName(new ResourceLocation(com.reborn.forbidden.ForbiddenReborn.MODID, name));
        ForgeRegistries.RECIPES.register(r);
        return r;
    }
}
