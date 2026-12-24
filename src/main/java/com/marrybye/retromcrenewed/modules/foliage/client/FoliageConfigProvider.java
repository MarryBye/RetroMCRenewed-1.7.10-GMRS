package com.marrybye.retromcrenewed.modules.foliage.client;

import com.marrybye.retromcrenewed.common.ui.config.MbConfigCategory;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenBuilder;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenProvider;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcon;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.foliage.FoliageConfig;

public class FoliageConfigProvider implements MbConfigScreenProvider {

    @Override
    public String getModule() {
        return "foliage";
    }

    @Override
    public UiIcon getIcon() {
        return UiIcons.LEAVES;
    }

    @Override
    public String getTitleKey() {
        return "config.retromcrenewed.foliage.title";
    }

    @Override
    public void build(MbConfigScreenBuilder builder) {
        MbConfigCategory general = builder
            .category("general", "config.retromcrenewed.foliage.category.general", UiIcons.LEAVES);
        builder.bool(
            general,
            "config.retromcrenewed.foliage.enabled",
            "config.retromcrenewed.foliage.enabled.tooltip",
            () -> FoliageConfig.enabled,
            value -> FoliageConfig.enabled = value,
            FoliageConfig.DEFAULT_ENABLED);
        builder.bool(
            general,
            "config.retromcrenewed.foliage.debugLogging",
            "config.retromcrenewed.foliage.debugLogging.tooltip",
            () -> FoliageConfig.debugLogging,
            value -> FoliageConfig.debugLogging = value,
            FoliageConfig.DEFAULT_DEBUG_LOGGING);

        builder.bool(
            general,
            "config.retromcrenewed.foliage.leatherBootsWalk",
            "config.retromcrenewed.foliage.leatherBootsWalk.tooltip",
            () -> FoliageConfig.leatherBootsWalk,
            value -> FoliageConfig.leatherBootsWalk = value,
            FoliageConfig.DEFAULT_LEATHER_BOOTS_WALK);
        builder.integer(
            general,
            "config.retromcrenewed.foliage.trailblazerEnchantmentId",
            "config.retromcrenewed.foliage.trailblazerEnchantmentId.tooltip",
            () -> FoliageConfig.trailblazerEnchantmentId,
            value -> FoliageConfig.trailblazerEnchantmentId = value,
            FoliageConfig.TRAILBLAZER_ID_DEFAULT,
            FoliageConfig.TRAILBLAZER_ID_MIN,
            FoliageConfig.TRAILBLAZER_ID_MAX);

        MbConfigCategory feel = builder
            .category("feel", "config.retromcrenewed.foliage.category.feel", UiIcons.FEATHER);
        builder.decimal(
            feel,
            "config.retromcrenewed.foliage.horizontalDamping",
            "config.retromcrenewed.foliage.horizontalDamping.tooltip",
            () -> (float) FoliageConfig.horizontalDamping,
            value -> FoliageConfig.horizontalDamping = value,
            (float) FoliageConfig.HORIZONTAL_DAMPING_DEFAULT,
            (float) FoliageConfig.HORIZONTAL_DAMPING_MIN,
            (float) FoliageConfig.HORIZONTAL_DAMPING_MAX,
            (float) FoliageConfig.HORIZONTAL_DAMPING_STEP);
        builder.decimal(
            feel,
            "config.retromcrenewed.foliage.verticalDamping",
            "config.retromcrenewed.foliage.verticalDamping.tooltip",
            () -> (float) FoliageConfig.verticalDamping,
            value -> FoliageConfig.verticalDamping = value,
            (float) FoliageConfig.VERTICAL_DAMPING_DEFAULT,
            (float) FoliageConfig.VERTICAL_DAMPING_MIN,
            (float) FoliageConfig.VERTICAL_DAMPING_MAX,
            (float) FoliageConfig.VERTICAL_DAMPING_STEP);
        builder.decimal(
            feel,
            "config.retromcrenewed.foliage.maxFallSpeed",
            "config.retromcrenewed.foliage.maxFallSpeed.tooltip",
            () -> (float) FoliageConfig.maxFallSpeed,
            value -> FoliageConfig.maxFallSpeed = value,
            (float) FoliageConfig.MAX_FALL_SPEED_DEFAULT,
            (float) FoliageConfig.MAX_FALL_SPEED_MIN,
            (float) FoliageConfig.MAX_FALL_SPEED_MAX,
            (float) FoliageConfig.MAX_FALL_SPEED_STEP);
        builder.decimal(
            feel,
            "config.retromcrenewed.foliage.fallDistanceMultiplier",
            "config.retromcrenewed.foliage.fallDistanceMultiplier.tooltip",
            () -> (float) FoliageConfig.fallDistanceMultiplier,
            value -> FoliageConfig.fallDistanceMultiplier = value,
            (float) FoliageConfig.FALL_DISTANCE_MULTIPLIER_DEFAULT,
            (float) FoliageConfig.FALL_DISTANCE_MULTIPLIER_MIN,
            (float) FoliageConfig.FALL_DISTANCE_MULTIPLIER_MAX,
            (float) FoliageConfig.FALL_DISTANCE_MULTIPLIER_STEP);

        MbConfigCategory sound = builder
            .category("sound", "config.retromcrenewed.foliage.category.sound", UiIcons.NOTEBLOCK);
        builder.integer(
            sound,
            "config.retromcrenewed.foliage.soundIntervalTicks",
            "config.retromcrenewed.foliage.soundIntervalTicks.tooltip",
            () -> FoliageConfig.soundIntervalTicks,
            value -> FoliageConfig.soundIntervalTicks = value,
            FoliageConfig.SOUND_INTERVAL_TICKS_DEFAULT,
            FoliageConfig.SOUND_INTERVAL_TICKS_MIN,
            FoliageConfig.SOUND_INTERVAL_TICKS_MAX);
        builder.decimal(
            sound,
            "config.retromcrenewed.foliage.soundVolume",
            "config.retromcrenewed.foliage.soundVolume.tooltip",
            () -> (float) FoliageConfig.soundVolume,
            value -> FoliageConfig.soundVolume = value,
            (float) FoliageConfig.SOUND_VOLUME_DEFAULT,
            (float) FoliageConfig.SOUND_VOLUME_MIN,
            (float) FoliageConfig.SOUND_VOLUME_MAX,
            (float) FoliageConfig.SOUND_VOLUME_STEP);
        builder.decimal(
            sound,
            "config.retromcrenewed.foliage.soundPitch",
            "config.retromcrenewed.foliage.soundPitch.tooltip",
            () -> (float) FoliageConfig.soundPitch,
            value -> FoliageConfig.soundPitch = value,
            (float) FoliageConfig.SOUND_PITCH_DEFAULT,
            (float) FoliageConfig.SOUND_PITCH_MIN,
            (float) FoliageConfig.SOUND_PITCH_MAX,
            (float) FoliageConfig.SOUND_PITCH_STEP);
        builder.decimal(
            sound,
            "config.retromcrenewed.foliage.moveThreshold",
            "config.retromcrenewed.foliage.moveThreshold.tooltip",
            () -> (float) FoliageConfig.moveThreshold,
            value -> FoliageConfig.moveThreshold = value,
            (float) FoliageConfig.MOVE_THRESHOLD_DEFAULT,
            (float) FoliageConfig.MOVE_THRESHOLD_MIN,
            (float) FoliageConfig.MOVE_THRESHOLD_MAX,
            (float) FoliageConfig.MOVE_THRESHOLD_STEP);

        builder.onSave(FoliageConfig::save);
    }
}
