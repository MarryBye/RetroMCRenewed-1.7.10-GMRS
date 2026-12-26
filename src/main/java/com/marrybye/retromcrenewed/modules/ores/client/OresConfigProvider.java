package com.marrybye.retromcrenewed.modules.ores.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import com.marrybye.retromcrenewed.common.ui.config.MbConfigCategory;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenBuilder;
import com.marrybye.retromcrenewed.common.ui.config.MbConfigScreenProvider;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcon;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.ores.Ores;
import com.marrybye.retromcrenewed.modules.ores.config.OreGenMode;
import com.marrybye.retromcrenewed.modules.ores.config.OreVeinType;
import com.marrybye.retromcrenewed.modules.ores.config.OresConfig;
import com.marrybye.retromcrenewed.modules.ores.config.PatternAnimation;
import com.marrybye.retromcrenewed.modules.ores.config.VeinType;
import com.marrybye.retromcrenewed.modules.ores.ore.HostRock;
import com.marrybye.retromcrenewed.modules.ores.ore.Ore;
import com.marrybye.retromcrenewed.modules.ores.ore.OreLooks;
import com.marrybye.retromcrenewed.modules.ores.world.BiomeFilter;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class OresConfigProvider implements MbConfigScreenProvider {

    @Override
    public String getModule() {
        return "ores";
    }

    @Override
    public UiIcon getIcon() {
        return UiIcons.DIAMOND_ORE;
    }

    @Override
    public String getTitleKey() {
        return "config.retromcrenewed.ores.title";
    }

    @Override
    public void build(MbConfigScreenBuilder builder) {
        MbConfigCategory general = builder
            .category("general", "config.retromcrenewed.ores.category.general", UiIcons.DIAMOND_ORE);
        builder.bool(
            general,
            "config.retromcrenewed.ores.allowProcessing",
            "config.retromcrenewed.ores.allowProcessing.tooltip",
            () -> OresConfig.allowProcessing,
            value -> OresConfig.allowProcessing = value,
            true);
        builder.bool(
            general,
            "config.retromcrenewed.ores.requireRegisteredMaterial",
            "config.retromcrenewed.ores.requireRegisteredMaterial.tooltip",
            () -> OresConfig.requireRegisteredMaterial,
            value -> OresConfig.requireRegisteredMaterial = value,
            true);
        builder.bool(
            general,
            "config.retromcrenewed.ores.strictOreGenSuppression",
            "config.retromcrenewed.ores.strictOreGenSuppression.tooltip",
            () -> OresConfig.strictOreGenSuppression,
            value -> OresConfig.strictOreGenSuppression = value,
            true);
        builder.enumCycle(
            general,
            "config.retromcrenewed.ores.genMode",
            "config.retromcrenewed.ores.genMode.tooltip",
            () -> OresConfig.genMode,
            value -> OresConfig.genMode = value,
            OreGenMode.REPLACE,
            new OreGenMode[] { OreGenMode.VANILLA, OreGenMode.REPLACE, OreGenMode.CUSTOM, OreGenMode.DISABLED });
        builder.bool(
            general,
            "config.retromcrenewed.ores.rawOreForAll",
            "config.retromcrenewed.ores.rawOreForAll.tooltip",
            () -> OresConfig.rawOreForAll,
            value -> OresConfig.rawOreForAll = value,
            false);
        builder.bool(
            general,
            "config.retromcrenewed.ores.generateRawBlocks",
            "config.retromcrenewed.ores.generateRawBlocks.tooltip",
            () -> OresConfig.generateRawBlocks,
            value -> OresConfig.generateRawBlocks = value,
            true);
        builder.enumCycle(
            general,
            "config.retromcrenewed.ores.veinType",
            "config.retromcrenewed.ores.veinType.tooltip",
            () -> OresConfig.veinType,
            value -> OresConfig.veinType = value,
            VeinType.VANILLA,
            VeinType.values());
        builder.integer(
            general,
            "config.retromcrenewed.ores.gregVeinSpacing",
            "config.retromcrenewed.ores.gregVeinSpacing.tooltip",
            () -> OresConfig.gregVeinSpacing,
            value -> OresConfig.gregVeinSpacing = clamp(value, 1, 32),
            3,
            1,
            32);
        builder.integer(
            general,
            "config.retromcrenewed.ores.gregVeinChance",
            "config.retromcrenewed.ores.gregVeinChance.tooltip",
            () -> OresConfig.gregVeinChance,
            value -> OresConfig.gregVeinChance = clamp(value, 1, 100),
            100,
            1,
            100);
        builder.bool(
            general,
            "config.retromcrenewed.ores.debugLogging",
            "config.retromcrenewed.ores.debugLogging.tooltip",
            () -> OresConfig.debugLogging,
            value -> OresConfig.debugLogging = value,
            false);

        // One field per rock: the whole list is longer than a text field can hold.
        MbConfigCategory rocks = builder
            .category("rocks", "config.retromcrenewed.ores.category.rocks", UiIcons.DIAMOND_ORE);
        for (int i = 0; i < HostRock.MAX_ROCKS; i++) {
            final int index = i;
            builder.string(
                rocks,
                "config.retromcrenewed.ores.hostRock." + (i + 1),
                "config.retromcrenewed.ores.hostRock.tooltip",
                () -> rock(OresConfig.hostRocks, index),
                value -> setRock(index, value),
                rock(OresConfig.defaultHostRocks(), index));
        }

        MbConfigCategory ores = builder
            .category("ores", "config.retromcrenewed.ores.category.ores", UiIcons.DIAMOND_ORE);
        for (Ore ore : Ores.oreStorage) {
            buildOre(builder, ores, ore);
        }

        MbConfigCategory integration = builder
            .category("integration", "config.retromcrenewed.ores.category.integration", UiIcons.HOPPER);
        builder.bool(
            integration,
            "config.retromcrenewed.ores.techModIntegration",
            "config.retromcrenewed.ores.techModIntegration.tooltip",
            () -> OresConfig.techModIntegration,
            value -> OresConfig.techModIntegration = value,
            true);
        builder.integer(
            integration,
            "config.retromcrenewed.ores.machineOutputMultiplier",
            "config.retromcrenewed.ores.machineOutputMultiplier.tooltip",
            () -> OresConfig.machineOutputMultiplier,
            value -> OresConfig.machineOutputMultiplier = clamp(value, 1, 64),
            2,
            1,
            64);
        builder.bool(
            integration,
            "config.retromcrenewed.ores.tinkersIntegration",
            "config.retromcrenewed.ores.tinkersIntegration.tooltip",
            () -> OresConfig.tinkersIntegration,
            value -> OresConfig.tinkersIntegration = value,
            true);
        builder.bool(
            integration,
            "config.retromcrenewed.ores.thaumcraftIntegration",
            "config.retromcrenewed.ores.thaumcraftIntegration.tooltip",
            () -> OresConfig.thaumcraftIntegration,
            value -> OresConfig.thaumcraftIntegration = value,
            true);
        builder.bool(
            integration,
            "config.retromcrenewed.ores.oreDictTooltips",
            "config.retromcrenewed.ores.oreDictTooltips.tooltip",
            () -> OresConfig.oreDictTooltips,
            value -> OresConfig.oreDictTooltips = value,
            false);

        builder.onSave(() -> {
            OresConfig.save();
            OreSprites.reloadIfChanged();
        });
    }

    private void buildOre(MbConfigScreenBuilder builder, MbConfigCategory parent, final Ore ore) {
        Ore.Defaults defaults = ore.defaults;
        String slug = ore.name.toLowerCase(Locale.ROOT);
        MbConfigCategory category = builder
            .category(parent, "ore." + slug, "tile.retromcrenewed.ore." + slug + ".name");

        builder.bool(
            category,
            "config.retromcrenewed.ores.ore.enableRawOre",
            "config.retromcrenewed.ores.ore.enableRawOre.tooltip",
            () -> ore.enableRawOre,
            value -> ore.enableRawOre = value,
            defaults == null ? ore.enableRawOre : defaults.enableRawOre);
        builder.enumCycle(
            category,
            "config.retromcrenewed.ores.ore.genMode",
            "config.retromcrenewed.ores.ore.genMode.tooltip",
            () -> ore.genMode,
            value -> ore.genMode = value,
            defaults == null ? ore.genMode : defaults.genMode,
            OreGenMode.values());
        builder.bool(
            category,
            "config.retromcrenewed.ores.ore.dropFinishedItem",
            "config.retromcrenewed.ores.ore.dropFinishedItem.tooltip",
            () -> ore.dropFinishedItem,
            value -> ore.dropFinishedItem = value,
            defaults == null ? ore.dropFinishedItem : defaults.dropFinishedItem);
        builder.bool(
            category,
            "config.retromcrenewed.ores.ore.rawBlock",
            "config.retromcrenewed.ores.ore.rawBlock.tooltip",
            () -> ore.enableRawBlock,
            value -> ore.enableRawBlock = value,
            true);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.texturePattern",
            "config.retromcrenewed.ores.ore.texturePattern.tooltip",
            () -> ore.texturePattern,
            value -> ore.texturePattern = clamp(value, 1, OreLooks.PATTERN_COUNT),
            defaults == null ? ore.texturePattern : defaults.texturePattern,
            1,
            OreLooks.PATTERN_COUNT);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.rawTexturePattern",
            "config.retromcrenewed.ores.ore.rawTexturePattern.tooltip",
            () -> ore.rawTexturePattern,
            value -> ore.rawTexturePattern = clamp(value, 1, OreLooks.RAW_PATTERN_COUNT),
            defaults == null ? ore.rawTexturePattern : defaults.rawTexturePattern,
            1,
            OreLooks.RAW_PATTERN_COUNT);
        builder.string(
            category,
            "config.retromcrenewed.ores.ore.textureColor",
            "config.retromcrenewed.ores.ore.textureColor.tooltip",
            () -> OresConfig.formatColor(ore.textureColor),
            value -> {
                int color = OresConfig.parseColor(value);
                if (color >= 0) ore.textureColor = color;
            },
            OresConfig.formatColor(defaults == null ? ore.textureColor : defaults.textureColor));
        builder.enumCycle(
            category,
            "config.retromcrenewed.ores.ore.textureAnimation",
            "config.retromcrenewed.ores.ore.textureAnimation.tooltip",
            () -> ore.textureAnimation,
            value -> ore.textureAnimation = value,
            defaults == null ? ore.textureAnimation : defaults.textureAnimation,
            PatternAnimation.values());
        builder.enumCycle(
            category,
            "config.retromcrenewed.ores.ore.veinType",
            "config.retromcrenewed.ores.ore.veinType.tooltip",
            () -> ore.veinType,
            value -> ore.veinType = value,
            defaults == null ? ore.veinType : defaults.veinType,
            OreVeinType.values());
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.gregVeinWeight",
            "config.retromcrenewed.ores.ore.gregVeinWeight.tooltip",
            () -> ore.gregVeinWeight,
            value -> ore.gregVeinWeight = clamp(value, 0, 1000),
            defaults == null ? ore.gregVeinWeight : defaults.gregVeinWeight,
            0,
            1000);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.gregVeinSize",
            "config.retromcrenewed.ores.ore.gregVeinSize.tooltip",
            () -> ore.gregVeinSize,
            value -> ore.gregVeinSize = clamp(value, 1, 64),
            defaults == null ? ore.gregVeinSize : defaults.gregVeinSize,
            1,
            64);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.gregVeinDensity",
            "config.retromcrenewed.ores.ore.gregVeinDensity.tooltip",
            () -> ore.gregVeinDensity,
            value -> ore.gregVeinDensity = clamp(value, 1, 32),
            defaults == null ? ore.gregVeinDensity : defaults.gregVeinDensity,
            1,
            32);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.gregMinY",
            "config.retromcrenewed.ores.ore.gregMinY.tooltip",
            () -> ore.gregMinY,
            value -> {
                ore.gregMinY = clamp(value, -1, 255);
                if (ore.gregMaxY >= 0 && ore.gregMaxY < ore.gregMinY) ore.gregMaxY = ore.gregMinY;
            },
            defaults == null ? ore.gregMinY : defaults.gregMinY,
            -1,
            255);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.gregMaxY",
            "config.retromcrenewed.ores.ore.gregMaxY.tooltip",
            () -> ore.gregMaxY,
            value -> {
                int height = clamp(value, -1, 255);
                ore.gregMaxY = height >= 0 && height < ore.gregMinY ? ore.gregMinY : height;
            },
            defaults == null ? ore.gregMaxY : defaults.gregMaxY,
            -1,
            255);
        builder.bool(
            category,
            "config.retromcrenewed.ores.ore.enableFortune",
            "config.retromcrenewed.ores.ore.enableFortune.tooltip",
            () -> ore.enableFortune,
            value -> ore.enableFortune = value,
            defaults == null ? ore.enableFortune : defaults.enableFortune);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.maxDropWithFortune",
            "config.retromcrenewed.ores.ore.maxDropWithFortune.tooltip",
            () -> ore.maxDropWithFortune,
            value -> ore.maxDropWithFortune = clamp(value, 0, 4096),
            defaults == null ? ore.maxDropWithFortune : defaults.maxDropWithFortune,
            0,
            4096);
        builder.bool(
            category,
            "config.retromcrenewed.ores.ore.enableXpDrop",
            "config.retromcrenewed.ores.ore.enableXpDrop.tooltip",
            () -> ore.enableXpDrop,
            value -> ore.enableXpDrop = value,
            defaults == null ? ore.enableXpDrop : defaults.enableXpDrop);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.xpDropMin",
            "config.retromcrenewed.ores.ore.xpDropMin.tooltip",
            () -> ore.xpDropMin,
            value -> {
                ore.xpDropMin = clamp(value, 0, 255);
                if (ore.xpDropMax < ore.xpDropMin) ore.xpDropMax = ore.xpDropMin;
            },
            defaults == null ? ore.xpDropMin : defaults.xpDropMin,
            0,
            255);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.xpDropMax",
            "config.retromcrenewed.ores.ore.xpDropMax.tooltip",
            () -> ore.xpDropMax,
            value -> ore.xpDropMax = Math.max(ore.xpDropMin, clamp(value, 0, 255)),
            defaults == null ? ore.xpDropMax : defaults.xpDropMax,
            0,
            255);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.baseDrop",
            "config.retromcrenewed.ores.ore.baseDrop.tooltip",
            () -> ore.dropCount,
            value -> {
                ore.dropCount = clamp(value, 0, 64);
                if (ore.dropCountMax < ore.dropCount) ore.dropCountMax = ore.dropCount;
            },
            defaults == null ? ore.dropCount : defaults.dropCount,
            0,
            64);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.baseDropMax",
            "config.retromcrenewed.ores.ore.baseDropMax.tooltip",
            () -> ore.dropCountMax,
            value -> ore.dropCountMax = Math.max(ore.dropCount, clamp(value, 0, 64)),
            defaults == null ? ore.dropCountMax : defaults.dropCountMax,
            0,
            64);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.smeltCount",
            "config.retromcrenewed.ores.ore.smeltCount.tooltip",
            () -> ore.smeltCount,
            value -> ore.smeltCount = clamp(value, 1, 64),
            defaults == null ? ore.smeltCount : defaults.smeltCount,
            1,
            64);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.minY",
            "config.retromcrenewed.ores.ore.minY.tooltip",
            () -> ore.minY,
            value -> {
                ore.minY = clamp(value, 0, 255);
                if (ore.maxY < ore.minY) ore.maxY = ore.minY;
            },
            defaults == null ? ore.minY : defaults.minY,
            0,
            255);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.maxY",
            "config.retromcrenewed.ores.ore.maxY.tooltip",
            () -> ore.maxY,
            value -> ore.maxY = Math.max(ore.minY, clamp(value, 0, 255)),
            defaults == null ? ore.maxY : defaults.maxY,
            0,
            255);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.veinSize",
            "config.retromcrenewed.ores.ore.veinSize.tooltip",
            () -> ore.veinSize,
            value -> ore.veinSize = clamp(value, 1, 64),
            defaults == null ? ore.veinSize : defaults.veinSize,
            1,
            64);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.veinsPerChunk",
            "config.retromcrenewed.ores.ore.veinsPerChunk.tooltip",
            () -> ore.veinsPerChunk,
            value -> ore.veinsPerChunk = clamp(value, 0, 64),
            defaults == null ? ore.veinsPerChunk : defaults.veinsPerChunk,
            0,
            64);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.veinChance",
            "config.retromcrenewed.ores.ore.veinChance.tooltip",
            () -> ore.veinChance,
            value -> ore.veinChance = clamp(value, 1, 100),
            defaults == null ? ore.veinChance : defaults.veinChance,
            1,
            100);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.harvestLevel",
            "config.retromcrenewed.ores.ore.harvestLevel.tooltip",
            () -> ore.harvestLevel,
            value -> ore.harvestLevel = clamp(value, 0, 3),
            defaults == null ? ore.harvestLevel : defaults.harvestLevel,
            0,
            3);
        builder.bool(
            category,
            "config.retromcrenewed.ores.ore.spawnOverworld",
            "config.retromcrenewed.ores.ore.spawnOverworld.tooltip",
            () -> ore.spawnOverworld,
            value -> ore.spawnOverworld = value,
            defaults == null ? ore.spawnOverworld : defaults.spawnOverworld);
        builder.bool(
            category,
            "config.retromcrenewed.ores.ore.spawnNether",
            "config.retromcrenewed.ores.ore.spawnNether.tooltip",
            () -> ore.spawnNether,
            value -> ore.spawnNether = value,
            defaults == null ? ore.spawnNether : defaults.spawnNether);
        builder.bool(
            category,
            "config.retromcrenewed.ores.ore.spawnEnd",
            "config.retromcrenewed.ores.ore.spawnEnd.tooltip",
            () -> ore.spawnEnd,
            value -> ore.spawnEnd = value,
            defaults == null ? ore.spawnEnd : defaults.spawnEnd);
        builder.string(
            category,
            "config.retromcrenewed.ores.ore.dimensionIds",
            "config.retromcrenewed.ores.ore.dimensionIds.tooltip",
            () -> joinInts(ore.dimensionIds),
            value -> ore.dimensionIds = parseInts(value),
            defaults == null ? joinInts(ore.dimensionIds) : joinInts(defaults.dimensionIds));
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.netherMinY",
            "config.retromcrenewed.ores.ore.netherMinY.tooltip",
            () -> ore.netherMinY,
            value -> {
                ore.netherMinY = clamp(value, -1, 255);
                if (ore.netherMinY >= 0 && ore.netherMaxY >= 0 && ore.netherMaxY < ore.netherMinY) {
                    ore.netherMaxY = ore.netherMinY;
                }
            },
            defaults == null ? ore.netherMinY : defaults.netherMinY,
            -1,
            255);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.netherMaxY",
            "config.retromcrenewed.ores.ore.netherMaxY.tooltip",
            () -> ore.netherMaxY,
            value -> {
                int height = clamp(value, -1, 255);
                ore.netherMaxY = height >= 0 && height < ore.netherMinY ? ore.netherMinY : height;
            },
            defaults == null ? ore.netherMaxY : defaults.netherMaxY,
            -1,
            255);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.endMinY",
            "config.retromcrenewed.ores.ore.endMinY.tooltip",
            () -> ore.endMinY,
            value -> {
                ore.endMinY = clamp(value, -1, 255);
                if (ore.endMinY >= 0 && ore.endMaxY >= 0 && ore.endMaxY < ore.endMinY) {
                    ore.endMaxY = ore.endMinY;
                }
            },
            defaults == null ? ore.endMinY : defaults.endMinY,
            -1,
            255);
        builder.integer(
            category,
            "config.retromcrenewed.ores.ore.endMaxY",
            "config.retromcrenewed.ores.ore.endMaxY.tooltip",
            () -> ore.endMaxY,
            value -> {
                int height = clamp(value, -1, 255);
                ore.endMaxY = height >= 0 && height < ore.endMinY ? ore.endMinY : height;
            },
            defaults == null ? ore.endMaxY : defaults.endMaxY,
            -1,
            255);
        builder.string(
            category,
            "config.retromcrenewed.ores.ore.biomes",
            "config.retromcrenewed.ores.ore.biomes.tooltip",
            () -> joinRules(ore.biomeRules),
            value -> {
                ore.biomeRules = splitRules(value);
                ore.biomes = BiomeFilter.parse(ore.name, ore.biomeRules);
            },
            defaults == null ? joinRules(ore.biomeRules) : joinRules(defaults.biomeRules));
        // Edited per ore: the whole ForeignOreBlocks list is longer than a text field can hold.
        builder.string(
            category,
            "config.retromcrenewed.ores.ore.foreignOreBlocks",
            "config.retromcrenewed.ores.ore.foreignOreBlocks.tooltip",
            () -> joinRules(ore.foreignBlockIds.toArray(new String[0])),
            value -> ore.foreignBlockIds = new ArrayList<String>(Arrays.asList(splitRules(value))),
            defaults == null ? "" : joinRules(defaults.foreignBlockIds));
    }

    private static String rock(String[] rocks, int index) {
        return index < rocks.length && !OresConfig.NO_ROCK.equals(rocks[index]) ? rocks[index] : "";
    }

    private static void setRock(int index, String value) {
        // OresConfig.save() trims the unused numbers at the end again.
        String[] rocks = Arrays.copyOf(OresConfig.hostRocks, Math.max(OresConfig.hostRocks.length, index + 1));
        rocks[index] = value;
        OresConfig.hostRocks = rocks;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static String joinInts(int[] values) {
        if (values == null || values.length == 0) return "";
        StringBuilder text = new StringBuilder();
        for (int value : values) {
            if (text.length() > 0) text.append(", ");
            text.append(value);
        }
        return text.toString();
    }

    private static int[] parseInts(String text) {
        if (text == null || text.trim()
            .isEmpty()) {
            return new int[0];
        }

        String[] parts = text.split("[,\\s]+");
        List<Integer> values = new ArrayList<Integer>();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            try {
                values.add(Integer.parseInt(part));
            } catch (NumberFormatException ignored) {
                // A typo must not discard the correctly typed ids around it.
            }
        }

        int[] result = new int[values.size()];
        for (int i = 0; i < values.size(); i++) result[i] = values.get(i);
        return result;
    }

    private static String joinRules(String[] rules) {
        if (rules == null || rules.length == 0) return "";
        StringBuilder text = new StringBuilder();
        for (String rule : rules) {
            if (rule == null || rule.trim()
                .isEmpty()) continue;
            if (text.length() > 0) text.append("; ");
            text.append(rule.trim());
        }
        return text.toString();
    }

    private static String[] splitRules(String text) {
        if (text == null || text.trim()
            .isEmpty()) {
            return new String[0];
        }

        String[] parts = text.split(";");
        List<String> rules = new ArrayList<String>();
        for (String part : parts) {
            String rule = part.trim();
            if (!rule.isEmpty()) rules.add(rule);
        }
        return rules.toArray(new String[0]);
    }
}
