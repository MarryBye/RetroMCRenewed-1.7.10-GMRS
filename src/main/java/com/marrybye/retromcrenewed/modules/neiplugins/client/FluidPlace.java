package com.marrybye.retromcrenewed.modules.neiplugins.client;

import java.awt.Rectangle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;

import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.PositionedStack;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.IRecipeHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.TemplateRecipeHandler;

/**
 * A fluid in a recipe that its plugin draws. Not Enough Items only knew items, so every mod wrote a class for its
 * tanks.
 * All of them hold a fluid or a tank, and most of them the rectangle where it is.
 */
final class FluidPlace {

    /** Lists, then tanks, then what is in them. */
    private static final int DEPTH = 3;
    private static final Map<Class<?>, List<Field>> FIELDS = new HashMap<>();

    final EmiStack fluid;
    final boolean isOutput;
    /** Null if it is not known. */
    final Rectangle place;

    private FluidPlace(FluidStack fluid, boolean isOutput, Rectangle place) {
        this.fluid = EmiStack.of(fluid);
        this.isOutput = isOutput;
        this.place = place;
    }

    /** @param right where the last ingredient is; results are behind it */
    static List<FluidPlace> find(IRecipeHandler handler, int number, int right) {
        if (!(handler instanceof TemplateRecipeHandler template) || number >= template.arecipes.size())
            return Collections.emptyList();
        return find(template.arecipes.get(number), right);
    }

    static List<FluidPlace> find(Object recipe, int right) {
        List<FluidPlace> found = new ArrayList<>();
        for (Field field : getFields(recipe.getClass())) collect(get(field, recipe), field.getName(), right, 1, found);
        // A recipe often holds the fluid as well as the tank that shows it.
        found.removeIf(
            fluid -> fluid.place == null && found.stream()
                .anyMatch(other -> other.place != null && other.fluid.isEqual(fluid.fluid)));
        return found;
    }

    private static void collect(Object value, String name, int right, int depth, List<FluidPlace> found) {
        if (value == null || depth > DEPTH) return;
        if (value instanceof Object[]array) {
            for (Object entry : array) collect(entry, name, right, depth + 1, found);
        } else if (value instanceof Collection<?>all) {
            for (Object entry : all) collect(entry, name, right, depth + 1, found);
        } else if (getFluid(value) != null) add(getFluid(value), name, right, null, found);
        else if (!isForeign(value.getClass())) return;
        else {
            Rectangle place = null;
            List<FluidStack> fluids = new ArrayList<>();
            for (Field field : getFields(value.getClass())) {
                Object part = get(field, value);
                if (part instanceof Rectangle rectangle) place = rectangle;
                else if (getFluid(part) != null) fluids.add(getFluid(part));
            }
            for (FluidStack fluid : fluids) add(fluid, name, right, place, found);
        }
    }

    private static void add(FluidStack fluid, String name, int right, Rectangle place, List<FluidPlace> found) {
        if (fluid.getFluid() == null) return;
        found.add(new FluidPlace(fluid, isOutput(name, right, place), place));
    }

    /** By the name of the field, or else by the place. */
    static boolean isOutput(String name, int right, Rectangle place) {
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.contains("out") || lower.contains("result") || lower.contains("product")) return true;
        if (lower.contains("input") || lower.contains("ingred")) return false;
        return place != null && place.x > right;
    }

    private static FluidStack getFluid(Object value) {
        if (value instanceof FluidStack fluid) return fluid;
        return value instanceof IFluidTank tank ? tank.getFluid() : null;
    }

    /** Classes of the mod itself. The handler is the outer class of the recipe and holds all other recipes. */
    private static boolean isForeign(Class<?> type) {
        return !type.isPrimitive() && !type.isEnum()
            && !type.getName()
                .startsWith("java")
            && !type.getName()
                .startsWith("net.minecraft")
            && !PositionedStack.class.isAssignableFrom(type)
            && !IRecipeHandler.class.isAssignableFrom(type);
    }

    private static List<Field> getFields(Class<?> type) {
        List<Field> known = FIELDS.get(type);
        if (known != null) return known;
        List<Field> fields = new ArrayList<>();
        for (Class<?> parent = type; isForeign(parent) && parent != Object.class; parent = parent.getSuperclass()) {
            for (Field field : parent.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType()
                    .isPrimitive()) continue;
                field.setAccessible(true);
                fields.add(field);
            }
        }
        FIELDS.put(type, fields);
        return fields;
    }

    private static Object get(Field field, Object owner) {
        try {
            return field.get(owner);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
