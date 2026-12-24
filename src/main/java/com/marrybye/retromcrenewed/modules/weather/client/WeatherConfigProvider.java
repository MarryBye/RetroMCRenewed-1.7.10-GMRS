package com.marrybye.retromcrenewed.modules.weather.client;

import net.minecraft.client.Minecraft;

import com.marrybye.retromcrenewed.common.ui.config.MbConfigCategory;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenBuilder;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenProvider;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcon;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.weather.WeatherConfig;

public class WeatherConfigProvider implements MbConfigScreenProvider {

    @Override
    public String getModule() {
        return "weather";
    }

    @Override
    public UiIcon getIcon() {
        return UiIcons.AC_UNIT;
    }

    @Override
    public String getTitleKey() {
        return "config.retromcrenewed.weather.title";
    }

    @Override
    public void build(MbConfigScreenBuilder builder) {
        MbConfigCategory general = builder
            .category("general", "config.retromcrenewed.weather.category.general", UiIcons.COMPASS);
        builder.bool(
            general,
            "config.retromcrenewed.weather.enabled",
            "config.retromcrenewed.weather.enabled.tooltip",
            () -> WeatherConfig.enabled,
            value -> WeatherConfig.enabled = value,
            true);
        builder.bool(
            general,
            "config.retromcrenewed.weather.debugLogging",
            "config.retromcrenewed.weather.debugLogging.tooltip",
            () -> WeatherConfig.debugLogging,
            value -> WeatherConfig.debugLogging = value,
            false);
        builder.bool(
            general,
            "config.retromcrenewed.weather.absoluteWinter",
            "config.retromcrenewed.weather.absoluteWinter.tooltip",
            () -> WeatherConfig.absoluteWinter,
            value -> WeatherConfig.absoluteWinter = value,
            false);
        builder.bool(
            general,
            "config.retromcrenewed.weather.forceWinterWeather",
            "config.retromcrenewed.weather.forceWinterWeather.tooltip",
            () -> WeatherConfig.forceWinterWeather,
            value -> WeatherConfig.forceWinterWeather = value,
            false);
        builder.string(
            general,
            "config.retromcrenewed.weather.absoluteWinterDimensions",
            "config.retromcrenewed.weather.absoluteWinterDimensions.tooltip",
            () -> WeatherConfig.joinIntList(WeatherConfig.absoluteWinterDimensions),
            value -> WeatherConfig.absoluteWinterDimensions = WeatherConfig.parseIntList(value),
            "0");
        builder.string(
            general,
            "config.retromcrenewed.weather.excludedDimensions",
            "config.retromcrenewed.weather.excludedDimensions.tooltip",
            () -> WeatherConfig.joinIntList(WeatherConfig.excludedDimensions),
            value -> WeatherConfig.excludedDimensions = WeatherConfig.parseIntList(value),
            "-1, 1");
        builder.string(
            general,
            "config.retromcrenewed.weather.extraSnowyBiomes",
            "config.retromcrenewed.weather.extraSnowyBiomes.tooltip",
            () -> WeatherConfig.joinList(WeatherConfig.extraSnowyBiomes),
            value -> WeatherConfig.extraSnowyBiomes = WeatherConfig.parseList(value),
            "");
        builder.string(
            general,
            "config.retromcrenewed.weather.excludedBiomes",
            "config.retromcrenewed.weather.excludedBiomes.tooltip",
            () -> WeatherConfig.joinList(WeatherConfig.excludedBiomes),
            value -> WeatherConfig.excludedBiomes = WeatherConfig.parseList(value),
            "");
        builder.bool(
            general,
            "config.retromcrenewed.weather.snowyLeaves",
            "config.retromcrenewed.weather.snowyLeaves.tooltip",
            () -> WeatherConfig.snowyLeaves,
            value -> WeatherConfig.snowyLeaves = value,
            true);
        builder.bool(
            general,
            "config.retromcrenewed.weather.snowyPlants",
            "config.retromcrenewed.weather.snowyPlants.tooltip",
            () -> WeatherConfig.snowyPlants,
            value -> WeatherConfig.snowyPlants = value,
            true);
        builder.bool(
            general,
            "config.retromcrenewed.weather.desertSandstorm",
            "config.retromcrenewed.weather.desertSandstorm.tooltip",
            () -> WeatherConfig.desertSandstorm,
            value -> WeatherConfig.desertSandstorm = value,
            true);
        builder.bool(
            general,
            "config.retromcrenewed.weather.visualSnowCover",
            "config.retromcrenewed.weather.visualSnowCover.tooltip",
            () -> WeatherConfig.visualSnowCover,
            value -> WeatherConfig.visualSnowCover = value,
            true);
        builder.bool(
            general,
            "config.retromcrenewed.weather.snowLogging",
            "config.retromcrenewed.weather.snowLogging.tooltip",
            () -> WeatherConfig.snowLogging,
            value -> WeatherConfig.snowLogging = value,
            true);
        builder.bool(
            general,
            "config.retromcrenewed.weather.realSnowLogging",
            "config.retromcrenewed.weather.realSnowLogging.tooltip",
            () -> WeatherConfig.realSnowLogging,
            value -> WeatherConfig.realSnowLogging = value,
            true);
        builder.string(
            general,
            "config.retromcrenewed.weather.snowlogBlockWhitelist",
            "config.retromcrenewed.weather.snowlogBlockWhitelist.tooltip",
            () -> WeatherConfig.joinList(WeatherConfig.snowlogBlockWhitelist),
            value -> WeatherConfig.snowlogBlockWhitelist = WeatherConfig.parseList(value),
            "");
        builder.string(
            general,
            "config.retromcrenewed.weather.snowlogBlockBlacklist",
            "config.retromcrenewed.weather.snowlogBlockBlacklist.tooltip",
            () -> WeatherConfig.joinList(WeatherConfig.snowlogBlockBlacklist),
            value -> WeatherConfig.snowlogBlockBlacklist = WeatherConfig.parseList(value),
            "");
        builder.string(
            general,
            "config.retromcrenewed.weather.plantTintWhitelist",
            "config.retromcrenewed.weather.plantTintWhitelist.tooltip",
            () -> WeatherConfig.joinList(WeatherConfig.plantTintWhitelist),
            value -> WeatherConfig.plantTintWhitelist = WeatherConfig.parseList(value),
            "");
        builder.string(
            general,
            "config.retromcrenewed.weather.plantTintBlacklist",
            "config.retromcrenewed.weather.plantTintBlacklist.tooltip",
            () -> WeatherConfig.joinList(WeatherConfig.plantTintBlacklist),
            value -> WeatherConfig.plantTintBlacklist = WeatherConfig.parseList(value),
            "");
        builder.string(
            general,
            "config.retromcrenewed.weather.leafTintWhitelist",
            "config.retromcrenewed.weather.leafTintWhitelist.tooltip",
            () -> WeatherConfig.joinList(WeatherConfig.leafTintWhitelist),
            value -> WeatherConfig.leafTintWhitelist = WeatherConfig.parseList(value),
            "");
        builder.string(
            general,
            "config.retromcrenewed.weather.leafTintBlacklist",
            "config.retromcrenewed.weather.leafTintBlacklist.tooltip",
            () -> WeatherConfig.joinList(WeatherConfig.leafTintBlacklist),
            value -> WeatherConfig.leafTintBlacklist = WeatherConfig.parseList(value),
            "");

        MbConfigCategory snow = builder.category("snow", "config.retromcrenewed.weather.category.snow", UiIcons.LEAVES);
        builder.bool(
            snow,
            "config.retromcrenewed.weather.snowAccumulation",
            "config.retromcrenewed.weather.snowAccumulation.tooltip",
            () -> WeatherConfig.snowAccumulation,
            value -> WeatherConfig.snowAccumulation = value,
            true);
        builder.integer(
            snow,
            "config.retromcrenewed.weather.snowAccumulationIntervalTicks",
            "config.retromcrenewed.weather.snowAccumulationIntervalTicks.tooltip",
            () -> WeatherConfig.snowAccumulationIntervalTicks,
            value -> WeatherConfig.snowAccumulationIntervalTicks = value,
            40,
            1,
            1200,
            20);
        builder.integer(
            snow,
            "config.retromcrenewed.weather.snowAccumulationAttempts",
            "config.retromcrenewed.weather.snowAccumulationAttempts.tooltip",
            () -> WeatherConfig.snowAccumulationAttempts,
            value -> WeatherConfig.snowAccumulationAttempts = value,
            8,
            0,
            64);
        builder.integer(
            snow,
            "config.retromcrenewed.weather.snowAccumulationRadius",
            "config.retromcrenewed.weather.snowAccumulationRadius.tooltip",
            () -> WeatherConfig.snowAccumulationRadius,
            value -> WeatherConfig.snowAccumulationRadius = value,
            2,
            0,
            8);
        builder.integer(
            snow,
            "config.retromcrenewed.weather.snowMaxLayers",
            "config.retromcrenewed.weather.snowMaxLayers.tooltip",
            () -> WeatherConfig.snowMaxLayers,
            value -> WeatherConfig.snowMaxLayers = value,
            4,
            1,
            8);
        builder.integer(
            snow,
            "config.retromcrenewed.weather.snowMaxHeight",
            "config.retromcrenewed.weather.snowMaxHeight.tooltip",
            () -> WeatherConfig.snowMaxHeight,
            value -> WeatherConfig.snowMaxHeight = value,
            1,
            1,
            16);
        builder.bool(
            snow,
            "config.retromcrenewed.weather.snowUnderTrees",
            "config.retromcrenewed.weather.snowUnderTrees.tooltip",
            () -> WeatherConfig.snowUnderTrees,
            value -> WeatherConfig.snowUnderTrees = value,
            true);
        builder.bool(
            snow,
            "config.retromcrenewed.weather.snowOnLeaves",
            "config.retromcrenewed.weather.snowOnLeaves.tooltip",
            () -> WeatherConfig.snowOnLeaves,
            value -> WeatherConfig.snowOnLeaves = value,
            true);
        builder.bool(
            snow,
            "config.retromcrenewed.weather.snowMelting",
            "config.retromcrenewed.weather.snowMelting.tooltip",
            () -> WeatherConfig.snowMelting,
            value -> WeatherConfig.snowMelting = value,
            true);
        builder.bool(
            snow,
            "config.retromcrenewed.weather.snowSmoothing",
            "config.retromcrenewed.weather.snowSmoothing.tooltip",
            () -> WeatherConfig.snowSmoothing,
            value -> WeatherConfig.snowSmoothing = value,
            false);
        builder.bool(
            snow,
            "config.retromcrenewed.weather.snowWorldgenUnderTrees",
            "config.retromcrenewed.weather.snowWorldgenUnderTrees.tooltip",
            () -> WeatherConfig.snowWorldgenUnderTrees,
            value -> WeatherConfig.snowWorldgenUnderTrees = value,
            true);
        builder.bool(
            snow,
            "config.retromcrenewed.weather.snowWorldgenTopLayers",
            "config.retromcrenewed.weather.snowWorldgenTopLayers.tooltip",
            () -> WeatherConfig.snowWorldgenTopLayers,
            value -> WeatherConfig.snowWorldgenTopLayers = value,
            true);
        builder.bool(
            snow,
            "config.retromcrenewed.weather.freezeWater",
            "config.retromcrenewed.weather.freezeWater.tooltip",
            () -> WeatherConfig.freezeWater,
            value -> WeatherConfig.freezeWater = value,
            true);
        builder.integer(
            snow,
            "config.retromcrenewed.weather.freezeWaterDepth",
            "config.retromcrenewed.weather.freezeWaterDepth.tooltip",
            () -> WeatherConfig.freezeWaterDepth,
            value -> WeatherConfig.freezeWaterDepth = value,
            1,
            1,
            16);
        builder.bool(
            snow,
            "config.retromcrenewed.weather.quenchSurfaceLava",
            "config.retromcrenewed.weather.quenchSurfaceLava.tooltip",
            () -> WeatherConfig.quenchSurfaceLava,
            value -> WeatherConfig.quenchSurfaceLava = value,
            true);
        builder.bool(
            snow,
            "config.retromcrenewed.weather.retrofitExistingChunks",
            "config.retromcrenewed.weather.retrofitExistingChunks.tooltip",
            () -> WeatherConfig.retrofitExistingChunks,
            value -> WeatherConfig.retrofitExistingChunks = value,
            false);

        MbConfigCategory powder = builder
            .category("powder", "config.retromcrenewed.weather.category.powder", UiIcons.BUCKET_WATER);
        builder.bool(
            powder,
            "config.retromcrenewed.weather.powderSnowWorldgen",
            "config.retromcrenewed.weather.powderSnowWorldgen.tooltip",
            () -> WeatherConfig.powderSnowWorldgen,
            value -> WeatherConfig.powderSnowWorldgen = value,
            true);
        builder.bool(
            powder,
            "config.retromcrenewed.weather.powderSnowFreezing",
            "config.retromcrenewed.weather.powderSnowFreezing.tooltip",
            () -> WeatherConfig.powderSnowFreezing,
            value -> WeatherConfig.powderSnowFreezing = value,
            true);
        builder.integer(
            powder,
            "config.retromcrenewed.weather.powderSnowDamageInterval",
            "config.retromcrenewed.weather.powderSnowDamageInterval.tooltip",
            () -> WeatherConfig.powderSnowDamageInterval,
            value -> WeatherConfig.powderSnowDamageInterval = value,
            40,
            20,
            200,
            10);
        builder.bool(
            powder,
            "config.retromcrenewed.weather.powderSnowBootsWalk",
            "config.retromcrenewed.weather.powderSnowBootsWalk.tooltip",
            () -> WeatherConfig.powderSnowBootsWalk,
            value -> WeatherConfig.powderSnowBootsWalk = value,
            true);
        builder.bool(
            powder,
            "config.retromcrenewed.weather.powderSnowFrostOverlay",
            "config.retromcrenewed.weather.powderSnowFrostOverlay.tooltip",
            () -> WeatherConfig.powderSnowFrostOverlay,
            value -> WeatherConfig.powderSnowFrostOverlay = value,
            true);
        builder.bool(
            powder,
            "config.retromcrenewed.weather.powderSnowExtinguishFire",
            "config.retromcrenewed.weather.powderSnowExtinguishFire.tooltip",
            () -> WeatherConfig.powderSnowExtinguishFire,
            value -> WeatherConfig.powderSnowExtinguishFire = value,
            true);

        MbConfigCategory gui = builder.category("gui", "config.retromcrenewed.weather.category.gui", UiIcons.PAPER);
        builder.bool(
            gui,
            "config.retromcrenewed.weather.guiSnowfall",
            "config.retromcrenewed.weather.guiSnowfall.tooltip",
            () -> WeatherConfig.guiSnowfall,
            value -> WeatherConfig.guiSnowfall = value,
            true);
        builder.bool(
            gui,
            "config.retromcrenewed.weather.guiSnowAccumulation",
            "config.retromcrenewed.weather.guiSnowAccumulation.tooltip",
            () -> WeatherConfig.guiSnowAccumulation,
            value -> WeatherConfig.guiSnowAccumulation = value,
            true);
        builder.bool(
            gui,
            "config.retromcrenewed.weather.guiSnowCover",
            "config.retromcrenewed.weather.guiSnowCover.tooltip",
            () -> WeatherConfig.guiSnowCover,
            value -> WeatherConfig.guiSnowCover = value,
            true);
        builder.bool(
            gui,
            "config.retromcrenewed.weather.guiHudSnowCover",
            "config.retromcrenewed.weather.guiHudSnowCover.tooltip",
            () -> WeatherConfig.guiHudSnowCover,
            value -> WeatherConfig.guiHudSnowCover = value,
            true);
        builder.bool(
            gui,
            "config.retromcrenewed.weather.guiSnowAllScreens",
            "config.retromcrenewed.weather.guiSnowAllScreens.tooltip",
            () -> WeatherConfig.guiSnowAllScreens,
            value -> WeatherConfig.guiSnowAllScreens = value,
            true);
        builder.integer(
            gui,
            "config.retromcrenewed.weather.guiSnowIntensity",
            "config.retromcrenewed.weather.guiSnowIntensity.tooltip",
            () -> WeatherConfig.guiSnowIntensity,
            value -> WeatherConfig.guiSnowIntensity = value,
            60,
            0,
            200,
            10);
        builder.integer(
            gui,
            "config.retromcrenewed.weather.guiSnowMaxHeightPercent",
            "config.retromcrenewed.weather.guiSnowMaxHeightPercent.tooltip",
            () -> WeatherConfig.guiSnowMaxHeightPercent,
            value -> WeatherConfig.guiSnowMaxHeightPercent = value,
            50,
            5,
            80,
            5);
        builder.string(
            gui,
            "config.retromcrenewed.weather.guiSnowScreenBlacklist",
            "config.retromcrenewed.weather.guiSnowScreenBlacklist.tooltip",
            () -> WeatherConfig.joinList(WeatherConfig.guiSnowScreenBlacklist),
            value -> WeatherConfig.guiSnowScreenBlacklist = WeatherConfig.parseList(value),
            "GuiChat, GuiSleepMP, GuiWinGame, GuiDownloadTerrain, GuiConnecting");

        builder.onSave(WeatherConfigProvider::save);
    }

    /** Tints and snow covers are baked into chunk meshes, so an open world has to be rebuilt to show new options. */
    private static void save() {
        WeatherConfig.save();
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.theWorld != null && minecraft.renderGlobal != null) {
            minecraft.renderGlobal.loadRenderers();
        }
    }
}
