package com.reborn.forbidden.handler;

import baubles.api.BaublesApi;
import com.reborn.forbidden.Config;
import com.reborn.forbidden.ForbiddenReborn;
import com.reborn.forbidden.items.tools.ItemRidingCrop;
import com.reborn.forbidden.registry.ModItems;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.items.baubles.ItemAmuletVis;

import java.util.Random;

/**
 * Collar of Pain charging, a 1:1 port of the original FMEventHandler#onFeelPain:
 * every point of damage taken yields 3 charges, each randomly topping one
 * primal aspect by 1 vis; a player-dealt hit adds 3 more charges (6 more with
 * the riding crop) and, in the Nether, rolls a Lust shard drop. Only the
 * amulet slot counts, exactly like the original.
 */
@Mod.EventBusSubscriber(modid = ForbiddenReborn.MODID)
public final class CollarHandler {

    private static final Random RAND = new Random();

    private CollarHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHurt(LivingHurtEvent event) {
        if (!Config.lustAspect) {
            return;
        }
        if (!(event.getEntityLiving() instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) event.getEntityLiving();
        if (player.getEntityWorld().isRemote) {
            return;
        }
        float amount = event.getAmount();
        if (amount <= 0.0F) {
            return;
        }

        int slot = BaublesApi.isBaubleEquipped(player, ModItems.collarPain);
        if (slot < 0) {
            return;
        }
        ItemStack collar = BaublesApi.getBaubles(player).getStackInSlot(slot);
        if (collar.isEmpty()) {
            return;
        }

        // /kill and similar effects hit with Float.MAX_VALUE; casting that to
        // int overflows and the charge loop below would run ~2.1 billion NBT
        // writes, freezing the server until the watchdog kills it. The collar
        // only cares about mortal-scale hits, so clamp the counted damage.
        int doses = 3 * (int) Math.min(amount, 100.0F);
        if (event.getSource().getTrueSource() instanceof EntityPlayer) {
            EntityPlayer dom = (EntityPlayer) event.getSource().getTrueSource();
            int chance = 1;
            if (!dom.getHeldItemMainhand().isEmpty()
                    && dom.getHeldItemMainhand().getItem() instanceof ItemRidingCrop) {
                doses += 3;
                chance += 3;
            }
            if (player.dimension == -1 && RAND.nextInt(30) < chance) {
                EntityItem ent = player.entityDropItem(
                        new ItemStack(ModItems.shard, 1, ModItems.SHARD_LUST), 1.0F);
                ent.motionY += player.getEntityWorld().rand.nextFloat() * 0.05F;
                ent.motionX += (player.getEntityWorld().rand.nextFloat()
                        - player.getEntityWorld().rand.nextFloat()) * 0.1F;
                ent.motionZ += (player.getEntityWorld().rand.nextFloat()
                        - player.getEntityWorld().rand.nextFloat()) * 0.1F;
            }
        }

        Aspect[] primals = Aspect.getPrimalAspects()
                .toArray(new Aspect[0]);
        ItemAmuletVis item = (ItemAmuletVis) collar.getItem();
        for (int x = 0; x < doses; x++) {
            item.addRealVis(collar, primals[RAND.nextInt(primals.length)], 100, true);
        }

        // Push the updated NBT to the client right away: BaublesEX only syncs
        // on GUI open, so mark the slot changed for its per-tick sync and,
        // failing that, poke the container packet pipeline reflectively.
        markSlotChanged(player, slot);
    }

    /**
     * BaublesEX's IBaublesItemHandler#setChanged(int, boolean) is the supported
     * way to force a slot resync; the compile-time stub does not carry the
     * interface, so this resolves it reflectively and degrades silently on
     * baubles implementations that lack it.
     */
    private static void markSlotChanged(EntityPlayer player, int slot) {
        try {
            Object handler = BaublesApi.class
                    .getMethod("getBaublesHandler", net.minecraft.entity.EntityLivingBase.class)
                    .invoke(null, player);
            if (handler != null) {
                handler.getClass()
                        .getMethod("setChanged", int.class, boolean.class)
                        .invoke(handler, slot, true);
            }
        } catch (Throwable ignored) {
            // Older baubles builds resync on their own schedule.
        }
    }
}
