package com.marrybye.retromcrenewed.common.registry;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;

import net.minecraft.potion.Potion;

import com.marrybye.retromcrenewed.common.compat.OtherMod;

import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.relauncher.ReflectionHelper;

/** Ids for new effects. 1.7.10 has room for 32, so the list grows when they are used up. */
public final class PotionIds {

    /** GregTech stops the game if the id of its radiation is taken, and it may start after us. */
    private static final int RADIATION = 27;

    private PotionIds() {}

    private static boolean isFree(int id) {
        return Potion.potionTypes[id] == null && !(id == RADIATION && OtherMod.GREGTECH.isLoaded());
    }

    /** The preferred id if it is free, otherwise the next one; -1 if there is none. */
    public static int allocate(String name, int preferred) {
        Potion[] types = Potion.potionTypes;
        // Id 0 is unused in vanilla on purpose and means "no effect", so it is never assigned.
        if (preferred > 0) {
            if (preferred >= types.length) {
                ensureCapacity(preferred + 1);
                types = Potion.potionTypes;
            }
            if (preferred < types.length) {
                if (isFree(preferred)) {
                    return preferred;
                }
                FMLLog.warning(
                    "The id %s of the effect %s is taken by %s",
                    preferred,
                    name,
                    types[preferred] != null ? types[preferred].getName() : "GregTech");
            }
        }
        for (int i = 1; i < types.length; ++i) {
            if (isFree(i)) {
                return i;
            }
        }
        int oldLength = types.length;
        ensureCapacity(oldLength + 8);
        types = Potion.potionTypes;
        for (int i = oldLength; i < types.length; ++i) {
            if (isFree(i)) {
                return i;
            }
        }
        return -1;
    }

    private static void ensureCapacity(int minimum) {
        Potion[] types = Potion.potionTypes;
        if (types.length >= minimum) {
            return;
        }
        int newLength = Math.max(minimum, types.length + 8);
        Potion[] expanded = Arrays.copyOf(types, newLength);
        Field field = ReflectionHelper.findField(Potion.class, "potionTypes", "field_76425_a");
        try {
            try {
                Field modifiers = Field.class.getDeclaredField("modifiers");
                modifiers.setAccessible(true);
                modifiers.setInt(field, field.getModifiers() & ~Modifier.FINAL);
            } catch (Throwable ignored) {
                // Newer JVMs restrict the modifiers field; Unsafe below handles the final static field.
            }
            field.set(null, expanded);
        } catch (Throwable reflectionFailure) {
            try {
                Field unsafeField = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
                unsafeField.setAccessible(true);
                sun.misc.Unsafe unsafe = (sun.misc.Unsafe) unsafeField.get(null);
                Object base = unsafe.staticFieldBase(field);
                long offset = unsafe.staticFieldOffset(field);
                unsafe.putObjectVolatile(base, offset, expanded);
            } catch (Throwable unsafeFailure) {
                FMLLog.warning("The list of effects cannot be made longer: %s", unsafeFailure);
            }
        }
    }
}
