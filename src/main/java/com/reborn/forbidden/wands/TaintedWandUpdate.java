package com.reborn.forbidden.wands;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.wands.IWandRodOnUpdate;
import thaumcraft.common.items.wands.ItemWandCasting;

/**
 * Tainted rod: slowly refills entropy vis while the holder stands in tainted
 * land. Biome identity is checked by registry path instead of a hard reference
 * to Thaumcraft's biome class, so a renamed biome degrades to "no charge"
 * rather than a crash.
 */
public class TaintedWandUpdate implements IWandRodOnUpdate {

    @Override
    public void onUpdate(ItemStack stack, EntityPlayer player) {
        if (player == null || stack.isEmpty()) {
            return;
        }
        if (player.ticksExisted % 100 != 0) {
            return;
        }
        if (!isInTaint(player, player.getPosition())) {
            return;
        }
        int max = ItemWandCasting.getMaxVis(stack);
        int current = ItemWandCasting.getVis(stack, Aspect.ENTROPY);
        int ceiling = max / 8;
        if (current < ceiling) {
            ItemWandCasting.setVis(stack, Aspect.ENTROPY, Math.min(ceiling, current + 100));
        }
    }

    private static boolean isInTaint(EntityPlayer player, BlockPos pos) {
        Biome biome = player.world.getBiome(pos);
        ResourceLocation id = biome.getRegistryName();
        return id != null && id.getPath().toLowerCase().contains("taint");
    }
}
