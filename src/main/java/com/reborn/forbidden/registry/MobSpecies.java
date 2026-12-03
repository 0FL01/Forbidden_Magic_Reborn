package com.reborn.forbidden.registry;

import com.reborn.forbidden.Config;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import thaumcraft.api.aspects.Aspect;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Species an imprinting crystal can record, mirroring the original Forbidden
 * Magic rules rather than "everything in the pack":
 *
 * <ul>
 *   <li>a fixed list of 42 mobs - 24 vanilla plus 18 Thaumcraft;</li>
 *   <li>bosses are never accepted (wither, ender dragon, the giant taintacle and
 *       Thaumcraft's EntityThaumcraftBoss subclasses);</li>
 *   <li>the Pech is only accepted in its bandit (stalker) profession - the mage
 *       and archer variants are excluded, as in the original;</li>
 *   <li>other mods' mobs are rejected unless {@link Config#allowAllMobs} is on,
 *       which is the original mod's warning-laden config switch.</li>
 * </ul>
 *
 * FOREVA registers Thaumcraft entities with CamelCase ids
 * ({@code thaumcraft:BrainyZombie}) while lang keys are lowercase, so every
 * comparison here is lowercased first.
 */
public final class MobSpecies {

    /** 24 vanilla mobs, in the order the original list uses. */
    private static final String[] VANILLA = {
            "minecraft:creeper", "minecraft:silverfish", "minecraft:horse", "minecraft:squid",
            "minecraft:villager", "minecraft:skeleton", "minecraft:wolf", "minecraft:witch",
            "minecraft:mooshroom", "minecraft:ocelot", "minecraft:magma_cube", "minecraft:zombie",
            "minecraft:cow", "minecraft:slime", "minecraft:pig", "minecraft:bat",
            "minecraft:enderman", "minecraft:cave_spider", "minecraft:blaze", "minecraft:zombie_pigman",
            "minecraft:spider", "minecraft:ghast", "minecraft:sheep", "minecraft:chicken"
    };

    /** 18 Thaumcraft mobs. Ids are CamelCase because that is how FOREVA registers them. */
    private static final String[] THAUMCRAFT = {
            "thaumcraft:BrainyZombie", "thaumcraft:GiantBrainyZombie", "thaumcraft:CultistKnight",
            "thaumcraft:TaintedPig", "thaumcraft:TaintedVillager", "thaumcraft:EldritchCrab",
            "thaumcraft:InhabitedZombie", "thaumcraft:Wisp", "thaumcraft:TaintedChicken",
            "thaumcraft:TaintedCow", "thaumcraft:CultistCleric", "thaumcraft:EldritchWarden",
            "thaumcraft:Firebat", "thaumcraft:ThaumSlime", "thaumcraft:Pech",
            "thaumcraft:TaintSpider", "thaumcraft:TaintSpore", "thaumcraft:TaintedSheep"
    };

    /** Declaration order is also the creative tab order. */
    private static final List<String> ORDER = new ArrayList<>();

    private static final Set<String> WHITELIST = new HashSet<>();

    /** Bosses that neither extend EntityThaumcraftBoss nor expose a boss bar. */
    private static final Set<String> BOSS_BLACKLIST = new HashSet<>(Arrays.asList(
            "minecraft:wither",
            "minecraft:ender_dragon",
            "thaumcraft:taintaclegiant",
            "botania:doppleganger"
    ));

    static {
        for (String id : VANILLA) {
            ORDER.add(id.toLowerCase(Locale.ROOT));
        }
        for (String id : THAUMCRAFT) {
            ORDER.add(id.toLowerCase(Locale.ROOT));
        }
        WHITELIST.addAll(ORDER);
    }

    private static List<EntityEntry> cache;
    private static Set<ResourceLocation> cacheIds;

    /**
     * Essentia each species burns in the wrath cage, keyed by lowercased registry
     * id and stored as aspect tags so nothing is resolved during class init
     * (DarkAspects registers its tags later than this class may load).
     *
     * Most species have exactly one primary aspect; the sheep has two (Pannus and
     * Bestia), so the value is a list and the fork cycles through all of
     * primary aspects followed by Ira and Desidia.
     */
    private static final java.util.Map<String, java.util.List<String>> PRIMARY_TAGS = new java.util.HashMap<>();

    static {
        // Pannus (cloth)
        tag("pannus", "minecraft:spider", "minecraft:sheep");
        // Infernus (nether) - DarkAspects tag
        tag("infernus", "minecraft:ghast");
        // Lucrum (greed)
        tag("lucrum", "minecraft:villager", "minecraft:zombie_pigman",
                "thaumcraft:pech", "minecraft:silverfish");
        // Vitium (taint)
        tag("vitium", "thaumcraft:TaintedVillager", "thaumcraft:TaintedChicken",
                "thaumcraft:TaintedPig", "thaumcraft:TaintedSheep", "thaumcraft:TaintedCow",
                "thaumcraft:TaintSpider", "thaumcraft:TaintSpore", "thaumcraft:ThaumSlime");
        // Ignis (fire)
        tag("ignis", "minecraft:blaze", "minecraft:creeper",
                "minecraft:magma_cube", "thaumcraft:Firebat");
        // Volatus (flight)
        tag("volatus", "minecraft:bat", "minecraft:chicken");
        // Alienis (eldritch)
        tag("alienis", "minecraft:enderman", "thaumcraft:EldritchWarden",
                "thaumcraft:EldritchCrab", "thaumcraft:CultistCleric",
                "thaumcraft:CultistKnight", "thaumcraft:InhabitedZombie");
        // Bestia (beast). The sheep is listed here too, so it ends up with two
        // primary aspects; rabbits are deliberately not part of this mod.
        tag("bestia", "minecraft:pig", "minecraft:cow", "minecraft:horse",
                "minecraft:ocelot", "minecraft:wolf", "minecraft:sheep");
        tag("limus", "minecraft:slime");
        tag("praecantatio", "minecraft:witch");
        tag("mortuus", "minecraft:skeleton");
        tag("sensus", "minecraft:squid");
        tag("venenum", "minecraft:cave_spider");
        tag("herba", "minecraft:mooshroom");
        tag("auram", "thaumcraft:Wisp");
        tag("corpus", "minecraft:zombie");
        tag("cognitio", "thaumcraft:BrainyZombie", "thaumcraft:GiantBrainyZombie");
    }

    private static void tag(String aspectTag, String... ids) {
        for (String id : ids) {
            java.util.List<String> list = PRIMARY_TAGS.get(id.toLowerCase(Locale.ROOT));
            if (list == null) {
                list = new java.util.ArrayList<>();
                PRIMARY_TAGS.put(id.toLowerCase(Locale.ROOT), list);
            }
            if (!list.contains(aspectTag)) {
                list.add(aspectTag);
            }
        }
    }

    private MobSpecies() {
    }

    /** Drops the cache; called from postInit once the entity registry is final. */
    public static void invalidate() {
        cache = null;
        cacheIds = null;
    }

    public static List<EntityEntry> spawnable() {
        ensure();
        return cache == null ? Collections.emptyList() : cache;
    }

    public static boolean isSpawnable(EntityEntry entry) {
        ensure();
        return entry != null
                && entry.getRegistryName() != null
                && cacheIds != null && cacheIds.contains(entry.getRegistryName());
    }

    /**
     * Full check used when imprinting: the registry entry must be on the list and
     * the concrete entity must pass the per-profession rules (Pech).
     */
    public static boolean accepts(EntityEntry entry, Entity entity) {
        if (entry == null || entry.getRegistryName() == null) {
            return false;
        }
        String id = entry.getRegistryName().toString().toLowerCase(Locale.ROOT);
        if (BOSS_BLACKLIST.contains(id) || isBoss(entry.getEntityClass())) {
            return false;
        }
        if (!Config.allowAllMobs && !isDefaultSpecies(entry)) {
            return false;
        }
        if (!isRespawnable(entry.getEntityClass())) {
            return false;
        }
        if ("thaumcraft:pech".equals(id) && !isPechBandit(entity)) {
            return false;
        }
        return true;
    }

    public static boolean isDefaultSpecies(EntityEntry entry) {
        return WHITELIST.contains(entry.getRegistryName().toString().toLowerCase(Locale.ROOT));
    }

    /**
     * Essentia choices for this species: every primary aspect it accepts, then
     * Ira and Desidia. The Diabolist Fork cycles through all of them. Most species
     * return 3 entries; the sheep returns 4 (Pannus, Bestia, Ira, Desidia).
     */
    public static Aspect[] aspectsFor(EntityEntry entry) {
        java.util.List<Aspect> out = new java.util.ArrayList<>(3);
        if (entry != null && entry.getRegistryName() != null) {
            java.util.List<String> tags = PRIMARY_TAGS.get(
                    entry.getRegistryName().toString().toLowerCase(Locale.ROOT));
            if (tags != null) {
                for (String tag : tags) {
                    Aspect aspect = Aspect.getAspect(tag);
                    if (aspect != null && !out.contains(aspect)) {
                        out.add(aspect);
                    }
                }
            }
        }
        if (out.isEmpty()) {
            out.add(Aspect.MAGIC);
        }
        Aspect ira = com.reborn.forbidden.DarkAspects.WRATH;
        Aspect desidia = com.reborn.forbidden.DarkAspects.SLOTH;
        out.add(ira != null ? ira : Aspect.MAGIC);
        out.add(desidia != null ? desidia : Aspect.MAGIC);
        return out.toArray(new Aspect[0]);
    }

    public static EntityEntry entryOf(Entity entity) {
        if (entity == null) {
            return null;
        }
        ResourceLocation key = EntityList.getKey(entity);
        return key == null ? null : ForgeRegistries.ENTITIES.getValue(key);
    }

    private static void ensure() {
        if (cache != null) {
            return;
        }
        if (ForgeRegistries.ENTITIES.getValuesCollection().isEmpty()) {
            // Registries are not populated yet - do not freeze an empty result.
            return;
        }
        List<EntityEntry> list = new ArrayList<>();
        Set<ResourceLocation> ids = new HashSet<>();
        if (Config.allowAllMobs) {
            for (EntityEntry entry : ForgeRegistries.ENTITIES) {
                if (accepts(entry, null)) {
                    list.add(entry);
                    ids.add(entry.getRegistryName());
                }
            }
            list.sort((a, b) -> a.getRegistryName().toString()
                    .compareToIgnoreCase(b.getRegistryName().toString()));
        } else {
            for (String id : ORDER) {
                EntityEntry entry = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(id));
                if (entry != null && accepts(entry, null)) {
                    list.add(entry);
                    ids.add(entry.getRegistryName());
                }
            }
        }
        cache = Collections.unmodifiableList(list);
        cacheIds = Collections.unmodifiableSet(ids);
    }

    /** The wrath cage respawns by reflection, so a (World) constructor is required. */
    private static boolean isRespawnable(Class<?> clazz) {
        if (clazz == null || !EntityLiving.class.isAssignableFrom(clazz)) {
            return false;
        }
        if (Modifier.isAbstract(clazz.getModifiers())) {
            return false;
        }
        try {
            Constructor<?> ctor = clazz.getConstructor(World.class);
            return Modifier.isPublic(ctor.getModifiers());
        } catch (NoSuchMethodException | SecurityException e) {
            return false;
        }
    }

    /** Pech career 0 is the bandit/stalker; mage and archer are excluded. */
    private static boolean isPechBandit(Entity entity) {
        if (entity == null) {
            // No instance available (creative tab listing): accept the entry.
            return true;
        }
        try {
            Method m = entity.getClass().getMethod("getPechType");
            Object value = m.invoke(entity);
            return !(value instanceof Integer) || (Integer) value == 0;
        } catch (ReflectiveOperationException | SecurityException e) {
            return true;
        }
    }

    /**
     * Bosses are detected without a compile-time dependency: a boss-bar interface
     * matched by simple name, or Thaumcraft's EntityThaumcraftBoss base class
     * (eldritch golem, cultist leader, eldritch warden), plus the explicit
     * blacklist for bosses that only fake a health bar.
     */
    public static boolean isBoss(Class<?> clazz) {
        if (clazz == null) {
            return false;
        }
        for (Class<?> c = clazz; c != null && c != Object.class; c = c.getSuperclass()) {
            if ("ThaumcraftBoss".equals(c.getSimpleName())) {
                return true;
            }
            for (Class<?> itf : c.getInterfaces()) {
                if (isBossInterface(itf)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isBossInterface(Class<?> itf) {
        if ("IBossDisplayData".equals(itf.getSimpleName())) {
            return true;
        }
        for (Class<?> parent : itf.getInterfaces()) {
            if (isBossInterface(parent)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Best-effort localized name. 1.12.2 uses {@code entity.<namespace>.<path>.name}
     * for modded mobs and {@code entity.<ClassNameWithoutEntity>.name} for vanilla
     * ones; both spellings plus a lowercase variant are tried before falling back
     * to the registry path.
     */
    @SuppressWarnings("deprecation")
    public static String displayName(EntityEntry entry) {
        ResourceLocation id = entry.getRegistryName();
        if (id == null) {
            return "?";
        }
        String byRegistry = "entity." + id.getNamespace() + "." + id.getPath() + ".name";
        if (I18n.canTranslate(byRegistry)) {
            return I18n.translateToLocal(byRegistry);
        }
        // FOREVA uses CamelCase registry ids but lowercase lang keys.
        String lowered = "entity." + id.getNamespace().toLowerCase(Locale.ROOT)
                + "." + id.getPath().toLowerCase(Locale.ROOT) + ".name";
        if (!lowered.equals(byRegistry) && I18n.canTranslate(lowered)) {
            return I18n.translateToLocal(lowered);
        }
        // Vanilla keeps a handful of names that differ from the class name:
        // EntityMooshroom -> "MushroomCow", EntityMagmaCube -> "LavaSlime",
        // EntitySnowman -> "SnowMan". EntityEntry still carries the original key.
        String entryName = entry.getName();
        if (entryName != null && !entryName.isEmpty()) {
            String byEntryName = "entity." + entryName + ".name";
            if (I18n.canTranslate(byEntryName)) {
                return I18n.translateToLocal(byEntryName);
            }
        }
        Class<?> clazz = entry.getEntityClass();
        if (clazz != null) {
            String simple = clazz.getSimpleName();
            if (simple.startsWith("Entity")) {
                simple = simple.substring("Entity".length());
            }
            String byClass = "entity." + simple + ".name";
            if (I18n.canTranslate(byClass)) {
                return I18n.translateToLocal(byClass);
            }
        }
        return id.getPath();
    }
}
