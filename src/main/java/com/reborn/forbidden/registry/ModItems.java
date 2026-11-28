package com.reborn.forbidden.registry;

import com.reborn.forbidden.ForbiddenReborn;
import com.reborn.forbidden.items.ItemGluttonyShard;
import com.reborn.forbidden.items.ItemMobCrystal;
import com.reborn.forbidden.items.ItemShard;
import com.reborn.forbidden.items.ItemTaintCoal;
import com.reborn.forbidden.items.ItemTaintFruit;
import com.reborn.forbidden.items.ItemVariants;
import com.reborn.forbidden.items.baubles.ItemCollarPain;
import com.reborn.forbidden.items.baubles.ItemRingNutrition;
import com.reborn.forbidden.items.scribes.ItemCrystalwell;
import com.reborn.forbidden.items.scribes.ItemPrimewell;
import com.reborn.forbidden.wands.ItemBlinkFocus;
import com.reborn.forbidden.items.tools.ItemDiabolistFork;
import com.reborn.forbidden.items.tools.ItemMorphAxe;
import com.reborn.forbidden.items.tools.ItemMorphPickaxe;
import com.reborn.forbidden.items.tools.ItemMorphShovel;
import com.reborn.forbidden.items.tools.ItemMorphSword;
import com.reborn.forbidden.items.tools.ItemRidingCrop;
import com.reborn.forbidden.items.tools.ItemSkullAxe;
import com.reborn.forbidden.items.tools.ItemTaintPickaxe;
import com.reborn.forbidden.items.tools.ItemTaintShovel;
import com.reborn.forbidden.items.wands.ItemWandCosmicSceptre;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.registries.IForgeRegistry;

/**
 * Item registry. FML fires Register&lt;Item&gt; between preInit and init, so the
 * static fields below are guaranteed non-null by the time init() runs.
 */
@Mod.EventBusSubscriber(modid = ForbiddenReborn.MODID)
public final class ModItems {

    /** Dedicated creative tab; icon is the wrath cage, per request. */
    public static final CreativeTabs TAB = new ModCreativeTab(ForbiddenReborn.MODID,
            () -> ModBlocks.wrathCage == null ? ItemStack.EMPTY : new ItemStack(ModBlocks.wrathCage));

    /**
     * Separate tab that only holds imprinting crystals: the blank one first, then
     * one entry per mob in the pack (bosses excluded).
     */
    public static final CreativeTabs MOB_CRYSTAL_TAB = new ModCreativeTab(
            ForbiddenReborn.MODID + ".mob_crystal",
            // Qualified on purpose: a bare reference would be an illegal forward
            // reference because the field is declared further down.
            () -> ModItems.mobCrystal == null ? ItemStack.EMPTY
                    : new ItemStack(ModItems.mobCrystal, 1, ItemMobCrystal.FILLED));

    // shard metadata
    public static final int SHARD_WRATH = 0;
    public static final int SHARD_ENVY = 1;
    public static final int SHARD_TAINT = 2;
    public static final int SHARD_PRIDE = 3;
    public static final int SHARD_LUST = 4;
    public static final int SHARD_SLOTH = 5;
    public static final int SHARD_GREED = 6;

    // resource metadata
    // Names follow the original mod's item.FMResource metas, renumbered to fit
    // the metas this port already shipped (0/1/2): the manasteel and elementium
    // nuggets sit on 3/4 instead of the original 2/4.
    public static final int RES_EMERALD_FRAGMENT = 0;
    public static final int RES_SHADOW_INK = 1;
    public static final int RES_TAINTED_BLOOD = 2;
    public static final int RES_MANA_NUGGET = 3;
    public static final int RES_ELEMENTIUM_NUGGET = 4;

    // wand core metadata (sequential; the original used its own 14-slot layout)
    public static final int CORE_TAINTED = 0;
    public static final int CORE_INFERNAL = 1;
    public static final int CORE_PROFANE = 2;
    public static final int CORE_LIVINGWOOD = 3;
    public static final int CORE_LIVINGWOOD_INERT = 4;
    public static final int CORE_DREAMWOOD = 5;
    public static final int CORE_DREAMWOOD_INERT = 6;
    public static final int CORE_DREAMWOOD_STAFF = 7;

