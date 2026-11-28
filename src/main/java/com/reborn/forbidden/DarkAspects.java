package com.reborn.forbidden;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.ThaumcraftApiHelper;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;

/**
 * The seven deadly sins, plus a "nether" aspect.
 *
 * Thaumcraft's Aspect constructor is public and self-registering, so a new aspect
 * only needs a tag, a colour, its two components and an icon. The constructor
 * throws on duplicate tags, hence the guard in {@link #make}.
 */
public final class DarkAspects {

    public static Aspect NETHER;    // infernus - fire + magic
    public static Aspect WRATH;     // ira      - weapon + fire
    public static Aspect ENVY;      // invidia  - senses + hunger
    public static Aspect PRIDE;     // superbia - flight + void
    public static Aspect GLUTTONY;  // gula     - hunger + void
    public static Aspect SLOTH;     // desidia  - trap + soul
    public static Aspect LUST;      // luxuria  - flesh + hunger

    private static boolean aspectsReady;

    private DarkAspects() {
    }

    public static void initAspects() {
        if (aspectsReady) {
            return;
        }
        aspectsReady = true;

        NETHER   = make("infernus", 0xFF0000, new Aspect[]{Aspect.FIRE, Aspect.MAGIC}, 771);
        PRIDE    = make("superbia", 0x9639FF, new Aspect[]{Aspect.FLIGHT, Aspect.VOID}, 1);
        GLUTTONY = make("gula",     0xD59C46, new Aspect[]{Aspect.HUNGER, Aspect.VOID}, 1);
        ENVY     = make("invidia",  0x00BA00, new Aspect[]{Aspect.SENSES, Aspect.HUNGER}, 1);
        SLOTH    = make("desidia",  0x6E6E6E, new Aspect[]{Aspect.TRAP, Aspect.SOUL}, 771);
        WRATH    = make("ira",      0x870404, new Aspect[]{Aspect.WEAPON, Aspect.FIRE}, 771);

        if (Config.lustAspect) {
            LUST = make("luxuria", 0xFFC1CE, new Aspect[]{Aspect.FLESH, Aspect.HUNGER}, 1);
        }
    }

    private static Aspect make(String tag, int color, Aspect[] components, int blend) {
        Aspect existing = Aspect.getAspect(tag);
        if (existing != null) {
            return existing;
        }
        return new Aspect(tag, color, components,
                new ResourceLocation(ForbiddenReborn.MODID, "textures/aspects/" + tag + ".png"), blend);
    }

