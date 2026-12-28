package com.marrybye.retromcrenewed.modules.emi.client.recipe;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiCraftingRecipe;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.modules.emi.client.EmiUtil;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.ProxyRecipeManager;

/**
 * A crafting recipe of another mod with a class of its own, which says nothing but whether something fits. Nearly all
 * of
 * them keep their ingredients in a list, so every list in it is tried: it is the right one if the recipe accepts what
 * is
 * in it.
 */
public final class EmiReadRecipe extends EmiCraftingRecipe {

    private static final int GRID = 3;

    private EmiReadRecipe(IRecipe recipe, List<EmiIngredient> input, boolean shapeless) {
        super(input, EmiStack.of(recipe.getRecipeOutput()), ProxyRecipeManager.getId(recipe), shapeless);
        EmiShapedRecipe.setRemainders(input, recipe);
    }

    /** @return null if nothing in it fits */
    public static EmiReadRecipe read(IRecipe recipe, World world) {
        ItemStack output = recipe.getRecipeOutput();
        if (output == null || output.getItem() == null) return null;
        InventoryCrafting grid = EmiUtil.getCraftingInventory();
        for (List<?> list : findLists(recipe)) {
            List<EmiIngredient> items = new ArrayList<>();
            for (Object item : list) items.add(toIngredient(item));
            if (items.contains(null)) continue;
            for (int width = Math.min(GRID, items.size()); width > 0; width--) {
                List<EmiIngredient> placed = place(items, width);
                if (placed == null || !fits(recipe, grid, placed, world)) continue;
                List<EmiIngredient> turned = new ArrayList<>(placed);
                Collections.reverse(turned);
                boolean isShapeless = !turned.equals(placed) && fits(recipe, grid, turned, world);
                return new EmiReadRecipe(recipe, placed, isShapeless);
            }
        }
        return null;
    }

    private static List<List<?>> findLists(Object recipe) {
        List<List<?>> lists = new ArrayList<>();
        for (Class<?> type = recipe.getClass(); type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                try {
                    field.setAccessible(true);
                    List<?> list = toList(field.get(recipe));
                    if (list != null && !list.isEmpty() && list.size() <= GRID * GRID) lists.add(list);
                } catch (ReflectiveOperationException | RuntimeException e) {
                    // The next one, perhaps.
                }
            }
        }
        return lists;
    }

    private static List<?> toList(Object value) {
        if (value instanceof List<?>list) return new ArrayList<>(list);
        if (!(value instanceof Object[])) return null;
        List<Object> list = new ArrayList<>();
        for (int i = 0; i < Array.getLength(value); i++) list.add(Array.get(value, i));
        return list;
    }

    /** Fills the grid line by line. Null if there is no room. */
    static <T> List<T> place(List<T> items, int width, T empty) {
        int height = (items.size() + width - 1) / width;
        if (height > GRID) return null;
        List<T> placed = new ArrayList<>(Collections.nCopies(GRID * GRID, empty));
        for (int i = 0; i < items.size(); i++) placed.set(i / width * GRID + i % width, items.get(i));
        return placed;
    }

    private static List<EmiIngredient> place(List<EmiIngredient> items, int width) {
        return place(items, width, EmiStack.EMPTY);
    }

    private static boolean fits(IRecipe recipe, InventoryCrafting grid, List<EmiIngredient> items, World world) {
        boolean isEmpty = true;
        try {
            for (int i = 0; i < items.size(); i++) {
                if (items.get(i)
                    .isEmpty()) continue;
                isEmpty = false;
                grid.setInventorySlotContents(
                    i,
                    items.get(i)
                        .getEmiStacks()
                        .get(0)
                        .getItemStack()
                        .copy());
            }
            return !isEmpty && recipe.matches(grid, world);
        } catch (RuntimeException | LinkageError e) {
            return false;
        } finally {
            for (int i = 0; i < items.size(); i++) grid.setInventorySlotContents(i, null);
        }
    }

    /** Null for things that are no ingredients. */
    private static EmiIngredient toIngredient(Object item) {
        if (item == null) return EmiStack.EMPTY;
        if (item instanceof ItemStack stack) return stack.getItem() == null ? null : EmiStack.ofPotentialTag(stack, 1);
        if (item instanceof Item plain) return EmiStack.of(plain);
        if (item instanceof Block block) return EmiStack.of(new ItemStack(block));
        if (item instanceof String ore) return any(OreDictionary.getOres(ore, false));
        List<?> list = toList(item);
        if (list != null) return any(list);
        // An interface of the mod, like IRecipeInput of IndustrialCraft.
        for (Method method : item.getClass()
            .getMethods()) {
            if (method.getParameterCount() > 0 || Modifier.isStatic(method.getModifiers())) continue;
            if (method.getReturnType() != List.class && method.getReturnType() != ItemStack[].class) continue;
            try {
                method.setAccessible(true);
                list = toList(method.invoke(item));
                EmiIngredient found = list == null ? null : any(list);
                if (found != null) return found;
            } catch (ReflectiveOperationException | RuntimeException e) {
                // The next one, perhaps.
            }
        }
        return null;
    }

    private static EmiIngredient any(List<?> kinds) {
        List<EmiIngredient> found = new ArrayList<>();
        for (Object kind : kinds) {
            if (!(kind instanceof ItemStack stack) || stack.getItem() == null) return null;
            found.add(EmiStack.ofPotentialTag(stack, 1));
        }
        return found.isEmpty() ? null : EmiIngredient.of(found);
    }
}
