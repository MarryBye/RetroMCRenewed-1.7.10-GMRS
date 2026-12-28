package com.marrybye.retromcrenewed.common.compat;

import cpw.mods.fml.common.Loader;

/** Mods that are treated in a special way. What needs their classes is a bridge, see {@code bridges.mods}. */
public enum OtherMod {

    ANGELICA("angelica"),
    APPLIED_ENERGISTICS("appliedenergistics2"),
    BETTER_SPRINTING("bettersprinting"),
    BOGO_SORTER("inventorybogosorter"),
    BOTANIA("Botania"),
    CARRY_ON("carryon", "CarryOn"),
    GREGTECH("gregtech"),
    IMMERSIVE_ENGINEERING("ImmersiveEngineering"),
    INDUSTRIAL_CRAFT("IC2"),
    LWJGL3IFY("lwjgl3ify"),
    MEKANISM("Mekanism"),
    MORPH("Morph"),
    MOUSE_TWEAKS("MouseTweaks"),
    SOUND_FILTERS("soundfilters"),
    STRUCTURE_LIB("structurelib"),
    THAUMCRAFT("Thaumcraft"),
    THERMAL_EXPANSION("ThermalExpansion"),
    TINKERS_CONSTRUCT("TConstruct"),
    WITCHERY("witchery"),
    XAEROS_MINIMAP("XaeroMinimap", "xaerominimap");

    private final String[] ids;

    OtherMod(String... ids) {
        this.ids = ids;
    }

    /** Only after Forge has found all mods. */
    public boolean isLoaded() {
        for (String id : this.ids) if (Loader.isModLoaded(id)) return true;
        return false;
    }
}
