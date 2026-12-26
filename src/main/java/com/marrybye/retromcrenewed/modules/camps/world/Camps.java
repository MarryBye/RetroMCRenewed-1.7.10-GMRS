package com.marrybye.retromcrenewed.modules.camps.world;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Builds the camps before trees and ores, as 26.4 does. */
public final class Camps {

    private final Map<World, MapGenCamp> generators = new WeakHashMap<>();

    public static void init() {
        MapGenStructureIO.registerStructure(MapGenCamp.Start.class, MapGenCamp.NAME);
        MapGenStructureIO.func_143031_a(CampPiece.class, MapGenCamp.NAME + "Piece");
        CampBiome.register();
    }

    @SubscribeEvent
    public void onPopulate(PopulateChunkEvent.Pre event) {
        World world = event.world;
        if (world.isRemote || world.provider.dimensionId != 0
            || !world.getWorldInfo()
                .isMapFeaturesEnabled()
            || world.getWorldInfo()
                .getTerrainType() == WorldType.FLAT)
            return;
        this.generators.computeIfAbsent(world, MapGenCamp::new)
            .generate(event.rand, event.chunkX, event.chunkZ);
    }
}
