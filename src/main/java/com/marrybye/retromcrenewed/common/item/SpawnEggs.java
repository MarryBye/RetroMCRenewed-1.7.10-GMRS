package com.marrybye.retromcrenewed.common.item;

import java.util.function.Function;

import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;

/** Gives every mob of the mod its egg for the pick block key. All eggs are one item, which the mobs module owns. */
public final class SpawnEggs {

    private static Function<Entity, ItemStack> source = mob -> null;

    private SpawnEggs() {}

    public static void setSource(Function<Entity, ItemStack> eggs) {
        source = eggs;
    }

    /** The egg of a mob, or null if it has none. */
    public static ItemStack of(Entity mob) {
        return source.apply(mob);
    }
}
