package com.marrybye.retromcrenewed.modules.skins.client;

import java.util.function.Consumer;
import java.util.function.Supplier;

import com.marrybye.retromcrenewed.common.ui.config.MbConfigCategory;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenBuilder;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenProvider;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcon;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.skins.SkinsConfig;

public class SkinsConfigProvider implements MbConfigScreenProvider {

    private static final String PREFIX = "config.retromcrenewed.skins.";

    @Override
    public String getModule() {
        return "skins";
    }

    @Override
    public UiIcon getIcon() {
        return UiIcons.LAYERS;
    }

    @Override
    public String getTitleKey() {
        return PREFIX + "title";
    }

    @Override
    public void build(MbConfigScreenBuilder builder) {
        MbConfigCategory layers = builder.category("layers", PREFIX + "category.layers", UiIcons.LAYERS);
        bool(
            builder,
            layers,
            "modernModel",
            () -> SkinsConfig.modernModel,
            value -> SkinsConfig.modernModel = value,
            true);
        bool(
            builder,
            layers,
            "defaultSkinVariants",
            () -> SkinsConfig.defaultSkinVariants,
            value -> SkinsConfig.defaultSkinVariants = value,
            true);
        bool(builder, layers, "hat", () -> SkinsConfig.hat, value -> SkinsConfig.hat = value, true);
        bool(builder, layers, "jacket", () -> SkinsConfig.jacket, value -> SkinsConfig.jacket = value, true);
        bool(
            builder,
            layers,
            "rightSleeve",
            () -> SkinsConfig.rightSleeve,
            value -> SkinsConfig.rightSleeve = value,
            true);
        bool(
            builder,
            layers,
            "leftSleeve",
            () -> SkinsConfig.leftSleeve,
            value -> SkinsConfig.leftSleeve = value,
            true);
        bool(
            builder,
            layers,
            "rightPants",
            () -> SkinsConfig.rightPants,
            value -> SkinsConfig.rightPants = value,
            true);
        bool(builder, layers, "leftPants", () -> SkinsConfig.leftPants, value -> SkinsConfig.leftPants = value, true);

        MbConfigCategory general = builder.category("general", PREFIX + "category.general", UiIcons.SEARCH);
        bool(
            builder,
            general,
            "clientLookup",
            () -> SkinsConfig.clientLookup,
            value -> SkinsConfig.clientLookup = value,
            true);
        bool(
            builder,
            general,
            "serverLookup",
            () -> SkinsConfig.serverLookup,
            value -> SkinsConfig.serverLookup = value,
            true);
        builder.integer(
            general,
            PREFIX + "cacheMinutes",
            PREFIX + "cacheMinutes.tooltip",
            () -> SkinsConfig.cacheMinutes,
            value -> SkinsConfig.cacheMinutes = value,
            SkinsConfig.CACHE_MINUTES_DEFAULT,
            SkinsConfig.CACHE_MINUTES_MIN,
            SkinsConfig.CACHE_MINUTES_MAX);
        bool(
            builder,
            general,
            "debugLogging",
            () -> SkinsConfig.debugLogging,
            value -> SkinsConfig.debugLogging = value,
            false);

        builder.onSave(SkinsConfig::save);
    }

    private static void bool(MbConfigScreenBuilder builder, MbConfigCategory category, String key,
        Supplier<Boolean> getter, Consumer<Boolean> setter, boolean defaultValue) {
        builder.bool(category, PREFIX + key, PREFIX + key + ".tooltip", getter, setter, defaultValue);
    }
}
