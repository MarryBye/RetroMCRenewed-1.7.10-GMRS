package com.marrybye.retromcrenewed.api.emi.shim.util;

import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.mixins.early.emi.ShapedOreRecipeAccessor;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;

public class SyntheticIdentifier {

    public static ResourceLocation generateId(IRecipe o) {
        if (o == null) {
            return EmiPort.id("null:null");
        } else if (o instanceof ShapedRecipes sr) {
            return EmiPort.id(
                "shaped:" + sr.recipeWidth
                    + "x"
                    + sr.recipeHeight
                    + "/"
                    + describeFlat(sr.recipeItems)
                    + "/"
                    + describe(sr.getRecipeOutput()));
        } else if (o instanceof ShapelessRecipes sr) {
            return EmiPort.id("shapeless:" + describeFlat(sr.recipeItems) + "/" + describe(sr.getRecipeOutput()));
        } else if (o instanceof ShapedOreRecipe sr) {
            return EmiPort.id(
                "shaped_ore:" + ((ShapedOreRecipeAccessor) sr).getRecipeWidth()
                    + "x"
                    + ((ShapedOreRecipeAccessor) sr).getRecipeHeight()
                    + "/"
                    + describeFlat(sr.getInput())
                    + "/"
                    + describe(sr.getRecipeOutput()));
        } else if (o instanceof ShapelessOreRecipe sr) {
            return EmiPort.id("shapeless_ore:" + describeFlat(sr.getInput()) + "/" + describe(sr.getRecipeOutput()));
        }
        return EmiPort.id(
            "unknown:/" + o.getClass()
                .getName() + "/" + describe(((IRecipe) o).getRecipeOutput()));
    }

    private static final Map<List<?>, String> ORES = new IdentityHashMap<>();

    /** The name of a list that a recipe got from the ore dictionary, which gives the same one every time. */
    private static String findOre(List<?> stacks) {
        if (ORES.size() != OreDictionary.getOreNames().length) {
            ORES.clear();
            for (String name : OreDictionary.getOreNames()) {
                ORES.put(OreDictionary.getOres(name), name);
            }
        }
        return ORES.get(stacks);
    }

    public static String describeFlat(List<?> li) {
        return describeFlat(li.stream());
    }

    public static String describeFlat(Object[] items) {
        return describeFlat(Arrays.stream(items));
    }

    public static String describeFlat(Stream<?> stream) {
        return stream.filter(Objects::nonNull)
            .map(SyntheticIdentifier::describe)
            .collect(Collectors.joining("/"));
    }

    /** With the mod it is from, unless that is the game. */
    private static String getName(ItemStack stack) {
        String name = String.valueOf(Item.itemRegistry.getNameForObject(stack.getItem()));
        return name.startsWith("minecraft:") ? name.substring(10) : name.replace(':', '.');
    }

    public static String describe(Object o) {
        if (o == null) {
            return "";
        } else if (o instanceof EmiStack es) {
            return describe(es.getItemStack());
        } else if (o instanceof EmiIngredient ei) {
            return ei.getEmiStacks()
                .stream()
                .map(SyntheticIdentifier::describe)
                .collect(Collectors.joining("/", "[", "]"));
        } else if (o instanceof ItemStack is) {
            if (is.getItem() == null) {
                return "null";
            } else {
                return getName(is) + (is.getHasSubtypes() || is.hasTagCompound() ? "#" : "")
                    + (is.getHasSubtypes() ? is.getItemDamage() : "")
                    + (is.getHasSubtypes() && is.hasTagCompound() ? "#" : "")
                    + (is.hasTagCompound() ? is.getTagCompound()
                        .toString() : "");
            }
        } else if (o instanceof Block b) {
            return describe(new ItemStack(b));
        } else if (o instanceof String s) {
            return s;
        } else if (o instanceof List<?>l) {
            String ore = findOre(l);
            if (ore != null) {
                return ore;
            }
            return l.stream()
                .map(SyntheticIdentifier::describe)
                .collect(Collectors.joining("/", "[", "]"));
        } else if (o instanceof Object[]arr) {
            return Arrays.stream(arr)
                .map(SyntheticIdentifier::describe)
                .collect(Collectors.joining("/", "[", "]"));
        } else {
            return o.getClass()
                .getSimpleName() + "@"
                + Integer.toHexString(System.identityHashCode(o));
        }
    }
}
