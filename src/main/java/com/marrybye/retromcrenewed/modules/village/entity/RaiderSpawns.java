package com.marrybye.retromcrenewed.modules.village.entity;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.api.info.MobSpawn;
import com.marrybye.retromcrenewed.api.info.MobSpawns;
import com.marrybye.retromcrenewed.api.village.VillagerBiomeType;
import com.marrybye.retromcrenewed.modules.village.VillageConfig;

/** Where raiders and wandering traders come from, for those who show it. */
public final class RaiderSpawns {

    private RaiderSpawns() {}

    public static void describe() {
        for (VillagerBiomeType style : VillagerBiomeType.values()) {
            BooleanSupplier isWorn = () -> style == VillagerBiomeType.PLAINS || VillageConfig.enableRaiderStyles;
            add(
                EntityPillager.class,
                style,
                "outpost",
                1,
                1,
                () -> isWorn.getAsBoolean() && VillageConfig.enableOutposts);
            add(
                EntityPillager.class,
                style,
                "patrol",
                2,
                5,
                () -> isWorn.getAsBoolean() && VillageConfig.enablePatrols);
            add(
                EntityVindicator.class,
                style,
                "mansion",
                1,
                1,
                () -> isWorn.getAsBoolean() && VillageConfig.enableMansions);
            add(
                EntityEvoker.class,
                style,
                "mansion",
                1,
                1,
                () -> isWorn.getAsBoolean() && VillageConfig.enableMansions);
            BooleanSupplier isRaid = () -> isWorn.getAsBoolean() && VillageConfig.enableRaids;
            add(EntityPillager.class, style, "raid", 1, 5, isRaid);
            add(EntityVindicator.class, style, "raid", 1, 5, isRaid);
            add(EntityEvoker.class, style, "raid", 1, 2, isRaid);
            add(EntityRavager.class, style, "raid", 1, 2, isRaid);
        }
        MobSpawns.add(
            MobSpawn.of(EntityWitch.class)
                .group(1, 3)
                .place("spawn.retromcrenewed.raid")
                .onlyIf(() -> VillageConfig.enableRaids));
        MobSpawns.add(
            MobSpawn.of(EntityVex.class)
                .group(3, 3)
                .place("spawn.retromcrenewed.evoker"));
        MobSpawns.add(
            MobSpawn.of(EntityWanderingTrader.class)
                .place("spawn.retromcrenewed.wandering")
                .onlyIf(() -> VillageConfig.enableWanderingTraders));
    }

    private static void add(Class<? extends EntityRaider> raider, VillagerBiomeType style, String place, int min,
        int max, BooleanSupplier isEnabled) {
        Predicate<BiomeGenBase> biomes = biome -> !VillageConfig.enableRaiderStyles || RaiderStyle.of(biome) == style;
        MobSpawns.add(
            MobSpawn.of(VillageEntities.getKind(raider, style))
                .biomes(biomes)
                .group(min, max)
                .place("spawn.retromcrenewed." + place)
                .onlyIf(isEnabled));
    }
}
