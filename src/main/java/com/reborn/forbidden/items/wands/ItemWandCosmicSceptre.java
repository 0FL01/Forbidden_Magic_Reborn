package com.reborn.forbidden.items.wands;

import com.reborn.forbidden.ForbiddenReborn;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.wands.WandCap;
import thaumcraft.api.wands.WandRod;
import thaumcraft.common.items.wands.ItemWandCasting;

/**
 * Second wand item that exists purely to expose the sceptre form of the
 * cosmic neutronium wand in the creative menu. FOREVA's own ItemWandCasting
 * enumerates every rod x cap combination as plain wands, and its staff rods
 * as staffs, but a sceptre is a stack-level NBT flag ("sceptre" = 1) that no
 * rod registration can produce, so it needs a dedicated item.
 *
 * User decision: the three forms are kept distinct and each follows its own
 * form mechanics (this intentionally deviates from the original FM, which
 * only ever produced the staff form).
 *
 * Sceptre mechanics (FOREVA, same as vanilla TC4): capacity = rod capacity
 * x 150 (vs x100) and a built-in -10% vis discount. The neutronium rod's
 * CreativeWandUpdate still refills it every tick, so the sceptre holds
 * 9001 x 150 centivis = ~13501 vis and never runs dry.
 */
public class ItemWandCosmicSceptre extends ItemWandCasting {

    public ItemWandCosmicSceptre() {
        super();
        setTranslationKey(ForbiddenReborn.MODID + ".wand_cosmic_sceptre");
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (!isInCreativeTab(tab)) {
            return;
        }
        WandRod rod = WandRod.rods.get("neutronium");
        WandCap cap = WandCap.caps.get("orichalcum");
        if (rod == null || cap == null) {
            return;
        }
        ItemStack stack = new ItemStack(this);
        setRod(stack, rod);
        setCap(stack, cap);
        ensureTag(stack).setByte("sceptre", (byte) 1);
        for (Aspect aspect : Aspect.getPrimalAspects()) {
            setVis(stack, aspect, getMaxVis(stack));
        }
        items.add(stack);
    }
}
