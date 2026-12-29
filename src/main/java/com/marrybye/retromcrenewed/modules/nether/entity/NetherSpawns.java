package com.marrybye.retromcrenewed.modules.nether.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.api.info.MobSpawn;
import com.marrybye.retromcrenewed.api.info.MobSpawns;
import com.marrybye.retromcrenewed.common.spawn.SpawnRules;

/** Where the mobs of the Nether live besides the lists of the biomes. */
public final class NetherSpawns {

    private static final int NETHER = -1;

    private NetherSpawns() {}

    /** Strider.checkStriderSpawnRules: anywhere in lava that has air above it. */
    public static void init() {
        MobSpawns.setPlace(EntityStrider.class, "spawn.retromcrenewed.lava");
        SpawnRules.add(EntityStrider.class, SpawnRules.Place.LAVA, (world, x, y, z, random) -> {
            do y++; while (isLava(world, x, y, z));
            return world.isAirBlock(x, y, z);
        });
    }

    private static boolean isLava(World world, int x, int y, int z) {
        return world.getBlock(x, y, z)
            .getMaterial() == Material.lava;
    }

    public static void describe() {
        inBastion(EntityPiglin.class);
        inBastion(EntityPiglinBrute.class);
        inBastion(EntityHoglin.class);
        MobSpawns.add(
            MobSpawn.of(EntityZoglin.class)
                .place("spawn.retromcrenewed.hoglin_outside"));
        MobSpawns.add(
            MobSpawn.of(EntityHappyGhast.class)
                .place("spawn.retromcrenewed.dried_ghast"));
    }

    private static void inBastion(Class<? extends EntityLiving> mob) {
        MobSpawns.add(
            MobSpawn.of(mob)
                .dimension(NETHER)
                .place("spawn.retromcrenewed.bastion"));
    }
}
