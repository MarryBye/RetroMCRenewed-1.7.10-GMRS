package com.marrybye.retromcrenewed.modules.potions;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.UnaryOperator;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Recipes of the brewing stand that 1.7.10 cannot express with the damage of the item. */
public final class Brewing {

    private static final int AWKWARD = 16;

    private static final class Recipe {

        private final Item ingredient;
        private final UnaryOperator<ItemStack> brew;

        private Recipe(Item ingredient, UnaryOperator<ItemStack> brew) {
            this.ingredient = ingredient;
            this.brew = brew;
        }
    }

    private static final List<Recipe> RECIPES = new ArrayList<>();

    private Brewing() {}

    /** The function gets one bottle and returns what becomes of it, or null. */
    public static void add(Item ingredient, UnaryOperator<ItemStack> brew) {
        RECIPES.add(new Recipe(ingredient, brew));
    }

    /** From an awkward potion with an ingredient, and lengthened or strengthened as usual. */
    public static void addPotion(Item ingredient, PotionType normal, PotionType longer, PotionType stronger) {
        if (ingredient != null) add(
            ingredient,
            stack -> stack.getItem() == Items.potionitem && stack.getItemDamage() == AWKWARD && !stack.hasTagCompound()
                ? normal.create(false)
                : null);
        change(Items.redstone, normal, longer);
        change(Items.glowstone_dust, normal, stronger);
    }

    private static void change(Item ingredient, PotionType from, PotionType to) {
        if (to == null) return;
        add(
            ingredient,
            stack -> PotionType.of(stack) == from ? to.writeTo(new ItemStack(stack.getItem(), 1, stack.getItemDamage()))
                : null);
    }

    static void init() {
        addPotion(null, PotionType.TURTLE_MASTER, PotionType.LONG_TURTLE_MASTER, PotionType.STRONG_TURTLE_MASTER);
        // 26.4 takes the membranes of phantoms, which this mod does not have.
        addPotion(Items.feather, PotionType.SLOW_FALLING, PotionType.LONG_SLOW_FALLING, null);
        add(
            Items.gunpowder,
            stack -> PotionType.of(stack) != null && stack.getItem() == Items.potionitem && !PotionType.isSplash(stack)
                ? PotionType.of(stack)
                    .create(true)
                : null);
        add(PotionItems.dragonBreath, stack -> {
            if (!PotionType.isSplash(stack)) return null;
            ItemStack lingering = new ItemStack(PotionItems.lingeringPotion, 1, stack.getItemDamage());
            lingering.setTagCompound(stack.getTagCompound());
            return lingering;
        });
    }

    /** The items above the bottles. */
    public static Set<Item> getIngredients() {
        Set<Item> items = new LinkedHashSet<>();
        for (Recipe recipe : RECIPES) items.add(recipe.ingredient);
        return items;
    }

    /** What a bottle becomes, or null if no recipe of ours fits. */
    public static ItemStack brew(ItemStack bottle, ItemStack ingredient) {
        if (bottle == null || ingredient == null) return null;
        for (Recipe recipe : RECIPES) {
            if (recipe.ingredient != ingredient.getItem()) continue;
            ItemStack result = recipe.brew.apply(bottle);
            if (result != null) return result;
        }
        return null;
    }

    /** Vanilla would go by the damage, which says nothing about our potions. */
    public static boolean isOurs(ItemStack bottle) {
        return bottle != null && (PotionType.of(bottle) != null || bottle.getItem() == PotionItems.lingeringPotion);
    }
}