    /** Attach dark aspects to vanilla objects and to our own items. Safe after init. */
    public static void addAspects() {
        // --- nether blocks and drops -------------------------------------
        merge(new ItemStack(Blocks.NETHERRACK), NETHER, 1);
        merge(new ItemStack(Blocks.PORTAL), NETHER, 4);
        merge(new ItemStack(Blocks.NETHER_BRICK), NETHER, 2);
        merge(new ItemStack(Items.NETHERBRICK), NETHER, 1);
        merge(new ItemStack(Items.NETHER_WART), NETHER, 1);
        merge(new ItemStack(Items.NETHER_STAR), NETHER, 8);
        if (PRIDE != null) {
            merge(new ItemStack(Items.NETHER_STAR), PRIDE, 8);
        }

        // --- wrath ------------------------------------------------------
        merge(new ItemStack(Items.GHAST_TEAR), WRATH, 4);
        merge(new ItemStack(Blocks.TNT), WRATH, 2);
        merge(new ItemStack(Items.FIRE_CHARGE), WRATH, 1);
        merge(new ItemStack(Items.SKULL, 1, 1), NETHER, 4);   // wither skeleton skull
        merge(new ItemStack(Items.SKULL, 1, 4), WRATH, 2);    // creeper skull

        // --- pride ------------------------------------------------------
        merge(new ItemStack(Items.GOLDEN_HELMET), PRIDE, 2);
        merge(new ItemStack(Items.GOLDEN_CHESTPLATE), PRIDE, 1);
        merge(new ItemStack(Items.GOLDEN_LEGGINGS), PRIDE, 1);
        merge(new ItemStack(Items.GOLDEN_BOOTS), PRIDE, 1);
        merge(new ItemStack(Items.GOLDEN_SWORD), PRIDE, 2);

        // --- sloth ------------------------------------------------------
        AspectList bed = new AspectList().add(Aspect.CRAFT, 3).add(Aspect.CLOTH, 6);
        if (SLOTH != null) {
            bed.add(SLOTH, 4);
        }
        ThaumcraftApi.registerObjectTag(new ItemStack(Items.BED), bed);

        // --- envy -------------------------------------------------------
        AspectList eye = new AspectList().add(Aspect.SENSES, 4).add(Aspect.ELDRITCH, 4).add(Aspect.MAGIC, 3);
        if (ENVY != null) {
            eye.add(ENVY, 4);
        }
        ThaumcraftApi.registerObjectTag(new ItemStack(Items.ENDER_EYE), eye);

        // --- gluttony ---------------------------------------------------
        merge(new ItemStack(Items.CAKE), GLUTTONY, 7);
        merge(new ItemStack(Items.COOKIE), GLUTTONY, 1);

        // --- lust -------------------------------------------------------
        if (LUST != null) {
            merge(new ItemStack(Items.SADDLE), LUST, 2);
            AspectList lead = new AspectList().add(Aspect.BEAST, 2).add(Aspect.CLOTH, 2).add(Aspect.SLIME, 1);
            lead.add(LUST, 2);
            ThaumcraftApi.registerObjectTag(new ItemStack(Items.LEAD), lead);
        }

        // --- ore dictionary --------------------------------------------
        ThaumcraftApi.registerObjectTag("oreQuartz",
                new AspectList().add(Aspect.CRYSTAL, 3).add(NETHER, 2));

        // --- our own items ---------------------------------------------
        // Aspect tags copied 1:1 from the original DarkAspects. Items the
        // original never tagged (tools, wand cores, the mob crystal, the wrath
        // cage, ...) stay untagged on purpose: that is how they behaved there.
        registerShard(com.reborn.forbidden.registry.ModItems.SHARD_WRATH, WRATH);
        registerShard(com.reborn.forbidden.registry.ModItems.SHARD_ENVY, ENVY);
        registerShard(com.reborn.forbidden.registry.ModItems.SHARD_TAINT, null);
        registerShard(com.reborn.forbidden.registry.ModItems.SHARD_PRIDE, PRIDE);
        registerShard(com.reborn.forbidden.registry.ModItems.SHARD_LUST, LUST);
        registerShard(com.reborn.forbidden.registry.ModItems.SHARD_SLOTH, SLOTH);
        registerShard(com.reborn.forbidden.registry.ModItems.SHARD_GREED, Aspect.GREED);
        ThaumcraftApi.registerObjectTag(
                com.reborn.forbidden.registry.ModItems.gluttonyShardStack(),
                new AspectList().add(NETHER, 1).add(GLUTTONY, 2).add(Aspect.CRYSTAL, 1));
        // The tainted blood shard was never tagged in the original, so it is not
        // tagged here either.
        ThaumcraftApi.registerObjectTag(
                new ItemStack(com.reborn.forbidden.registry.ModItems.taintFruit),
                new AspectList().add(Aspect.TAINT, 2).add(Aspect.POISON, 1));
        ThaumcraftApi.registerObjectTag(
                new ItemStack(com.reborn.forbidden.registry.ModItems.taintCoal),
                new AspectList().add(Aspect.TAINT, 2).add(Aspect.ENTROPY, 2));

        // Emerald fragment is pure crystal; shadow ink carries Tenebrae instead
        // of the Sensus a vanilla ink sac has (original mod's exact tags).
        ThaumcraftApi.registerObjectTag(
                new ItemStack(com.reborn.forbidden.registry.ModItems.resource, 1,
                        com.reborn.forbidden.registry.ModItems.RES_EMERALD_FRAGMENT),
                new AspectList().add(Aspect.CRYSTAL, 1));
        ThaumcraftApi.registerObjectTag(
                new ItemStack(com.reborn.forbidden.registry.ModItems.resource, 1,
                        com.reborn.forbidden.registry.ModItems.RES_SHADOW_INK),
                new AspectList().add(Aspect.DARKNESS, 1));

        // Riding crop, as the original tags it.
        if (com.reborn.forbidden.registry.ModItems.ridingCrop != null) {
            AspectList crop = new AspectList().add(Aspect.TREE, 2).add(Aspect.CLOTH, 2)
                    .add(Aspect.BEAST, 1).add(Aspect.WEAPON, 1);
            if (LUST != null) {
                crop.add(LUST, 1);
            }
            ThaumcraftApi.registerObjectTag(
                    new ItemStack(com.reborn.forbidden.registry.ModItems.ridingCrop), crop);
        }

        // Tainted timber / leaves keep the tags the original mod gives them.
        if (com.reborn.forbidden.registry.ModBlocks.taintLeaves != null) {
            ThaumcraftApi.registerObjectTag(
                    new ItemStack(com.reborn.forbidden.registry.ModBlocks.taintLeaves),
                    new AspectList().add(Aspect.TAINT, 1).add(Aspect.PLANT, 1));
        }
        if (com.reborn.forbidden.registry.ModBlocks.taintLog != null) {
            ThaumcraftApi.registerObjectTag(
                    new ItemStack(com.reborn.forbidden.registry.ModBlocks.taintLog),
                    new AspectList().add(Aspect.TAINT, 1).add(Aspect.TREE, 3));
        }
        if (com.reborn.forbidden.registry.ModBlocks.taintPlanks != null) {
            ThaumcraftApi.registerObjectTag(
                    new ItemStack(com.reborn.forbidden.registry.ModBlocks.taintPlanks),
                    new AspectList().add(Aspect.TREE, 1));
        }
        // The original's taint stone meta 1 was the brick shape: EARTH 1.
        if (com.reborn.forbidden.registry.ModBlocks.taintBrick != null) {
            ThaumcraftApi.registerObjectTag(
                    new ItemStack(com.reborn.forbidden.registry.ModBlocks.taintBrick),
                    new AspectList().add(Aspect.EARTH, 1));
        }

        // --- our own blocks --------------------------------------------
        // Umbral rose, same tag the original mod gives it.
        if (com.reborn.forbidden.registry.ModBlocks.inkFlower != null) {
            ThaumcraftApi.registerObjectTag(
                    new ItemStack(com.reborn.forbidden.registry.ModBlocks.inkFlower),
                    new AspectList().add(Aspect.PLANT, 1).add(Aspect.LIFE, 1)
                            .add(Aspect.SENSES, 1).add(Aspect.DARKNESS, 1));
        }
    }

