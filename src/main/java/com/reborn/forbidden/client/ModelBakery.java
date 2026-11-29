package com.reborn.forbidden.client;

import com.reborn.forbidden.ForbiddenReborn;
import com.reborn.forbidden.items.ItemMobCrystal;
import com.reborn.forbidden.items.tools.MorphPhases;
import com.reborn.forbidden.items.ItemShard;
import com.reborn.forbidden.registry.ModBlocks;
import com.reborn.forbidden.registry.ModItems;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Metadata items need one model location per subtype; 1.12.2 does not infer it
 * from getTranslationKey. Client only, so this never loads on a dedicated server.
 */
@Mod.EventBusSubscriber(modid = ForbiddenReborn.MODID, value = Side.CLIENT)
public final class ModelBakery {

    private ModelBakery() {
    }

    @SubscribeEvent
    public static void onModelRegistry(ModelRegistryEvent event) {
        // Botania mystery flowers: the special flower block/item resolve their
        // subtile-specific models through Botania's registry, which must be
        // filled before the bake. Gated so the class is never loaded without
        // Botania present.
        if (net.minecraftforge.fml.common.Loader.isModLoaded("botania")) {
            // Mirrors ExtraBotany's proven pattern (verified working in this
            // pack): blockstate + textures live in the BOTANIA domain, the
            // blockstate defines normal (cross) and inventory (item) variants.
            // The MRL must resolve through a blockstate json, not a raw model
            // path — Botania bakes these as dependencies via
            // ModelLoaderRegistry.getModelOrMissing.
            for (String flower : new String[] {"whisperweed", "euclidaisy", "tainthistle"}) {
                vazkii.botania.api.BotaniaAPIClient.registerSubtileModel(flower,
                        new ModelResourceLocation("botania:" + flower, "normal"),
                        new ModelResourceLocation("botania:" + flower, "inventory"));
            }
        }

        // Cosmic neutronium sceptre: reuse FOREVA's wand TEISR mesh so the
        // sceptre form renders with the same rod/cap NBT-driven model.
        ModelResourceLocation wandModel = new ModelResourceLocation(
                "thaumcraft:wandcasting_tesr", "inventory");
        ModelLoader.setCustomMeshDefinition(ModItems.wandCosmicSceptre, stack -> wandModel);
        ModelLoader.setCustomModelResourceLocation(ModItems.wandCosmicSceptre, 0, wandModel);

        // Wrath cage: draw the spinning caged creature, like a vanilla spawner.
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                com.reborn.forbidden.tiles.TileWrathCage.class,
                new com.reborn.forbidden.client.TileWrathCageRenderer());

        for (int meta = 0; meta < 7; meta++) {
            bind(ModItems.shard, meta, "deadly_shard_" + ItemShard.sinName(meta));
        }
        bind(ModItems.gluttonyShard, 0, "gluttony_shard");
        bind(ModItems.resource, ModItems.RES_EMERALD_FRAGMENT, "resource_emerald_fragment");
        bind(ModItems.resource, ModItems.RES_SHADOW_INK, "resource_shadow_ink");
        bind(ModItems.resource, ModItems.RES_TAINTED_BLOOD, "resource_tainted_blood");
        bind(ModItems.resource, ModItems.RES_MANA_NUGGET, "resource_mana_nugget");
        bind(ModItems.resource, ModItems.RES_ELEMENTIUM_NUGGET, "resource_elementium_nugget");
        bind(ModItems.wandCore, ModItems.CORE_TAINTED, "wand_core_tainted");
        bind(ModItems.wandCore, ModItems.CORE_INFERNAL, "wand_core_infernal");
        bind(ModItems.wandCore, ModItems.CORE_PROFANE, "wand_core_profane");
        bind(ModItems.wandCore, ModItems.CORE_LIVINGWOOD, "wand_core_livingwood");
        bind(ModItems.wandCore, ModItems.CORE_LIVINGWOOD_INERT, "wand_core_livingwood_inert");
        bind(ModItems.wandCore, ModItems.CORE_DREAMWOOD, "wand_core_dreamwood");
        bind(ModItems.wandCore, ModItems.CORE_DREAMWOOD_INERT, "wand_core_dreamwood_inert");
        bind(ModItems.wandCore, ModItems.CORE_DREAMWOOD_STAFF, "wand_core_dreamwood_staff");
        bind(ModItems.wandCap, ModItems.CAP_META_TERRASTEEL, "wand_cap_terrasteel");
        bind(ModItems.wandCap, ModItems.CAP_META_MANASTEEL, "wand_cap_manasteel");
        bind(ModItems.wandCap, ModItems.CAP_META_MANASTEEL_INERT, "wand_cap_manasteel_inert");
        bind(ModItems.wandCap, ModItems.CAP_META_ELEMENTIUM, "wand_cap_elementium");
        bind(ModItems.wandCap, ModItems.CAP_META_ELEMENTIUM_INERT, "wand_cap_elementium_inert");
        // Imprinting crystals: only blank vs. imprinted exist now, the species is
        // stored in NBT so a single model covers every mob in the pack.
        bind(ModItems.mobCrystal, ItemMobCrystal.BLANK, "mob_crystal_blank");
        bind(ModItems.mobCrystal, ItemMobCrystal.FILLED, "mob_crystal_filled");
        // Metas 2-4 only exist in pre-NBT saves; point them at the filled model so
        // those leftovers render instead of the purple/black missing texture.
        for (int legacy = 2; legacy <= 4; legacy++) {
            bind(ModItems.mobCrystal, legacy, "mob_crystal_filled");
        }

