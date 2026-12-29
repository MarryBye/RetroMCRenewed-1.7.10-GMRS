package com.marrybye.retromcrenewed.common.spawn;

import java.util.function.Consumer;

import net.minecraft.entity.EntityLiving;
import net.minecraft.world.biome.BiomeGenBase;

/** An entry for one kind of a mob that has several kinds in one class. */
public final class PreparedSpawn extends BiomeGenBase.SpawnListEntry {

    private final Consumer<EntityLiving> preparation;

    public PreparedSpawn(Class<? extends EntityLiving> mob, int weight, int min, int max,
        Consumer<EntityLiving> preparation) {
        super(mob, weight, min, max);
        this.preparation = preparation;
    }

    void prepare(EntityLiving mob) {
        this.preparation.accept(mob);
    }
}
