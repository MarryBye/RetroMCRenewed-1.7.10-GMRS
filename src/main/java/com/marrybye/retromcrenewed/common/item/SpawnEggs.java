package com.marrybye.retromcrenewed.common.item;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.item.ItemStack;

/** Gives every mob of the mod its egg for the pick block key. All eggs are one item, which the mobs module owns. */
public final class SpawnEggs {

    /** Names of 26.4 for the entity names of 1.7.10; the others only differ in upper case letters. */
    private static final Map<String, String> VANILLA_MOBS = new HashMap<>();

    static {
        VANILLA_MOBS.put("CaveSpider", "cave_spider");
        VANILLA_MOBS.put("EntityHorse", "horse");
        VANILLA_MOBS.put("LavaSlime", "magma_cube");
        VANILLA_MOBS.put("MushroomCow", "mooshroom");
        VANILLA_MOBS.put("Ozelot", "ocelot");
        VANILLA_MOBS.put("PigZombie", "zombified_piglin");
    }

    private static Function<Entity, ItemStack> source = mob -> null;

    private SpawnEggs() {}

    public static void setSource(Function<Entity, ItemStack> eggs) {
        source = eggs;
    }

    /** The egg of a mob, or null if it has none. */
    public static ItemStack of(Entity mob) {
        return source.apply(mob);
    }

    /** The name in 26.4 of the mob in a vanilla spawn egg, whose damage is the id of the mob. Null without a mob. */
    public static String getVanillaMob(int damage) {
        String name = EntityList.getStringFromID(damage);
        return name == null ? null : VANILLA_MOBS.getOrDefault(name, name.toLowerCase(Locale.ROOT));
    }
}
