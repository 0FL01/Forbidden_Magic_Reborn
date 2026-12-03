package com.reborn.forbidden.handler;

import com.reborn.forbidden.ForbiddenReborn;
import com.reborn.forbidden.registry.ModItems;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Sixfold Coal: the original rolls {@code 1 + rand(2400)} ticks on every burn.
 * 1.12.2 removed registerFuelHandler, so the value is supplied through the
 * per-lookup fuel event instead.
 */
@Mod.EventBusSubscriber(modid = ForbiddenReborn.MODID)
public final class FuelHandler {

    private FuelHandler() {
    }

    @SubscribeEvent
    public static void onFuelValue(FurnaceFuelBurnTimeEvent event) {
        ItemStack fuel = event.getItemStack();
        if (!fuel.isEmpty() && fuel.getItem() == ModItems.taintCoal) {
            event.setBurnTime(1 + ThreadLocalRandom.current().nextInt(2400));
        }
    }
}
