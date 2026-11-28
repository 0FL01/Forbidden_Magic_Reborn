package com.reborn.forbidden.client;

import com.reborn.forbidden.items.ItemMobCrystal;
import com.reborn.forbidden.tiles.TileWrathCage;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Port of the original TileEntityWrathCageRenderer: draws the caged creature
 * spinning inside the cage, exactly like a vanilla mob spawner. The original
 * scaled down oversized mobs (ghast 0.1, slime 0.4, enderman 0.3) and spun
 * the model only while the cage is not redstone-powered; both behaviours are
 * kept, with 1.7.10 entity names mapped to their 1.12.2 registry paths.
 */
@SideOnly(Side.CLIENT)
public class TileWrathCageRenderer extends TileEntitySpecialRenderer<TileWrathCage> {

    @Override
    public void render(TileWrathCage te, double x, double y, double z,
            float partialTicks, int destroyStage, float alpha) {
        ItemStack crystal = te.getCrystal();
        if (crystal.isEmpty()) {
            return;
        }
        net.minecraftforge.fml.common.registry.EntityEntry entry =
                ItemMobCrystal.speciesEntry(crystal);
        if (entry == null) {
            return;
        }
        Entity entity = te.getRenderEntity(entry);
        if (entity == null) {
            return;
        }
        entity.setWorld(te.getWorld());
        BlockPos pos = te.getPos();
        entity.setLocationAndAngles(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);

        float scale = 0.4375F;
        String id = entry.getRegistryName() == null
                ? "" : entry.getRegistryName().getPath();
        if (id.equals("ghast")) {
            scale = 0.1F;
        } else if (id.equals("slime") || id.equals("magma_cube")) {
            scale = 0.4F;
        } else if (id.equals("enderman")) {
            scale = 0.3F;
        }

        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5D, y, z + 0.5D);
        GlStateManager.translate(0.0F, 0.4F, 0.0F);
        // Original: the model spins only while the cage is unpowered.
        if (!te.getWorld().isBlockPowered(pos)) {
            float rotation = ((te.getWorld().getTotalWorldTime() % 60L)
                    + partialTicks) * 6.0F;
            GlStateManager.rotate(rotation, 0.0F, 1.0F, 0.0F);
        }
        GlStateManager.rotate(-30.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.translate(0.0F, -0.4F, 0.0F);
        GlStateManager.scale(scale, scale, scale);
        Minecraft.getMinecraft().getRenderManager()
                .renderEntity(entity, 0.0D, 0.0D, 0.0D, 0.0F, partialTicks, false);
        GlStateManager.popMatrix();
    }
}
