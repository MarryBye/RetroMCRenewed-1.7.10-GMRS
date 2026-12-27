package com.marrybye.retromcrenewed.bridges.mods.options;

import java.lang.reflect.Field;

/** Its skins of 1.8 replace the model of the player and the picture that the module "skins" loads. */
final class FoamFixOptions {

    static final String TRANSFORMER = "pl.asie.foamfix.bugfixmod.coremod.BugfixModClassTransformer";
    static final String[] OPTIONS = { "mc18SkinSupport" };

    private FoamFixOptions() {}

    static void turnOff() {
        Class<?> type = ModOptions.find(TRANSFORMER);
        if (type == null) return;
        try {
            Object transformer = type.getField("instance")
                .get(null);
            if (transformer == null) return;
            // It decides this with the first class that the game loads and never asks its options again.
            Field decision = type.getDeclaredField("applyEarsPatch");
            decision.setAccessible(true);
            decision.set(transformer, false);
            Object settings = type.getField("settings")
                .get(transformer);
            if (settings != null) ModOptions.turnOff("FoamFix", settings.getClass(), settings, OPTIONS);
        } catch (ReflectiveOperationException e) {
            // Another version of it.
        }
    }
}
