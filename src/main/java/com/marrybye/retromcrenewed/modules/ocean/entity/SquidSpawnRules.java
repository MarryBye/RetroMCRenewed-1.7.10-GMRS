package com.marrybye.retromcrenewed.modules.ocean.entity;

import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;

import com.marrybye.retromcrenewed.common.spawn.NaturalSpawner;
import com.marrybye.retromcrenewed.modules.ocean.OceanConfig;
import com.marrybye.retromcrenewed.modules.ocean.world.AquaBiomes;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * 26.4 natural spawn places of squid: only oceans and rivers, at most 13 blocks below sea level. Mob spawner blocks and
 * spawn eggs are not affected.
 */
public final class SquidSpawnRules {

    @SubscribeEvent
    public void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
        if (NaturalSpawner.isRunning() && OceanConfig.modernSquidSpawning
            && event.getResult() == Event.Result.DEFAULT
            && event.entityLiving.getClass() == EntitySquid.class
            && !isSquidWater(event.world, event.x, event.y, event.z)) {
            event.setResult(Event.Result.DENY);
        }
    }

    /** 26.4 {@code WaterAnimal.checkSurfaceWaterAnimalSpawnRules} and the biomes that list squid. */
    private static boolean isSquidWater(World world, float posX, float posY, float posZ) {
        if (world.provider.dimensionId != 0) return true;
        int x = MathHelper.floor_float(posX);
        int y = MathHelper.floor_float(posY);
        int z = MathHelper.floor_float(posZ);
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        if (!AquaBiomes.isOpenWater(biome)) return false;
        return OceanSpawns.isSurfaceWater(world, x, y, z);
    }
}