        bindItem(ModItems.taintFruit, "taint_fruit");
        bindItem(ModItems.taintCoal, "taint_coal");

        bindItem(ModItems.taintShovel, "taint_shovel");
        bindItem(ModItems.taintPickaxe, "taint_pickaxe");
        bindItem(ModItems.morphPickaxe, "morph_pickaxe");
        bindItem(ModItems.morphShovel, "morph_shovel");
        bindItem(ModItems.morphAxe, "morph_axe");
        bindItem(ModItems.morphSword, "morph_sword");
        bindItem(ModItems.skullAxe, "skull_axe");
        bindItem(ModItems.diabolistFork, "diabolist_fork");
        bindItem(ModItems.ridingCrop, "riding_crop");
        bindItem(ModItems.crystalwell, "crystalwell");
        bindItem(ModItems.primewell, "primewell");
        bindItem(ModItems.ringNutrition, "ring_nutrition");
        bindItem(ModItems.collarPain, "collar_pain");
        bindItem(ModItems.blinkFocus, "focus_blink");

        // Every ItemBlock gets its model bound explicitly. Relying on the default
        // resolution left most of them rendering the missing model, while the one
        // block that was bound by hand (wrath cage) always looked right.
        bindItem(Item.getItemFromBlock(ModBlocks.wrathCage), "wrath_cage");
        bindItem(Item.getItemFromBlock(ModBlocks.arcaneCake), "arcane_cake_item");
        bindItem(Item.getItemFromBlock(ModBlocks.starBlock), "star_block");
        bindItem(Item.getItemFromBlock(ModBlocks.taintLog), "taint_log");
        bindItem(Item.getItemFromBlock(ModBlocks.taintPlanks), "taint_planks");
        bindItem(Item.getItemFromBlock(ModBlocks.taintLeaves), "taint_leaves");
        bindItem(Item.getItemFromBlock(ModBlocks.taintSapling), "taint_sapling");
        bindItem(Item.getItemFromBlock(ModBlocks.taintStone), "taint_stone");
        bind(Item.getItemFromBlock(ModBlocks.taintStone), 1, "taint_stone_brick");
        bindItem(Item.getItemFromBlock(ModBlocks.taintBrick), "taint_stone_brick");
        bindItem(Item.getItemFromBlock(ModBlocks.roseBush), "rose_bush");
        bindItem(Item.getItemFromBlock(ModBlocks.inkFlower), "ink_flower");
    }

    /** Two-pass chameleon rendering: tint the grayscale eye overlay by phase. */
    @SubscribeEvent
    public static void onItemColors(net.minecraftforge.client.event.ColorHandlerEvent.Item event) {
        event.getItemColors().registerItemColorHandler(
                (stack, layer) -> layer == 1 ? MorphPhases.phaseColour(stack) : -1,
                ModItems.morphSword, ModItems.morphPickaxe, ModItems.morphShovel, ModItems.morphAxe);
    }

    private static void bind(Item item, int meta, String model) {
        if (item == null) {
            return;
        }
        ModelLoader.setCustomModelResourceLocation(item, meta,
                new ModelResourceLocation(ForbiddenReborn.MODID + ":" + model, "inventory"));
    }

    private static void bindItem(Item item, String model) {
        bind(item, 0, model);
    }
}
