package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.item.ItemFluidDisplay;

public class NEIServerUtils {

    /** The same item with the same damage, if it has kinds at all. */
    public static boolean areStacksSameType(ItemStack stack1, ItemStack stack2) {
        return stack1 != null && stack2 != null
            && stack1.getItem() == stack2.getItem()
            && (!stack2.getHasSubtypes() || stack2.getItemDamage() == stack1.getItemDamage())
            && ItemStack.areItemStackTagsEqual(stack2, stack1);
    }

    /** The same for recipes, where a number stands for every damage. */
    public static boolean areStacksSameTypeCrafting(ItemStack stack1, ItemStack stack2) {
        return stack1 != null && stack2 != null
            && stack1.getItem() == stack2.getItem()
            && (stack1.getItemDamage() == stack2.getItemDamage()
                || stack1.getItemDamage() == OreDictionary.WILDCARD_VALUE
                || stack2.getItemDamage() == OreDictionary.WILDCARD_VALUE
                || stack1.getItem() != null && stack1.getItem()
                    .isDamageable());
    }

    public static boolean areStacksSameTypeWithNBT(ItemStack stack1, ItemStack stack2) {
        return areStacksSameType(stack1, stack2);
    }

    public static boolean areStacksSameTypeCraftingWithNBT(ItemStack stack1, ItemStack stack2) {
        return areStacksSameTypeCrafting(stack1, stack2)
            && Objects.equals(stack1.getTagCompound(), stack2.getTagCompound());
    }

    public static boolean areStacksIdentical(ItemStack stack1, ItemStack stack2) {
        return ItemStack.areItemStacksEqual(stack1, stack2);
    }

    public static int compareStacks(ItemStack stack1, ItemStack stack2) {
        if (stack1 == stack2) return 0;
        if (stack1 == null || stack2 == null) return stack1 == null ? -1 : 1;
        if (stack1.getItem() != stack2.getItem())
            return Item.getIdFromItem(stack1.getItem()) - Item.getIdFromItem(stack2.getItem());
        if (stack1.stackSize != stack2.stackSize) return stack1.stackSize - stack2.stackSize;
        return stack1.getItemDamage() - stack2.getItemDamage();
    }

    public static ItemStack copyStack(ItemStack stack, int quantity) {
        if (stack == null) return null;
        ItemStack copy = stack.copy();
        copy.stackSize = quantity;
        return copy;
    }

    public static ItemStack copyStack(ItemStack stack) {
        return stack == null ? null : stack.copy();
    }

    /** Everything that recipes have as an ingredient. */
    public static ItemStack[] extractRecipeItems(Object object) {
        if (object instanceof ItemStack stack) return new ItemStack[] { stack };
        if (object instanceof FluidStack fluid) return new ItemStack[] { ItemFluidDisplay.createStack(fluid) };
        if (object instanceof ItemStack[]stacks) return stacks;
        if (object instanceof Object[]kinds) return extractRecipeItems(Arrays.asList(kinds));
        if (object instanceof List<?>list) return list.stream()
            .flatMap(kind -> kind == null ? Stream.empty() : Arrays.stream(extractRecipeItems(kind)))
            .toArray(ItemStack[]::new);
        if (object instanceof Item item) return new ItemStack[] { new ItemStack(item) };
        if (object instanceof Block block)
            return new ItemStack[] { new ItemStack(block, 1, OreDictionary.WILDCARD_VALUE) };
        if (object instanceof String ore) return OreDictionary.getOres(ore)
            .toArray(new ItemStack[0]);
        throw new ClassCastException(object + " is no ingredient");
    }
}
