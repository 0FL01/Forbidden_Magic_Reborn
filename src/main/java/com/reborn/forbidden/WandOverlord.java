package com.reborn.forbidden;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.wands.IWandTriggerManager;
import thaumcraft.common.items.wands.ItemWandCasting;
import thaumcraft.common.lib.research.ResearchManager;

/**
 * Faithful 1:1 port of the original FM {@code WandOverlord}: the Lord of
 * Hellfire skill. Registered against obsidian and netherrack via
 * {@code WandTriggerRegistry}; no sneaking required, but the wand must have
 * no focus core installed and the player must have unlocked the HELLFIRE
 * research.
 *
 * Crash fix (the original 0.5.1 bug): the trigger now runs strictly
 * server-side, and the sound uses the server-side playSound overload that
 * broadcasts to nearby players (the removed 1.7.10 playSoundEffect variant
 * is what crashed old versions when invoked off the server thread).
 *
 * Vis cost: 2 centivis of Ignis per ignition through consumeVis, which
 * already applies the wand's vis discount (0.02 vis at 100% cost).
 */
public class WandOverlord implements IWandTriggerManager {

    @Override
    public boolean performTrigger(World world, ItemStack wand, EntityPlayer player,
            int x, int y, int z, int side, int event) {
        if (event == 1 && side == 1) {
            return hellfire(world, wand, player, x, y, z, side);
        }
        return false;
    }

    public boolean hellfire(World world, ItemStack wand, EntityPlayer player,
            int x, int y, int z, int side) {
        if (world.isRemote || wand == null || wand.isEmpty()
                || !(wand.getItem() instanceof ItemWandCasting)
                || !((ItemWandCasting) wand.getItem()).getFocusItem(wand).isEmpty()
                || !ResearchManager.isResearchComplete(player, "HELLFIRE")
                || !player.canPlayerEdit(new BlockPos(x, y, z),
                        net.minecraft.util.EnumFacing.UP,
                        new ItemStack(Items.FIRE_CHARGE))) {
            return false;
        }
        BlockPos above = new BlockPos(x, y + 1, z);
        if (world.isAirBlock(above)
                && ((ItemWandCasting) wand.getItem()).consumeVis(wand, player, Aspect.FIRE, 2, false)) {
            world.playSound(null, x + 0.5D, y + 1.5D, z + 0.5D,
                    SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.PLAYERS,
                    1.0F, world.rand.nextFloat() * 0.4F + 0.8F);
            world.setBlockState(above, Blocks.FIRE.getDefaultState());
            player.swingArm(EnumHand.MAIN_HAND);
            return true;
        }
        return false;
    }
}
