package com.reborn.forbidden.items;

import com.reborn.forbidden.registry.MobSpecies;
import com.reborn.forbidden.registry.ModItems;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.translation.I18n;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Imprinting crystal. Metadata only distinguishes blank (0) from imprinted (1);
 * the species lives in NBT as a registry id.
 *
 * Follows the original mod: a blank crystal does nothing on right click. It gets
 * imprinted when the player kills a supported mob with the Diabolist Fork while
 * carrying blank crystals - see {@link #imprint}. The wrath cage then reads the
 * NBT back when it spawns, and a filled crystal is placed into the cage by right
 * clicking it (handled by the cage block itself).
 */
public class ItemMobCrystal extends ItemVariants {

    public static final int BLANK = 0;
    public static final int FILLED = 1;

    private static final String TAG_SPECIES = "Species";
    private static final String TAG_DISPLAY = "Display";
    private static final Pattern SPECIES_ID = Pattern.compile("(?:([a-z0-9_.-]+):)?([a-z0-9_./-]+)");

    public ItemMobCrystal() {
        super(2);
    }

    /** Blank crystal, no NBT. */
    public static ItemStack blank() {
        return new ItemStack(ModItems.mobCrystal, 1, BLANK);
    }

    /** Crystal imprinted with the given species. */
    public static ItemStack of(EntityEntry entry) {
        ItemStack stack = new ItemStack(ModItems.mobCrystal, 1, FILLED);
        if (entry == null || entry.getRegistryName() == null) {
            return stack;
        }
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString(TAG_SPECIES, entry.getRegistryName().toString());
        tag.setString(TAG_DISPLAY, MobSpecies.displayName(entry));
        stack.setTagCompound(tag);
        return stack;
    }

    /**
     * Imprints the first blank crystal in the player's inventory (hotbar first,
     * then main inventory - the original's "bottom left to top right" order).
     *
     * @return true when a crystal was consumed and replaced
     */
    public static boolean imprint(EntityPlayer player, EntityLivingBase target) {
        if (player == null || target == null || player.world.isRemote) {
            return false;
        }
        EntityEntry entry = MobSpecies.entryOf(target);
        if (!MobSpecies.accepts(entry, target)) {
            return false;
        }
        NonNullList<ItemStack> inv = player.inventory.mainInventory;
        for (int slot = 0; slot < inv.size(); slot++) {
            ItemStack stack = inv.get(slot);
            if (stack.isEmpty()
                    || stack.getItem() != ModItems.mobCrystal
                    || stack.getMetadata() != BLANK) {
                continue;
            }
            ItemStack filled = of(entry);
            if (stack.getCount() > 1) {
                stack.shrink(1);
                if (!player.inventory.addItemStackToInventory(filled)) {
                    player.dropItem(filled, false);
                }
            } else {
                inv.set(slot, filled);
            }
            return true;
        }
        return false;
    }

    /** Species recorded in the crystal, or null when blank / not supported. */
    public static EntityEntry speciesEntry(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ItemMobCrystal)) {
            return null;
        }
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null || !tag.hasKey(TAG_SPECIES, 8)) {
            return null;
        }
        ResourceLocation id = parseSpeciesId(tag.getString(TAG_SPECIES));
        if (id == null) {
            return null;
        }
        EntityEntry entry = ForgeRegistries.ENTITIES.getValue(id);
        return MobSpecies.isSpawnable(entry) ? entry : null;
    }

    private static ResourceLocation parseSpeciesId(String value) {
        Matcher match = SPECIES_ID.matcher(value.toLowerCase(Locale.ROOT));
        if (!match.matches()) {
            return null;
        }
        return new ResourceLocation(match.group(1) == null ? "minecraft" : match.group(1), match.group(2));
    }

    @SuppressWarnings("unchecked")
    public static Class<? extends EntityLiving> speciesOf(ItemStack stack) {
        EntityEntry entry = speciesEntry(stack);
        if (entry == null) {
            return null;
        }
        Class<?> clazz = entry.getEntityClass();
        if (clazz == null || !EntityLiving.class.isAssignableFrom(clazz)) {
            return null;
        }
        return (Class<? extends EntityLiving>) clazz;
    }

    /** Translation key is fixed; the species name is injected by the display name. */
    @Override
    public String getTranslationKey(ItemStack stack) {
        return this.getTranslationKey();
    }

    @SuppressWarnings("deprecation")
    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        if (stack.getMetadata() == BLANK) {
            return I18n.translateToLocal("item.forbiddenmagicreborn.mob_crystal.blank.name");
        }
        EntityEntry entry = speciesEntry(stack);
        String species = null;
        if (entry != null) {
            // Resolved live so the name follows the client language.
            species = MobSpecies.displayName(entry);
        } else if (stack.hasTagCompound() && stack.getTagCompound().hasKey(TAG_DISPLAY, 8)) {
            species = stack.getTagCompound().getString(TAG_DISPLAY);
        }
        if (species == null || species.isEmpty()) {
            // No species recorded (e.g. the bare stack used as the tab icon):
            // fall back to the plain name, never the "(%s)" template.
            return I18n.translateToLocal("item.forbiddenmagicreborn.mob_crystal.name");
        }
        return I18n.translateToLocalFormatted("item.forbiddenmagicreborn.mob_crystal.filled.name", species);
    }

    /**
     * Blank first, then one entry per supported species. Only this item's own tab
     * lists the full set; the search tab lists the blank crystal once.
     */
    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (!isInCreativeTab(tab)) {
            return;
        }
        items.add(blank());
        if (tab == CreativeTabs.SEARCH) {
            return;
        }
        for (EntityEntry entry : MobSpecies.spawnable()) {
            items.add(of(entry));
        }
    }
}
