package com.marrybye.retromcrenewed.modules.village.client;

import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.api.village.VillagerProfession;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigCategory;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenBuilder;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenProvider;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcon;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.village.VillageConfig;

public class VillageConfigProvider implements MbConfigScreenProvider {

    @Override
    public String getModule() {
        return "village";
    }

    @Override
    public UiIcon getIcon() {
        return UiIcons.EMERALD;
    }

    @Override
    public String getTitleKey() {
        return "config.retromcrenewed.village.title";
    }

    @Override
    public void build(MbConfigScreenBuilder builder) {
        MbConfigCategory general = builder
            .category("general", "config.retromcrenewed.village.category.general", UiIcons.EMERALD);
        builder.bool(
            general,
            "config.retromcrenewed.village.enableTrading",
            "config.retromcrenewed.village.enableTrading.tooltip",
            () -> VillageConfig.enableTrading,
            value -> VillageConfig.enableTrading = value,
            true);
        builder.bool(
            general,
            "config.retromcrenewed.village.enableLeveling",
            "config.retromcrenewed.village.enableLeveling.tooltip",
            () -> VillageConfig.enableLeveling,
            value -> VillageConfig.enableLeveling = value,
            true);
        builder.bool(
            general,
            "config.retromcrenewed.village.enablePlayerXp",
            "config.retromcrenewed.village.enablePlayerXp.tooltip",
            () -> VillageConfig.enablePlayerXp,
            value -> VillageConfig.enablePlayerXp = value,
            true);
        builder.bool(
            general,
            "config.retromcrenewed.village.enableTradeRebalance",
            "config.retromcrenewed.village.enableTradeRebalance.tooltip",
            () -> VillageConfig.enableTradeRebalance,
            value -> VillageConfig.enableTradeRebalance = value,
            false);
        builder.bool(
            general,
            "config.retromcrenewed.village.totemFromInventory",
            "config.retromcrenewed.village.totemFromInventory.tooltip",
            () -> VillageConfig.totemFromInventory,
            value -> VillageConfig.totemFromInventory = value,
            false);
        builder.bool(
            general,
            "config.retromcrenewed.village.debugLogging",
            "config.retromcrenewed.village.debugLogging.tooltip",
            () -> VillageConfig.debugLogging,
            value -> VillageConfig.debugLogging = value,
            false);

        MbConfigCategory workstations = builder
            .category("workstations", "config.retromcrenewed.village.category.workstations", UiIcons.CRAFTING_TABLE);
        builder.bool(
            workstations,
            "config.retromcrenewed.village.enableWorkstationClaiming",
            "config.retromcrenewed.village.enableWorkstationClaiming.tooltip",
            () -> VillageConfig.enableWorkstationClaiming,
            value -> VillageConfig.enableWorkstationClaiming = value,
            true);
        builder.bool(
            workstations,
            "config.retromcrenewed.village.enableRestocking",
            "config.retromcrenewed.village.enableRestocking.tooltip",
            () -> VillageConfig.enableRestocking,
            value -> VillageConfig.enableRestocking = value,
            true);
        builder.integer(
            workstations,
            "config.retromcrenewed.village.restocksPerDay",
            "config.retromcrenewed.village.restocksPerDay.tooltip",
            () -> VillageConfig.restocksPerDay,
            value -> VillageConfig.restocksPerDay = value,
            2,
            1,
            10);

        MbConfigCategory overrides = builder.category(
            workstations,
            "workstation_blocks",
            "config.retromcrenewed.village.category.workstation_blocks",
            UiIcons.BOOK);
        for (VillagerProfession profession : VillagerProfession.values()) {
            if (!profession.isRealProfession()) {
                continue;
            }
            String key = profession.getAssetName();
            String label = "config.retromcrenewed.village.workstation." + key;
            if (!StatCollector.canTranslate(label)) {
                label = ProfessionNames.get(profession);
            }
            String tooltip = "config.retromcrenewed.village.workstation.tooltip";
            String defaultValue = joinCsv(profession.getDefaultWorkstations());
            builder.string(overrides, label, tooltip, joinedEntry(profession), value -> {
                String[] split = splitCsv(value);
                VillageConfig.workstationOverrides.put(profession, split);
            }, defaultValue);
        }

        MbConfigCategory skins = builder
            .category("skins", "config.retromcrenewed.village.category.skins", UiIcons.VISIBILITY);
        builder.bool(
            skins,
            "config.retromcrenewed.village.enableModernVillagerSkins",
            "config.retromcrenewed.village.enableModernVillagerSkins.tooltip",
            () -> VillageConfig.enableModernVillagerSkins,
            value -> VillageConfig.enableModernVillagerSkins = value,
            true);

        MbConfigCategory reputation = builder
            .category("reputation", "config.retromcrenewed.village.category.reputation", UiIcons.STAR);
        builder.bool(
            reputation,
            "config.retromcrenewed.village.enableReputation",
            "config.retromcrenewed.village.enableReputation.tooltip",
            () -> VillageConfig.enableReputation,
            value -> VillageConfig.enableReputation = value,
            true);
        builder.bool(
            reputation,
            "config.retromcrenewed.village.enableGossipSharing",
            "config.retromcrenewed.village.enableGossipSharing.tooltip",
            () -> VillageConfig.enableGossipSharing,
            value -> VillageConfig.enableGossipSharing = value,
            true);

        MbConfigCategory raids = builder
            .category("raids", "config.retromcrenewed.village.category.raids", UiIcons.DIAMOND_SWORD);
        builder.bool(
            raids,
            "config.retromcrenewed.village.enableRaids",
            "config.retromcrenewed.village.enableRaids.tooltip",
            () -> VillageConfig.enableRaids,
            value -> VillageConfig.enableRaids = value,
            true);
        builder.bool(
            raids,
            "config.retromcrenewed.village.raidWavesByOmenLevel",
            "config.retromcrenewed.village.raidWavesByOmenLevel.tooltip",
            () -> VillageConfig.raidWavesByOmenLevel,
            value -> VillageConfig.raidWavesByOmenLevel = value,
            true);
        builder.integer(
            raids,
            "config.retromcrenewed.village.raidWavesEasy",
            "config.retromcrenewed.village.raidWavesEasy.tooltip",
            () -> VillageConfig.raidWavesEasy,
            value -> VillageConfig.raidWavesEasy = value,
            3,
            1,
            7);
        builder.integer(
            raids,
            "config.retromcrenewed.village.raidWavesNormal",
            "config.retromcrenewed.village.raidWavesNormal.tooltip",
            () -> VillageConfig.raidWavesNormal,
            value -> VillageConfig.raidWavesNormal = value,
            5,
            1,
            7);
        builder.integer(
            raids,
            "config.retromcrenewed.village.raidWavesHard",
            "config.retromcrenewed.village.raidWavesHard.tooltip",
            () -> VillageConfig.raidWavesHard,
            value -> VillageConfig.raidWavesHard = value,
            7,
            1,
            7);
        builder.integer(
            raids,
            "config.retromcrenewed.village.raidSizePercent",
            "config.retromcrenewed.village.raidSizePercent.tooltip",
            () -> VillageConfig.raidSizePercent,
            value -> VillageConfig.raidSizePercent = value,
            100,
            25,
            400);
        builder.bool(
            raids,
            "config.retromcrenewed.village.enablePatrols",
            "config.retromcrenewed.village.enablePatrols.tooltip",
            () -> VillageConfig.enablePatrols,
            value -> VillageConfig.enablePatrols = value,
            true);
        builder.bool(
            raids,
            "config.retromcrenewed.village.enableRaiderStyles",
            "config.retromcrenewed.village.enableRaiderStyles.tooltip",
            () -> VillageConfig.enableRaiderStyles,
            value -> VillageConfig.enableRaiderStyles = value,
            true);
        builder.integer(
            raids,
            "config.retromcrenewed.village.illagerBadOmenChance",
            "config.retromcrenewed.village.illagerBadOmenChance.tooltip",
            () -> VillageConfig.illagerBadOmenChance,
            value -> VillageConfig.illagerBadOmenChance = value,
            10,
            0,
            100);
        builder.string(
            raids,
            "config.retromcrenewed.village.badOmenSourceEntities",
            "config.retromcrenewed.village.badOmenSourceEntities.tooltip",
            () -> joinCsv(VillageConfig.badOmenSourceEntities),
            value -> VillageConfig.badOmenSourceEntities = splitCsv(value),
            "");

        MbConfigCategory structures = builder
            .category("structures", "config.retromcrenewed.village.category.structures", UiIcons.MAP);
        builder.bool(
            structures,
            "config.retromcrenewed.village.enableModernVillages",
            "config.retromcrenewed.village.enableModernVillages.tooltip",
            () -> VillageConfig.enableModernVillages,
            value -> VillageConfig.enableModernVillages = value,
            true);
        builder.bool(
            structures,
            "config.retromcrenewed.village.enableLegacyBuildings",
            "config.retromcrenewed.village.enableLegacyBuildings.tooltip",
            () -> VillageConfig.enableLegacyBuildings,
            value -> VillageConfig.enableLegacyBuildings = value,
            true);
        builder.bool(
            structures,
            "config.retromcrenewed.village.enableMansions",
            "config.retromcrenewed.village.enableMansions.tooltip",
            () -> VillageConfig.enableMansions,
            value -> VillageConfig.enableMansions = value,
            true);
        builder.integer(
            structures,
            "config.retromcrenewed.village.mansionSpacing",
            "config.retromcrenewed.village.mansionSpacing.tooltip",
            () -> VillageConfig.mansionSpacing,
            value -> VillageConfig.mansionSpacing = value,
            80,
            30,
            500);
        builder.bool(
            structures,
            "config.retromcrenewed.village.enableOutposts",
            "config.retromcrenewed.village.enableOutposts.tooltip",
            () -> VillageConfig.enableOutposts,
            value -> VillageConfig.enableOutposts = value,
            true);
        builder.bool(
            structures,
            "config.retromcrenewed.village.enableWanderingTraders",
            "config.retromcrenewed.village.enableWanderingTraders.tooltip",
            () -> VillageConfig.enableWanderingTraders,
            value -> VillageConfig.enableWanderingTraders = value,
            true);
        builder.integer(
            structures,
            "config.retromcrenewed.village.outpostSpacing",
            "config.retromcrenewed.village.outpostSpacing.tooltip",
            () -> VillageConfig.outpostSpacing,
            value -> VillageConfig.outpostSpacing = value,
            16,
            12,
            500);
        builder.integer(
            structures,
            "config.retromcrenewed.village.outpostPillagerLimit",
            "config.retromcrenewed.village.outpostPillagerLimit.tooltip",
            () -> VillageConfig.outpostPillagerLimit,
            value -> VillageConfig.outpostPillagerLimit = value,
            10,
            1,
            70);

        MbConfigCategory potions = builder
            .category("potions", "config.retromcrenewed.village.category.potions", UiIcons.NETHER_WART);
        builder.integer(
            potions,
            "config.retromcrenewed.village.badOmenPotionId",
            "config.retromcrenewed.village.badOmenPotionId.tooltip",
            () -> VillageConfig.badOmenPotionId,
            value -> VillageConfig.badOmenPotionId = value,
            -1,
            -1,
            127);
        builder.integer(
            potions,
            "config.retromcrenewed.village.heroOfVillagePotionId",
            "config.retromcrenewed.village.heroOfVillagePotionId.tooltip",
            () -> VillageConfig.heroOfVillagePotionId,
            value -> VillageConfig.heroOfVillagePotionId = value,
            -1,
            -1,
            127);

        MbConfigCategory enchantments = builder
            .category("enchantments", "config.retromcrenewed.village.category.enchantments", UiIcons.BOOK_ENCHANTED);
        builder.integer(
            enchantments,
            "config.retromcrenewed.village.quickChargeEnchantmentId",
            "config.retromcrenewed.village.quickChargeEnchantmentId.tooltip",
            () -> VillageConfig.quickChargeEnchantmentId,
            value -> VillageConfig.quickChargeEnchantmentId = value,
            -1,
            -1,
            255);
        builder.integer(
            enchantments,
            "config.retromcrenewed.village.multishotEnchantmentId",
            "config.retromcrenewed.village.multishotEnchantmentId.tooltip",
            () -> VillageConfig.multishotEnchantmentId,
            value -> VillageConfig.multishotEnchantmentId = value,
            -1,
            -1,
            255);

        builder.onSave(VillageConfig::save);
    }

    private static java.util.function.Supplier<String> joinedEntry(VillagerProfession profession) {
        return () -> {
            String[] values = VillageConfig.workstationOverrides.get(profession);
            if (values == null) {
                values = profession.getDefaultWorkstations();
            }
            return joinCsv(values);
        };
    }

    private static String joinCsv(String[] values) {
        if (values == null || values.length == 0) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < values.length; ++i) {
            String entry = values[i] == null ? "" : values[i].trim();
            if (entry.isEmpty()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(',');
            }
            builder.append(entry);
        }
        return builder.toString();
    }

    private static String[] splitCsv(String value) {
        if (value == null || value.trim()
            .isEmpty()) {
            return new String[0];
        }
        String[] parts = value.split(",");
        java.util.List<String> result = new java.util.ArrayList<String>();
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result.toArray(new String[result.size()]);
    }
}
