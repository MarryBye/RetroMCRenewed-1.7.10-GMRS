package com.marrybye.retromcrenewed.common.registry;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;

import com.marrybye.retromcrenewed.RetroMCRenewed;

import cpw.mods.fml.common.registry.EntityRegistry;

/** Registers the entities of all modules, whose ids are counted per mod. */
public final class ModEntityRegistry {

    private static int nextId;

    private ModEntityRegistry() {}

    /** The name an entity is saved with. */
    public static String fullName(String name) {
        return RetroMCRenewed.MODID + "." + name;
    }

    public static void register(Class<? extends Entity> type, String name, int range, int updateInterval,
        boolean sendVelocity) {
        EntityRegistry
            .registerModEntity(type, name, nextId++, RetroMCRenewed.instance, range, updateInterval, sendVelocity);
    }

    /** With the range and the rate of the vanilla monsters. */
    public static void registerMob(Class<? extends EntityLiving> type, String name) {
        register(type, name, 80, 3, true);
    }
}
