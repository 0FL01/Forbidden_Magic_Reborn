package com.reborn.forbidden.registry;

import com.reborn.forbidden.Config;
import com.reborn.forbidden.ForbiddenReborn;
import com.reborn.forbidden.wands.CreativeWandUpdate;
import com.reborn.forbidden.wands.InfernalWandUpdate;
import com.reborn.forbidden.wands.ProfaneWandUpdate;
import com.reborn.forbidden.wands.TaintedWandUpdate;
import com.reborn.forbidden.wands.YandereWandUpdate;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import thaumcraft.api.wands.IWandRodOnUpdate;
import thaumcraft.api.wands.StaffRod;
import thaumcraft.api.wands.WandCap;
import thaumcraft.api.wands.WandRod;

/**
 * Wand rod and cap registration.
 *
 * WandRod/WandCap constructors insert themselves into the static maps, so the
 * guards below keep a reload (dev environment) from replacing existing entries.
 */
public final class ModWands {

    public static WandRod ROD_TAINTED;
    public static WandRod ROD_INFERNAL;
    public static WandRod ROD_PROFANE;
    /** Cosmic neutronium rod: 9001 vis, self-refilling. Original FM, creative-only. */
    public static WandRod ROD_NEUTRONIUM;
    /** Staff variant, capacity 9002 as the original wrote it. */
    public static StaffRod STAFF_ROD_NEUTRONIUM;
    /** Orichalcum cap: zero base cost modifier (effectively a 90% vis discount). */
    public static WandCap CAP_ORICHALCUM;

    /** Botania cross-mod rods/caps; recipes and drain logic are gated on Botania. */
    public static WandRod ROD_LIVINGWOOD;
    public static WandRod ROD_DREAMWOOD;
    public static StaffRod STAFF_ROD_DREAMWOOD;
    public static WandCap CAP_MANASTEEL;
    public static WandCap CAP_ELEMENTIUM;
    public static WandCap CAP_TERRASTEEL;

    private ModWands() {
    }

    public static void init() {
        ROD_TAINTED = rod("tainted", 150, ModItems.CORE_TAINTED, new TaintedWandUpdate());
        ROD_INFERNAL = rod("infernal", 150, ModItems.CORE_INFERNAL, new InfernalWandUpdate());
        ROD_PROFANE = rod("profane", 150, ModItems.CORE_PROFANE, new ProfaneWandUpdate());

        // Neutronium rod / staff rod and orichalcum cap, exactly as the original
        // ForbiddenItems registered them: bedrock/command-block placeholder item,
        // craftCost 1000 (uncraftable), glow enabled, creative-only by design —
        // no recipe is ever added.
        CreativeWandUpdate refill = new CreativeWandUpdate();
        WandRod existing = WandRod.rods.get("neutronium");
        ROD_NEUTRONIUM = existing != null ? existing : new WandRod("neutronium", 9001,
                new ItemStack(Blocks.BEDROCK), 1000, refill,
                new ResourceLocation(ForbiddenReborn.MODID, "textures/models/wand_rod_neutronium.png"));
        ROD_NEUTRONIUM.setGlowing(true);

        StaffRod existingStaff = (StaffRod) WandRod.rods.get("neutronium_staff");
        STAFF_ROD_NEUTRONIUM = existingStaff != null ? existingStaff : new StaffRod("neutronium", 9002,
                new ItemStack(Blocks.BEDROCK), 1000, refill,
                new ResourceLocation(ForbiddenReborn.MODID, "textures/models/wand_rod_neutronium.png"));
        STAFF_ROD_NEUTRONIUM.setGlowing(true);

        WandCap existingCap = WandCap.caps.get("orichalcum");
        CAP_ORICHALCUM = existingCap != null ? existingCap
                : new WandCap("orichalcum", 0.0F, new ItemStack(Blocks.COMMAND_BLOCK), 1000);
        CAP_ORICHALCUM.setTexture(new ResourceLocation(ForbiddenReborn.MODID,
                "textures/models/wand_cap_orichalcum.png"));

        // Botania cross-mod parts, registered exactly as ForbiddenItems did
        // (unconditionally; only the recipes and the drain tick are Botania-
        // gated). Capacities and craft costs copied 1:1.
        YandereWandUpdate manaDrain = new YandereWandUpdate();
        WandRod existingLiving = WandRod.rods.get("livingwood");
        ROD_LIVINGWOOD = existingLiving != null ? existingLiving : new WandRod("livingwood", 100,
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_LIVINGWOOD), 12, manaDrain,
                new ResourceLocation(ForbiddenReborn.MODID, "textures/models/wand_rod_livingwood.png"));
        WandRod existingDream = WandRod.rods.get("dreamwood");
        ROD_DREAMWOOD = existingDream != null ? existingDream : new WandRod("dreamwood", 100,
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_DREAMWOOD), 12, manaDrain,
                new ResourceLocation(ForbiddenReborn.MODID, "textures/models/wand_rod_dreamwood.png"));
        StaffRod existingDreamStaff = (StaffRod) WandRod.rods.get("dreamwood_staff");
        STAFF_ROD_DREAMWOOD = existingDreamStaff != null ? existingDreamStaff : new StaffRod(
                "dreamwood", 250,
                new ItemStack(ModItems.wandCore, 1, ModItems.CORE_DREAMWOOD_STAFF), 25, manaDrain,
                new ResourceLocation(ForbiddenReborn.MODID, "textures/models/wand_rod_dreamwood.png"));
        STAFF_ROD_DREAMWOOD.setRunes(true);

        WandCap existingManaCap = WandCap.caps.get("manasteel");
        CAP_MANASTEEL = existingManaCap != null ? existingManaCap
                : new WandCap("manasteel", 0.9F,
                        new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_MANASTEEL), 6);
        CAP_MANASTEEL.setTexture(new ResourceLocation(ForbiddenReborn.MODID,
                "textures/models/wand_cap_manasteel.png"));
        WandCap existingElementiumCap = WandCap.caps.get("elementium");
        CAP_ELEMENTIUM = existingElementiumCap != null ? existingElementiumCap
                : new WandCap("elementium", 0.8F,
                        new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_ELEMENTIUM), 9);
        CAP_ELEMENTIUM.setTexture(new ResourceLocation(ForbiddenReborn.MODID,
                "textures/models/wand_cap_elementium.png"));
        WandCap existingTerraCap = WandCap.caps.get("terrasteel");
        CAP_TERRASTEEL = existingTerraCap != null ? existingTerraCap
                : new WandCap("terrasteel", 1.8F,
                        new ItemStack(ModItems.wandCap, 1, ModItems.CAP_META_TERRASTEEL), 1);
        CAP_TERRASTEEL.setTexture(new ResourceLocation(ForbiddenReborn.MODID,
                "textures/models/wand_cap_terrasteel.png"));
    }

    private static WandRod rod(String tag, int capacity, int meta, IWandRodOnUpdate update) {
        WandRod existing = WandRod.rods.get(tag);
        if (existing != null) {
            return existing;
        }
        IWandRodOnUpdate effective = update;
        if (tag.equals("infernal") && !Config.infernalRodSelfCharge) {
            effective = null;
        }
        return new WandRod(
                tag,
                capacity,
                new ItemStack(ModItems.wandCore, 1, meta),
                12,
                effective,
                new ResourceLocation(ForbiddenReborn.MODID, "textures/models/wand_rod_" + tag + ".png")
        );
    }
}