    /**
     * Deadly shard tag, exactly as the original wrote it: NETHER + sin + CRYSTAL,
     * TAINT 3 + CRYSTAL for the taint shard, and a lone VOID point when the lust
     * aspect is disabled.
     */
    private static void registerShard(int meta, Aspect sin) {
        AspectList list = new AspectList();
        if (meta == com.reborn.forbidden.registry.ModItems.SHARD_TAINT) {
            list.add(Aspect.TAINT, 3).add(Aspect.CRYSTAL, 1);
        } else if (meta == com.reborn.forbidden.registry.ModItems.SHARD_LUST && sin == null) {
            list.add(Aspect.VOID, 1);
        } else {
            list.add(NETHER, 1).add(sin, 2).add(Aspect.CRYSTAL, 1);
        }
        ThaumcraftApi.registerObjectTag(
                com.reborn.forbidden.registry.ModItems.shardStack(meta), list);
    }

    /** Copy the existing tag, add ours, write it back. Never mutate TC's cached list. */
    private static void merge(ItemStack stack, Aspect aspect, int amount) {
        if (stack.isEmpty() || aspect == null) {
            return;
        }
        AspectList base = ThaumcraftApiHelper.getObjectAspects(stack);
        AspectList list = base != null ? base.copy() : new AspectList();
        list.add(aspect, amount);
        ThaumcraftApi.registerObjectTag(stack, list);
    }

    /** Called from postInit so Thaumcraft has already published its entity tags. */
    public static void addEntityAspects() {
        if (ThaumcraftApi.scanEntities == null) {
            return;
        }
        for (ThaumcraftApi.EntityTags tags : ThaumcraftApi.scanEntities) {
            if (tags == null || tags.entityName == null) {
                continue;
            }
            String n = tags.entityName;
            if (tags.aspects == null) {
                continue;
            }
            if (n.endsWith("PigZombie")) {
                tags.aspects.add(WRATH, 6);
            } else if (n.endsWith("Ghast") && !n.contains("Twilight")) {
                tags.aspects.add(NETHER, 3).add(WRATH, 3);
            } else if (n.endsWith("Blaze")) {
                tags.aspects.add(NETHER, 2).add(WRATH, 2);
            } else if (n.endsWith("WitherBoss")) {
                tags.aspects.add(NETHER, 7).add(WRATH, 7);
            } else if (n.endsWith("Enderman")) {
                tags.aspects.add(PRIDE, 4).add(ENVY, 4);
            } else if (n.endsWith("EnderDragon")) {
                tags.aspects.add(PRIDE, 10);
            } else if (n.endsWith("Pig")) {
                tags.aspects.add(GLUTTONY, 3);
            } else if (n.endsWith("LavaSlime")) {
                tags.aspects.add(NETHER, 1);
            }
        }
    }

}
