package com.reborn.forbidden.botania;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.common.config.ConfigItems;
import thaumcraft.common.items.ItemWispEssence;
import vazkii.botania.api.subtile.SubTileFunctional;

/**
 * The original SubTileEuclidaisy, 1:1: every 20 seconds, for 9000 mana from
 * the bound pool, it drops one wisp essence carrying 2 aspect points — 40% of
 * the time pure aura, otherwise two points of a random compound aspect
 * (aura-favoured, as the wiki says). Redstone stops it.
 */
public class SubTileEuclidaisy extends SubTileFunctional {

    private static final int COST = 9000;

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (redstoneSignal > 0) {
            return;
        }

        if (mana >= COST && !supertile.getWorld().isRemote && ticksExisted % 400 == 0) {
            AspectList aspects;
            if (supertile.getWorld().rand.nextInt(10) < 4) {
                aspects = new AspectList().add(Aspect.AURA, 2);
            } else {
                Aspect[] compounds = Aspect.getCompoundAspects().toArray(new Aspect[0]);
                aspects = new AspectList().add(compounds[supertile.getWorld().rand.nextInt(compounds.length)], 2);
            }
            ItemStack essence = new ItemStack(ConfigItems.itemWispEssence);
            ((ItemWispEssence) essence.getItem()).setAspects(essence, aspects);
            dropItem(supertile.getWorld(), getPos().getX(), getPos().getY(), getPos().getZ(), essence);
            mana -= COST;
            sync();
        }
    }

    private void dropItem(net.minecraft.world.World world, int x, int y, int z, ItemStack item) {
        float f = 0.7F;
        double d0 = world.rand.nextFloat() * f + (1.0F - f) * 0.5D;
        double d1 = world.rand.nextFloat() * f + (1.0F - f) * 0.5D;
        double d2 = world.rand.nextFloat() * f + (1.0F - f) * 0.5D;
        EntityItem entityitem = new EntityItem(world, x + d0, y + d1, z + d2, item);
        entityitem.setPickupDelay(10);
        world.spawnEntity(entityitem);
    }

    @Override
    public int getMaxMana() {
        return COST;
    }

    @Override
    public boolean acceptsRedstone() {
        return true;
    }

    @Override
    public int getColor() {
        return 0xFF8CFF;
    }
}
