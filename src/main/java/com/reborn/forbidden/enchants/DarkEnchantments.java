package com.reborn.forbidden.enchants;

import com.reborn.forbidden.DarkAspects;
import com.reborn.forbidden.ForbiddenReborn;
import com.reborn.forbidden.registry.ModItems;
import com.reborn.forbidden.items.tools.ItemMorphAxe;
import com.reborn.forbidden.items.tools.ItemMorphPickaxe;
import com.reborn.forbidden.items.tools.ItemMorphShovel;
import com.reborn.forbidden.items.tools.ItemMorphSword;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;

/**
 * The eight dark enchantments, with the original mod's levels, weights and
 * conflict rules. Exactly like the original: they can never be applied at an
 * enchanting table ({@code canApplyAtEnchantingTable} returns {@code false},
 * which also keeps them off the anvil), and they are only obtainable through
 * the infusion altar ({@link #registerInfusionRecipes()}).
 */
public final class DarkEnchantments {

    public static Enchantment consuming;
    public static Enchantment cluster;
    public static Enchantment educational;
    public static Enchantment corrupting;
    public static Enchantment greedy;
    public static Enchantment voidtouched;
    public static Enchantment impact;
    public static Enchantment wrath;

    private DarkEnchantments() {
    }

    /**
     * Infusion enchantment recipes, called from postInit. Every research
     * key, integer value, aspect cost and component list is copied 1:1 from
     * the original mod's ForbiddenRecipes (which registered these against the
     * base Thaumcraft infusion enchanter, not Thaumic Tinkerer). In FOREVA
     * the int parameter is the instability and the XP is derived from the
     * enchantment itself.
     */
    public static void registerInfusionRecipes() {
        ItemStack dust = new ItemStack(thaumcraft.common.config.ConfigItems.itemResource, 1, 14);
        ItemStack voidIngot = new ItemStack(thaumcraft.common.config.ConfigItems.itemResource, 1, 16);
        ItemStack brain = new ItemStack(thaumcraft.common.config.ConfigItems.itemResource, 1, 5);
        ItemStack greedShard = new ItemStack(ModItems.shard, 1, ModItems.SHARD_GREED);
        ItemStack wrathShard = new ItemStack(ModItems.shard, 1, ModItems.SHARD_WRATH);
        ItemStack envyShard = new ItemStack(ModItems.shard, 1, ModItems.SHARD_ENVY);

        if (com.reborn.forbidden.Config.greedyEnch) {
            ThaumcraftApi.addInfusionEnchantmentRecipe("GREEDY", greedy, 4,
                    new AspectList().add(DarkAspects.NETHER, 16).add(Aspect.WEAPON, 8).add(Aspect.GREED, 16),
                    new ItemStack[]{new ItemStack(Items.GOLDEN_SWORD), new ItemStack(Items.DIAMOND),
                            greedShard.copy(), greedShard.copy(), dust.copy()});
        }
        ThaumcraftApi.addInfusionEnchantmentRecipe("CONSUMING", consuming, 3,
                new AspectList().add(Aspect.VOID, 8).add(Aspect.TOOL, 8).add(Aspect.HUNGER, 8),
                new ItemStack[]{new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.LAVA_BUCKET),
                        dust.copy()});
        ThaumcraftApi.addInfusionEnchantmentRecipe("WRATH", wrath, 8,
                new AspectList().add(DarkAspects.WRATH, 16).add(Aspect.WEAPON, 16).add(DarkAspects.NETHER, 8),
                new ItemStack[]{dust.copy(), new ItemStack(Items.DIAMOND_SWORD),
                        wrathShard.copy(), wrathShard.copy(), wrathShard.copy()});
        ThaumcraftApi.addInfusionEnchantmentRecipe("EDUCATIONAL", educational, 3,
                new AspectList().add(Aspect.MAGIC, 4).add(Aspect.WEAPON, 4).add(Aspect.MIND, 8),
                new ItemStack[]{brain.copy(), new ItemStack(Items.BOOK), dust.copy()});
        ThaumcraftApi.addInfusionEnchantmentRecipe("CORRUPTING", corrupting, 4,
                new AspectList().add(DarkAspects.NETHER, 16).add(Aspect.EXCHANGE, 16).add(Aspect.CRYSTAL, 8),
                new ItemStack[]{new ItemStack(Items.NETHER_WART), new ItemStack(Blocks.SOUL_SAND),
                        dust.copy()});
        ThaumcraftApi.addInfusionEnchantmentRecipe("CLUSTER", cluster, 3,
                new AspectList().add(Aspect.FIRE, 4).add(Aspect.METAL, 4).add(Aspect.GREED, 4),
                new ItemStack[]{new ItemStack(thaumcraft.common.config.ConfigItems.itemPickElemental),
                        dust.copy()});
        ThaumcraftApi.addInfusionEnchantmentRecipe("IMPACT", impact, 4,
                new AspectList().add(Aspect.ENTROPY, 16).add(Aspect.MINE, 16),
                new ItemStack[]{dust.copy(), envyShard.copy(), envyShard.copy(),
                        new ItemStack(thaumcraft.common.config.ConfigItems.itemShovelElemental)});
        ThaumcraftApi.addInfusionEnchantmentRecipe("VOIDTOUCHED", voidtouched, 8,
                new AspectList().add(Aspect.VOID, 16).add(Aspect.DARKNESS, 16)
                        .add(DarkAspects.ENVY, 24).add(Aspect.ELDRITCH, 16),
                new ItemStack[]{dust.copy(), voidIngot.copy(), voidIngot.copy(), voidIngot.copy(),
                        envyShard.copy(), envyShard.copy(), envyShard.copy()});
    }

    @Mod.EventBusSubscriber(modid = ForbiddenReborn.MODID)
    public static class Registration {

        @SubscribeEvent
        public static void onRegister(RegistryEvent.Register<Enchantment> event) {
            consuming = new Consuming();
            cluster = new Cluster();
            educational = new Educational();
            corrupting = new Corrupting();
            greedy = new Greedy();
            voidtouched = new Voidtouched();
            impact = new Impact();
            wrath = new Wrath();
            event.getRegistry().registerAll(consuming, cluster, educational, corrupting,
                    greedy, voidtouched, impact, wrath);
            ForbiddenReborn.LOG.info("[FMR] dark enchantments registered: {}",
                    event.getRegistry().getKeys().stream()
                            .filter(k -> ForbiddenReborn.MODID.equals(k.getNamespace())).count());
        }

        private Registration() {
        }
    }

    /** Appends the flavour line in dark gray, like a handbook quote. */
    private abstract static class DarkEnchant extends Enchantment {

        DarkEnchant(Rarity rarity, net.minecraft.enchantment.EnumEnchantmentType type, String name) {
            super(rarity, type, new EntityEquipmentSlot[]{EntityEquipmentSlot.MAINHAND});
            setName(ForbiddenReborn.MODID + "." + name);
            setRegistryName(ForbiddenReborn.MODID, name);
        }

        protected abstract String shortName();
    }

    /** Devouring: one level, digs pickaxe / shovel tools, eats junk drops. */
    public static class Consuming extends DarkEnchant {

        public Consuming() {
            super(Rarity.VERY_RARE, net.minecraft.enchantment.EnumEnchantmentType.DIGGER, "consuming");
        }

        @Override
        public int getMaxLevel() {
            return 1;
        }

        @Override
        protected boolean canApplyTogether(Enchantment ench) {
            return super.canApplyTogether(ench) && ench != Enchantments.SILK_TOUCH;
        }

        @Override
        public boolean canApply(ItemStack stack) {
            return stack.getItem() instanceof ItemPickaxe || stack.getItem() instanceof ItemSpade;
        }

        @Override
        public boolean canApplyAtEnchantingTable(ItemStack stack) {
            // As the original: never obtainable from an enchanting table.
            return false;
        }

        @Override
        protected String shortName() {
            return "consuming";
        }
    }

    /** Fiery core: four levels, cluster mining on the morph pickaxe, no fortune. */
    public static class Cluster extends DarkEnchant {

        public Cluster() {
            super(Rarity.COMMON, net.minecraft.enchantment.EnumEnchantmentType.DIGGER, "cluster");
        }

        @Override
        public int getMaxLevel() {
            return 4;
        }

        @Override
        protected boolean canApplyTogether(Enchantment ench) {
            return super.canApplyTogether(ench) && ench != Enchantments.FORTUNE;
        }

        @Override
        public boolean canApply(ItemStack stack) {
            return stack.getItem() instanceof ItemMorphPickaxe;
        }

        @Override
        public boolean canApplyAtEnchantingTable(ItemStack stack) {
            // As the original: never obtainable from an enchanting table.
            return false;
        }

        @Override
        protected String shortName() {
            return "cluster";
        }
    }

    /** Educational: five levels, weapon, cannot stack with looting or greed. */
    public static class Educational extends DarkEnchant {

        public Educational() {
            super(Rarity.VERY_RARE, net.minecraft.enchantment.EnumEnchantmentType.WEAPON, "educational");
        }

        @Override
        public int getMaxLevel() {
            return 5;
        }

        @Override
        protected boolean canApplyTogether(Enchantment ench) {
            return super.canApplyTogether(ench) && ench != Enchantments.LOOTING
                    && ench != DarkEnchantments.greedy;
        }

        @Override
        public boolean canApply(ItemStack stack) {
            return type.canEnchantItem(stack.getItem());
        }

        @Override
        public boolean canApplyAtEnchantingTable(ItemStack stack) {
            // As the original: never obtainable from an enchanting table.
            return false;
        }

        @Override
        protected String shortName() {
            return "educational";
        }
    }

    /** Corrupting: one level, pickaxes, feeds on infused stone shards. */
    public static class Corrupting extends DarkEnchant {

        public Corrupting() {
            super(Rarity.COMMON, net.minecraft.enchantment.EnumEnchantmentType.DIGGER, "corrupting");
        }

        @Override
        public int getMaxLevel() {
            return 1;
        }

        @Override
        public int getMinEnchantability(int level) {
            return 20;
        }

        @Override
        public int getMaxEnchantability(int level) {
            return getMinEnchantability(level) + 50;
        }

        @Override
        public boolean canApply(ItemStack stack) {
            return stack.getItem() instanceof ItemPickaxe;
        }

        @Override
        public boolean canApplyAtEnchantingTable(ItemStack stack) {
            // As the original: never obtainable from an enchanting table.
            return false;
        }

        @Override
        protected String shortName() {
            return "corrupting";
        }
    }

    /** Greedy: one level, weapon, cannot stack with looting or education. */
    public static class Greedy extends DarkEnchant {

        public Greedy() {
            super(Rarity.COMMON, net.minecraft.enchantment.EnumEnchantmentType.WEAPON, "greedy");
        }

        @Override
        public int getMaxLevel() {
            return 1;
        }

        @Override
        public int getMinEnchantability(int level) {
            return 20;
        }

        @Override
        public int getMaxEnchantability(int level) {
            return getMinEnchantability(level) + 50;
        }

        @Override
        protected boolean canApplyTogether(Enchantment ench) {
            return super.canApplyTogether(ench) && ench != Enchantments.LOOTING
                    && ench != DarkEnchantments.educational;
        }

        @Override
        public boolean canApply(ItemStack stack) {
            return type.canEnchantItem(stack.getItem());
        }

        @Override
        public boolean canApplyAtEnchantingTable(ItemStack stack) {
            // As the original: never obtainable from an enchanting table.
            return false;
        }

        @Override
        protected String shortName() {
            return "greedy";
        }
    }

    /** Voidtouched: one level, the four morph tools, self repair and a warp. */
    public static class Voidtouched extends DarkEnchant {

        public Voidtouched() {
            super(Rarity.COMMON, net.minecraft.enchantment.EnumEnchantmentType.DIGGER, "voidtouched");
        }

        @Override
        public int getMaxLevel() {
            return 1;
        }

        @Override
        public int getMinEnchantability(int level) {
            return 30;
        }

        @Override
        public int getMaxEnchantability(int level) {
            return getMinEnchantability(level) + 30;
        }

        @Override
        public boolean canApply(ItemStack stack) {
            return stack.getItem() instanceof ItemMorphPickaxe
                    || stack.getItem() instanceof ItemMorphAxe
                    || stack.getItem() instanceof ItemMorphSword
                    || stack.getItem() instanceof ItemMorphShovel;
        }

        @Override
        public boolean canApplyAtEnchantingTable(ItemStack stack) {
            // As the original: never obtainable from an enchanting table.
            return false;
        }

        @Override
        protected String shortName() {
            return "voidtouched";
        }
    }

    /** Impact: one level, morph pickaxe / shovel, mines a 3x3 plate. */
    public static class Impact extends DarkEnchant {

        public Impact() {
            super(Rarity.COMMON, net.minecraft.enchantment.EnumEnchantmentType.DIGGER, "impact");
        }

        @Override
        public int getMaxLevel() {
            return 1;
        }

        @Override
        public int getMinEnchantability(int level) {
            return 30;
        }

        @Override
        public int getMaxEnchantability(int level) {
            return getMinEnchantability(level) + 10;
        }

        @Override
        public boolean canApply(ItemStack stack) {
            return stack.getItem() instanceof ItemMorphPickaxe
                    || stack.getItem() instanceof ItemMorphShovel;
        }

        @Override
        public boolean canApplyAtEnchantingTable(ItemStack stack) {
            // As the original: never obtainable from an enchanting table.
            return false;
        }

        @Override
        protected String shortName() {
            return "impact";
        }
    }

    /**
     * Wrath: five levels, stacks with sharpness / smite / bane of arthropods
     * because the vanilla damage enchants only reject each other.
     */
    public static class Wrath extends DarkEnchant {

        public Wrath() {
            super(Rarity.COMMON, net.minecraft.enchantment.EnumEnchantmentType.WEAPON, "wrath");
        }

        @Override
        public int getMaxLevel() {
            return 5;
        }

        @Override
        public int getMinEnchantability(int level) {
            return 5 + (level - 1) * 11;
        }

        @Override
        public int getMaxEnchantability(int level) {
            return getMinEnchantability(level) + 20;
        }

        /** Exactly the original: +1.25 damage per level. */
        @Override
        public float calcDamageByCreature(int level, EnumCreatureAttribute attribute) {
            return level * 1.25F;
        }

        @Override
        public boolean canApply(ItemStack stack) {
            return stack.getItem() instanceof ItemAxe ? true : type.canEnchantItem(stack.getItem());
        }

        @Override
        public boolean canApplyAtEnchantingTable(ItemStack stack) {
            // As the original: never obtainable from an enchanting table.
            return false;
        }

        @Override
        protected String shortName() {
            return "wrath";
        }
    }
}
