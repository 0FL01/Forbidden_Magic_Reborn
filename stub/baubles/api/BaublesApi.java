package baubles.api;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;

/** Compile-time stub of the two accessors this mod uses. */
public final class BaublesApi {

    private BaublesApi() {
    }

    public static IInventory getBaubles(EntityPlayer player) {
        return null;
    }

    public static int isBaubleEquipped(EntityPlayer player, Item bauble) {
        return -1;
    }
}
