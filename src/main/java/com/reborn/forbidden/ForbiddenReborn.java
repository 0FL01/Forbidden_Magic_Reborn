package com.reborn.forbidden;

import com.reborn.forbidden.recipes.ModRecipes;
import com.reborn.forbidden.registry.MobSpecies;
import com.reborn.forbidden.registry.ModItems;
import com.reborn.forbidden.registry.ModWands;
import com.reborn.forbidden.research.ModResearch;
import net.minecraft.item.Item;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Entry point for the Thaumcraft 4 (1.12.2 / FOREVA) port of Forbidden Magic.
 *
 * Load order matters for aspects: {@link DarkAspects#initAspects()} must run before
 * any other mod reads Aspect.aspects, so it happens at the very top of preInit.
 *
 * Every stage logs what it actually reached, so "the mod is installed but I see
 * no items" can be told apart from "the mod never loaded".
 */
@Mod(
        modid = ForbiddenReborn.MODID,
        name = ForbiddenReborn.NAME,
        version = ForbiddenReborn.VERSION,
        dependencies = "required-after:thaumcraft",
        acceptedMinecraftVersions = "[1.12.2]"
)
public class ForbiddenReborn implements
        zone.rong.mixinbooter.ILateMixinLoader {

    public static final String MODID = "forbiddenmagicreborn";
    public static final String NAME = "Forbidden Magic: Reborn";
    public static final String VERSION = "1.0.0";

    public static final Logger LOG = LogManager.getLogger(NAME);

    @Mod.Instance(MODID)
    public static ForbiddenReborn instance;

    @Override
    public java.util.List<String> getMixinConfigs() {
        // MixinBooter (bundled in this pack) applies our client mixin config.
        return java.util.Collections.singletonList("forbiddenmagicreborn.mixins.json");
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        LOG.info("[FMR] preInit begin");

        // FOREVA c91e6832 replaced numeric focus upgrades with a named Forge
        // registry (hard API break). Our blink focus needs it; refuse to load
        // against an older Thaumcraft jar with a message that says so, instead
        // of failing later with NoSuchMethodError somewhere in the registry.
        try {
            thaumcraft.api.wands.FocusUpgradeType.class
                    .getMethod("get", net.minecraft.util.ResourceLocation.class);
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException(
                    "[FMR] Thaumcraft jar is too old for Forbidden Magic Reborn 1.1.0+: "
                            + "the focus-upgrade named registry API (FOREVA c91e6832, issue #29) is missing. "
                            + "Update Thaumcraft-1.0.0-universal.jar to the release-20261129-c91e683 (or newer) build, "
                            + "on BOTH the server and every client.", e);
        }

        Config.load(event.getSuggestedConfigurationFile());
        LOG.info("[FMR] config loaded");

        // Botania mystery flowers: subtile mapping must exist before any
        // special flower TE loads, same phase Botania registers its own.
        com.reborn.forbidden.botania.ModBotaniaFlowers.registerSubtiles();
        LOG.info("[FMR] botania mystery flowers registered (botania loaded={})",
                net.minecraftforge.fml.common.Loader.isModLoaded("botania"));

        // Must be first: every later stage resolves DarkAspects.* statically.
        DarkAspects.initAspects();
        LOG.info("[FMR] aspects: infernus={} ira={} invidia={} superbia={} gula={} desidia={} luxuria={}",
                DarkAspects.NETHER != null, DarkAspects.WRATH != null, DarkAspects.ENVY != null,
                DarkAspects.PRIDE != null, DarkAspects.GLUTTONY != null, DarkAspects.SLOTH != null,
                DarkAspects.LUST != null);

        // Items and blocks register in RegistryEvent handlers, which FML fires
        // after this method returns.
        LOG.info("[FMR] preInit done");
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ModWands.init();
        LOG.info("[FMR] wand rods: tainted={} infernal={}",
                ModWands.ROD_TAINTED != null, ModWands.ROD_INFERNAL != null);

        // Shadow ink stands in for an ink sac everywhere a black dye is accepted,
        // which is the point of the item (it also carries Tenebrae, not Sensus).
        net.minecraftforge.oredict.OreDictionary.registerOre("dyeBlack",
                new net.minecraft.item.ItemStack(ModItems.resource, 1, ModItems.RES_SHADOW_INK));
        LOG.info("[FMR] shadow ink registered as ore:dyeBlack");

        long itemCount = Item.REGISTRY.getKeys().stream()
                .filter(key -> MODID.equals(key.getNamespace()))
                .count();
        LOG.info("[FMR] items registered under namespace '{}': {}", MODID, itemCount);
        if (itemCount == 0) {
            LOG.error("[FMR] NO ITEMS REGISTERED. RegistryEvent.Register<Item> never reached this mod. "
                    + "Check that Thaumcraft (and its Baubles dependency) loaded first.");
        }

        LOG.info("[FMR] init done");
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        LOG.info("[FMR] postInit begin");

        // Mirrors the original mod's order: everything that touches Thaumcraft
        // registries happens after every other mod has finished registering.
        DarkAspects.addAspects();
        LOG.info("[FMR] object aspect tags attached");

        DarkAspects.addEntityAspects();
        LOG.info("[FMR] entity aspect tags attached");

        // Entity registry is complete now, so the imprinting-crystal species list
        // can be rebuilt before recipes reference it.
        MobSpecies.invalidate();

        // The FORBIDDEN category must exist before ANY ResearchItem registers
        // into it (the Botania entries register from ModRecipes.register(),
        // which runs before ModResearch.register()). Registered here — after
        // FOREVA's own categories — so the category sits below the vanilla
        // research in the thaumonomicon, like the original mod did.
        com.reborn.forbidden.research.ModResearch.registerCategory();

        ModRecipes.register();
        LOG.info("[FMR] recipes registered, total TC recipes={}",
                thaumcraft.api.ThaumcraftApi.getCraftingRecipes() == null
                        ? -1 : thaumcraft.api.ThaumcraftApi.getCraftingRecipes().size());

        // Dark enchantments are only obtainable through the infusion altar,
        // exactly like the original (no enchanting table / anvil path).
        com.reborn.forbidden.enchants.DarkEnchantments.registerInfusionRecipes();
        int infusionEnchCount = 0;
        for (Object recipe : thaumcraft.api.ThaumcraftApi.getCraftingRecipes()) {
            if (recipe instanceof thaumcraft.api.crafting.InfusionEnchantmentRecipe) {
                infusionEnchCount++;
            }
        }
        LOG.info("[FMR] dark enchantment infusion recipes registered, total={}", infusionEnchCount);

        // Lord of Hellfire (original WandOverlord): wand-without-core ignites
        // the block top like a flint and steel, exactly like the original.
        com.reborn.forbidden.WandOverlord wandLord = new com.reborn.forbidden.WandOverlord();
        thaumcraft.api.wands.WandTriggerRegistry.registerWandBlockTrigger(
                wandLord, 1, net.minecraft.init.Blocks.OBSIDIAN, 0);
        thaumcraft.api.wands.WandTriggerRegistry.registerWandBlockTrigger(
                wandLord, 1, net.minecraft.init.Blocks.NETHERRACK, 0);
        LOG.info("[FMR] lord of hellfire wand triggers registered (obsidian + netherrack)");

        ModResearch.register();
        LOG.info("[FMR] research registered, categories={}",
                thaumcraft.api.research.ResearchCategories.researchCategories.size());

        // NOTE: never call CreativeTabs label methods here. Both
        // getTranslatedTabLabel() (@SideOnly CLIENT) and getTabLabel() are
        // stripped/absent on a dedicated-server jar (CatServer crashes with
        // NoSuchMethodError func_78024_c / func_78013_b at this exact line),
        // and this log line is informational only.
        LOG.info("[FMR] imprinting crystals: {} species accepted (allowAllMobs={})",
                MobSpecies.spawnable().size(), Config.allowAllMobs);

        // Touching the focus registers its custom upgrade types (hellfire /
        // pandemonium) with FocusUpgradeType.types; the focal manipulator reads
        // that array, so this must happen before the player opens one.
        com.reborn.forbidden.wands.ItemBlinkFocus.initUpgrades();
        LOG.info("[FMR] blink focus range: {} blocks", Config.blinkRange);

        LOG.info("[FMR] postInit done");
    }
}
