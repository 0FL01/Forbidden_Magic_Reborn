package com.reborn.forbidden.botania;

import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumParticleTypes;
import thaumcraft.common.config.ConfigBlocks;
import vazkii.botania.api.subtile.SubTileGenerating;

/**
 * The original SubTileTainthistle, 1:1: every 4 seconds (80 ticks) it clears
 * all flux gas / flux goo in a 9x9x9 cuboid around itself (range 4) and bank
 * 20 per goo block times that block's depth, capped at 4000. While the burn
 * bank holds, it generates 3 mana every 2 ticks into the bound pool; the
 * flower itself stores at most 150. Pure generating flower, as the author
 * designed it.
 */
public class SubTileTainthistle extends SubTileGenerating {

    private static final String TAG_BURN_TIME = "burnTime";
    private static final int RANGE = 4;
    private static final int MAX_BURN_TIME = 4000;

    int burnTime = 0;

    @Override
    public void onUpdate() {
        super.onUpdate();
        boolean didSomething = false;
        if (ticksExisted % 80 == 0) {
            if (!supertile.getWorld().isRemote) {
                for (int ex = getPos().getX() - RANGE; ex <= getPos().getX() + RANGE; ex++) {
                    for (int wy = getPos().getY() - RANGE; wy <= getPos().getY() + RANGE; wy++) {
                        for (int zee = getPos().getZ() - RANGE; zee <= getPos().getZ() + RANGE; zee++) {
                            net.minecraft.util.math.BlockPos p = new net.minecraft.util.math.BlockPos(ex, wy, zee);
                            if (isFlux(p)) {
                                int depth = supertile.getWorld().getBlockState(p)
                                        .getBlock().getMetaFromState(supertile.getWorld().getBlockState(p));
                                supertile.getWorld().setBlockToAir(p);
                                didSomething = true;
                                burnTime = Math.min(burnTime + depth * 20, MAX_BURN_TIME);
                            }
                        }
                    }
                }

                if (didSomething) {
                    playSound();
                    sync();
                }
            }
        }
        if (burnTime > 0) {
            if (supertile.getWorld().isRemote && supertile.getWorld().rand.nextInt(8) == 0) {
                doBurnParticles();
            }
            burnTime--;
        }
    }

    @Override
    public boolean isPassiveFlower() {
        return false;
    }

    private void doBurnParticles() {
        supertile.getWorld().spawnParticle(EnumParticleTypes.SMOKE_NORMAL,
                getPos().getX() + 0.2D + supertile.getWorld().rand.nextDouble() * 0.6D,
                getPos().getY() + 0.2D,
                getPos().getZ() + 0.2D + supertile.getWorld().rand.nextDouble() * 0.6D,
                0.0D, 0.01D, 0.0D);
    }

    private boolean isFlux(net.minecraft.util.math.BlockPos pos) {
        net.minecraft.block.Block target = supertile.getWorld().getBlockState(pos).getBlock();
        return target == ConfigBlocks.blockFluxGas || target == ConfigBlocks.blockFluxGoo;
    }

    private void playSound() {
        supertile.getWorld().playSound(null, getPos(), SoundEvents.ENTITY_GENERIC_DRINK,
                net.minecraft.util.SoundCategory.BLOCKS, 0.05F,
                0.5F + (float) Math.random() * 0.5F);
    }

    @Override
    public int getMaxMana() {
        return 150;
    }

    @Override
    public int getColor() {
        return 0x4D00FF;
    }

    @Override
    public void writeToPacketNBT(NBTTagCompound cmp) {
        super.writeToPacketNBT(cmp);
        cmp.setInteger(TAG_BURN_TIME, burnTime);
    }

    @Override
    public void readFromPacketNBT(NBTTagCompound cmp) {
        super.readFromPacketNBT(cmp);
        burnTime = cmp.getInteger(TAG_BURN_TIME);
    }

    @Override
    public boolean canGeneratePassively() {
        return burnTime > 0;
    }

    @Override
    public int getDelayBetweenPassiveGeneration() {
        return 2;
    }

    @Override
    public int getValueForPassiveGeneration() {
        return 3;
    }
}
