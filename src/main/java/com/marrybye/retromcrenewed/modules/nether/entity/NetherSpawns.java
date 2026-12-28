package com.marrybye.retromcrenewed.modules.nether.entity;

import net.minecraft.entity.EntityLiving;

import com.marrybye.retromcrenewed.api.info.MobSpawn;
import com.marrybye.retromcrenewed.api.info.MobSpawns;

/** Where the mobs of the Nether live besides the lists of the biomes. */
public final class NetherSpawns {

    private static final int NETHER = -1;

    private NetherSpawns() {}

    public static void describe() {
        MobSpawns.add(
            MobSpawn.of(EntityStrider.class)
                .dimension(NETHER)
                .group(1, 2)
                .place("spawn.retromcrenewed.lava"));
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
