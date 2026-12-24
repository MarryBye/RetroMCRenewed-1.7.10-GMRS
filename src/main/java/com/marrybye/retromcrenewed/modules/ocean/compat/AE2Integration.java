package com.marrybye.retromcrenewed.modules.ocean.compat;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.ocean.OceanConfig;

import cpw.mods.fml.common.Loader;

/** Crystals of Applied Energistics 2 that grow in water. */
public final class AE2Integration {

    private static final Class<?> GROWABLE_CRYSTAL = find();

    private AE2Integration() {}

    private static Class<?> find() {
        if (!Loader.isModLoaded("appliedenergistics2")) return null;
        try {
            return Class.forName("appeng.api.implementations.items.IGrowableCrystal");
        } catch (ClassNotFoundException e) {
            return null;
        }
    }

    public static boolean isGrowingCrystal(EntityItem item) {
        if (GROWABLE_CRYSTAL == null || !OceanConfig.ae2Integration) return false;
        ItemStack stack = item.getEntityItem();
        return stack != null && GROWABLE_CRYSTAL.isInstance(stack.getItem());
    }
}
