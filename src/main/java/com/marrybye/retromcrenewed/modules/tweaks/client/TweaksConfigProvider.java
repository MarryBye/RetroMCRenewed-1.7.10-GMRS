package com.marrybye.retromcrenewed.modules.tweaks.client;

import com.marrybye.retromcrenewed.common.ui.config.MbConfigCategory;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenBuilder;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenProvider;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcon;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.tweaks.TweaksConfig;

public class TweaksConfigProvider implements MbConfigScreenProvider {

    @Override
    public String getModule() {
        return "tweaks";
    }

    @Override
    public UiIcon getIcon() {
        return UiIcons.TUNE;
    }

    @Override
    public String getTitleKey() {
        return "config.retromcrenewed.tweaks.title";
    }

    @Override
    public void build(MbConfigScreenBuilder builder) {
        MbConfigCategory general = builder
            .category("general", "config.retromcrenewed.tweaks.category.general", UiIcons.COMPASS);
        builder.bool(
            general,
            "config.retromcrenewed.tweaks.enabled",
            "config.retromcrenewed.tweaks.enabled.tooltip",
            () -> TweaksConfig.enabled,
            value -> TweaksConfig.enabled = value,
            true);
        builder.bool(
            general,
            "config.retromcrenewed.tweaks.debugLogging",
            "config.retromcrenewed.tweaks.debugLogging.tooltip",
            () -> TweaksConfig.debugLogging,
            value -> TweaksConfig.debugLogging = value,
            false);
        builder.bool(
            general,
            "config.retromcrenewed.tweaks.waitForLand",
            "config.retromcrenewed.tweaks.waitForLand.tooltip",
            () -> TweaksConfig.waitForLand,
            value -> TweaksConfig.waitForLand = value,
            true);
        builder.integer(
            general,
            "config.retromcrenewed.tweaks.chunksPerTick",
            "config.retromcrenewed.tweaks.chunksPerTick.tooltip",
            () -> TweaksConfig.chunksPerTick,
            value -> TweaksConfig.chunksPerTick = value,
            15,
            5,
            20);

        MbConfigCategory chests = builder
            .category("chests", "config.retromcrenewed.tweaks.category.chests", UiIcons.HOPPER);
        builder.bool(
            chests,
            "config.retromcrenewed.tweaks.chestsAllowAdjacent",
            "config.retromcrenewed.tweaks.chestsAllowAdjacent.tooltip",
            () -> TweaksConfig.chestsAllowAdjacent,
            value -> TweaksConfig.chestsAllowAdjacent = value,
            true);
        builder.bool(
            chests,
            "config.retromcrenewed.tweaks.chestsSneakToSeparate",
            "config.retromcrenewed.tweaks.chestsSneakToSeparate.tooltip",
            () -> TweaksConfig.chestsSneakToSeparate,
            value -> TweaksConfig.chestsSneakToSeparate = value,
            true);

        MbConfigCategory plants = builder
            .category("plants", "config.retromcrenewed.tweaks.category.plants", UiIcons.SAPLING);
        builder.bool(
            plants,
            "config.retromcrenewed.tweaks.sugarCaneAnySoil",
            "config.retromcrenewed.tweaks.sugarCaneAnySoil.tooltip",
            () -> TweaksConfig.sugarCaneAnySoil,
            value -> TweaksConfig.sugarCaneAnySoil = value,
            true);
        builder.bool(
            plants,
            "config.retromcrenewed.tweaks.vegetationAnySoil",
            "config.retromcrenewed.tweaks.vegetationAnySoil.tooltip",
            () -> TweaksConfig.vegetationAnySoil,
            value -> TweaksConfig.vegetationAnySoil = value,
            true);
        builder.bool(
            plants,
            "config.retromcrenewed.tweaks.cactusIgnoresNeighbors",
            "config.retromcrenewed.tweaks.cactusIgnoresNeighbors.tooltip",
            () -> TweaksConfig.cactusIgnoresNeighbors,
            value -> TweaksConfig.cactusIgnoresNeighbors = value,
            true);
        builder.bool(
            plants,
            "config.retromcrenewed.tweaks.leavesModernDecay",
            "config.retromcrenewed.tweaks.leavesModernDecay.tooltip",
            () -> TweaksConfig.leavesModernDecay,
            value -> TweaksConfig.leavesModernDecay = value,
            true);

        MbConfigCategory blocks = builder
            .category("blocks", "config.retromcrenewed.tweaks.category.blocks", UiIcons.CRAFTING_TABLE);
        builder.bool(
            blocks,
            "config.retromcrenewed.tweaks.trapdoorsStayWithoutSupport",
            "config.retromcrenewed.tweaks.trapdoorsStayWithoutSupport.tooltip",
            () -> TweaksConfig.trapdoorsStayWithoutSupport,
            value -> TweaksConfig.trapdoorsStayWithoutSupport = value,
            true);

        MbConfigCategory placement = builder
            .category("placement", "config.retromcrenewed.tweaks.category.placement", UiIcons.MAP);
        builder.bool(
            placement,
            "config.retromcrenewed.tweaks.doorsFromSide",
            "config.retromcrenewed.tweaks.doorsFromSide.tooltip",
            () -> TweaksConfig.doorsFromSide,
            value -> TweaksConfig.doorsFromSide = value,
            true);
        builder.bool(
            placement,
            "config.retromcrenewed.tweaks.bedsFromSide",
            "config.retromcrenewed.tweaks.bedsFromSide.tooltip",
            () -> TweaksConfig.bedsFromSide,
            value -> TweaksConfig.bedsFromSide = value,
            true);
        builder.bool(
            placement,
            "config.retromcrenewed.tweaks.bedsNeedSupport",
            "config.retromcrenewed.tweaks.bedsNeedSupport.tooltip",
            () -> TweaksConfig.bedsNeedSupport,
            value -> TweaksConfig.bedsNeedSupport = value,
            false);

        MbConfigCategory entities = builder
            .category("entities", "config.retromcrenewed.tweaks.category.entities", UiIcons.FEATHER);
        builder.bool(
            entities,
            "config.retromcrenewed.tweaks.boatsDontCrash",
            "config.retromcrenewed.tweaks.boatsDontCrash.tooltip",
            () -> TweaksConfig.boatsDontCrash,
            value -> TweaksConfig.boatsDontCrash = value,
            true);
        builder.bool(
            entities,
            "config.retromcrenewed.tweaks.minecartChestNoExtraChest",
            "config.retromcrenewed.tweaks.minecartChestNoExtraChest.tooltip",
            () -> TweaksConfig.minecartChestNoExtraChest,
            value -> TweaksConfig.minecartChestNoExtraChest = value,
            true);
        builder.bool(
            entities,
            "config.retromcrenewed.tweaks.modernMobCap",
            "config.retromcrenewed.tweaks.modernMobCap.tooltip",
            () -> TweaksConfig.modernMobCap,
            value -> TweaksConfig.modernMobCap = value,
            true);
        builder.bool(
            entities,
            "config.retromcrenewed.tweaks.fairMobShare",
            "config.retromcrenewed.tweaks.fairMobShare.tooltip",
            () -> TweaksConfig.fairMobShare,
            value -> TweaksConfig.fairMobShare = value,
            true);
        builder.bool(
            entities,
            "config.retromcrenewed.tweaks.softerThaumcraftMobs",
            "config.retromcrenewed.tweaks.softerThaumcraftMobs.tooltip",
            () -> TweaksConfig.softerThaumcraftMobs,
            value -> TweaksConfig.softerThaumcraftMobs = value,
            true);
        builder.bool(
            entities,
            "config.retromcrenewed.tweaks.infinitePotions",
            "config.retromcrenewed.tweaks.infinitePotions.tooltip",
            () -> TweaksConfig.infinitePotions,
            value -> TweaksConfig.infinitePotions = value,
            true);
        builder.integer(
            entities,
            "config.retromcrenewed.tweaks.infinitePotionHours",
            "config.retromcrenewed.tweaks.infinitePotionHours.tooltip",
            () -> TweaksConfig.infinitePotionHours,
            value -> TweaksConfig.infinitePotionHours = value,
            10,
            1,
            277);

        builder.onSave(TweaksConfig::save);
    }
}
