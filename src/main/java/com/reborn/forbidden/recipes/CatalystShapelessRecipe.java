package com.reborn.forbidden.recipes;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.util.NonNullList;

/**
 * Shapeless recipe whose catalyst survives crafting.
 *
 * <p>Primal Scribing Tools are made with a primordial pearl that the original
 * explicitly calls a catalyst: it is not consumed and stays in the bench. An
 * arcane recipe cannot do that here, because Thaumcraft's arcane workbench
 * always falls back to {@code ForgeHooks.defaultRecipeGetRemainingItems} for its
 * own recipes. This is therefore a plain crafting recipe (registered in the
 * vanilla recipe registry), which the arcane workbench also accepts, and it
 * returns the pearl through {@link #getRemainingItems}.</p>
 */
public class CatalystShapelessRecipe extends ShapelessRecipes {

    private final Item catalyst;
    private final int catalystMeta;

    public CatalystShapelessRecipe(ItemStack result, Item catalyst, int catalystMeta, ItemStack... inputs) {
        super("", result, toIngredients(inputs));
        this.catalyst = catalyst;
        this.catalystMeta = catalystMeta;
    }

    private static NonNullList<Ingredient> toIngredients(ItemStack[] inputs) {
        NonNullList<Ingredient> list = NonNullList.create();
        for (ItemStack stack : inputs) {
            list.add(Ingredient.fromStacks(stack));
        }
        return list;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(InventoryCrafting inv) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(inv.getSizeInventory(), ItemStack.EMPTY);
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (!stack.isEmpty() && stack.getItem() == catalyst && stack.getMetadata() == catalystMeta) {
                remaining.set(i, stack.copy());
            }
        }
        return remaining;
    }
}