    // wand cap metadata (Botania caps; original ItemWandCaps skipped BM/AM2 types)
    public static final int CAP_META_TERRASTEEL = 0;
    public static final int CAP_META_MANASTEEL = 1;
    public static final int CAP_META_MANASTEEL_INERT = 2;
    public static final int CAP_META_ELEMENTIUM = 3;
    public static final int CAP_META_ELEMENTIUM_INERT = 4;

    public static Item shard;
    public static Item gluttonyShard;
    public static Item resource;
    public static Item wandCore;
    public static Item wandCap;
    /** Dedicated wand item exposing the cosmic neutronium sceptre form. */
    public static Item wandCosmicSceptre;
    public static Item mobCrystal;
    public static Item taintFruit;
    public static Item taintCoal;
    public static Item taintShovel;
    public static Item taintPickaxe;
    public static Item morphPickaxe;
    public static Item morphShovel;
    public static Item morphAxe;
    public static Item morphSword;
    public static Item skullAxe;
    public static Item diabolistFork;
    public static Item ridingCrop;
    public static Item crystalwell;
    public static Item primewell;
    public static Item blinkFocus;
    public static Item ringNutrition;
    public static Item collarPain;

    private ModItems() {
    }

    @SubscribeEvent
    public static void onRegisterItems(RegistryEvent.Register<Item> event) {
        IForgeRegistry<Item> reg = event.getRegistry();

        shard = add(reg, new ItemShard(), "deadly_shard");
        gluttonyShard = add(reg, new ItemGluttonyShard(), "gluttony_shard");
        resource = add(reg, new ItemVariants(5), "resource");
        wandCore = add(reg, new ItemVariants(8), "wand_core");
        wandCap = add(reg, new ItemVariants(5), "wand_cap");
        mobCrystal = add(reg, new ItemMobCrystal(), "mob_crystal");
        // Imprinting crystals live in their own tab, never in the main one.
        mobCrystal.setCreativeTab(MOB_CRYSTAL_TAB);
        taintFruit = add(reg, new ItemTaintFruit(), "taint_fruit");
        taintCoal = add(reg, new ItemTaintCoal(), "taint_coal");

        taintShovel = add(reg, new ItemTaintShovel(), "taint_shovel");
        taintPickaxe = add(reg, new ItemTaintPickaxe(), "taint_pickaxe");
        morphPickaxe = add(reg, new ItemMorphPickaxe(), "morph_pickaxe");
        morphShovel = add(reg, new ItemMorphShovel(), "morph_shovel");
        morphAxe = add(reg, new ItemMorphAxe(), "morph_axe");
        morphSword = add(reg, new ItemMorphSword(), "morph_sword");
        skullAxe = add(reg, new ItemSkullAxe(), "skull_axe");
        diabolistFork = add(reg, new ItemDiabolistFork(), "diabolist_fork");
        ridingCrop = add(reg, new ItemRidingCrop(), "riding_crop");
        crystalwell = add(reg, new ItemCrystalwell(), "crystalwell");
        primewell = add(reg, new ItemPrimewell(), "primewell");
        blinkFocus = add(reg, new ItemBlinkFocus(), "blink_focus");
        wandCosmicSceptre = add(reg, new ItemWandCosmicSceptre(), "wand_cosmic_sceptre");
        // Sit next to FOREVA's own wands in the thaumcraft creative tab.
        wandCosmicSceptre.setCreativeTab(thaumcraft.common.lib.CreativeTabThaumcraft.tabThaumcraft);
        ringNutrition = add(reg, new ItemRingNutrition(), "ring_nutrition");
        collarPain = add(reg, new ItemCollarPain(), "collar_pain");
    }

    private static Item add(IForgeRegistry<Item> reg, Item item, String name) {
        item.setRegistryName(ForbiddenReborn.MODID, name);
        item.setTranslationKey(ForbiddenReborn.MODID + "." + name);
        item.setCreativeTab(TAB);
        reg.register(item);
        return item;
    }

    public static ItemStack shardStack(int meta) {
        return new ItemStack(shard, 1, meta);
    }

    public static ItemStack gluttonyShardStack() {
        return new ItemStack(gluttonyShard, 1, 0);
    }

    public static ItemStack taintedBloodStack() {
        return new ItemStack(resource, 1, RES_TAINTED_BLOOD);
    }
}
