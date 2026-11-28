package baubles.api;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

/**
 * Compile-time stub of BaublesEX's IBauble. Never packaged: the real interface
 * comes from the baubles mod at runtime. Every member is a default method there,
 * so overriding the ones we need is signature compatible.
 */
public interface IBauble {

    default BaubleType getBaubleType(ItemStack itemStack) {
        return null;
    }

    default void onWornTick(ItemStack itemstack, EntityLivingBase entity) {
    }

    default void onEquipped(ItemStack itemstack, EntityLivingBase entity) {
    }

    default void onUnequipped(ItemStack itemstack, EntityLivingBase entity) {
    }

    default boolean canEquip(ItemStack itemstack, EntityLivingBase entity) {
        return true;
    }

    default boolean canUnequip(ItemStack itemstack, EntityLivingBase entity) {
        return true;
    }

    default void onBreak(ItemStack itemstack, EntityLivingBase entity) {
    }
}
