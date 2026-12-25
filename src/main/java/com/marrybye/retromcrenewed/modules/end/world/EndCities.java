package com.marrybye.retromcrenewed.modules.end.world;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.world.World;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;

import com.marrybye.retromcrenewed.common.world.StructurePlaces;
import com.marrybye.retromcrenewed.modules.end.EndConfig;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Builds the End cities before plants grow, as 26.4 does. */
public final class EndCities {

    private static final int END = 1;
    private static final Map<World, MapGenEndCity> CITIES = new WeakHashMap<>();

    private EndCities() {}

    public static void init() {
        MapGenStructureIO.registerStructure(MapGenEndCity.Start.class, MapGenEndCity.NAME);
        MapGenStructureIO.func_143031_a(EndCityPiece.class, MapGenEndCity.NAME + "Piece");
        MinecraftForge.EVENT_BUS.register(new EndCities());
        StructurePlaces.add("end_city", END, EndCities::isAt);
    }

    private static boolean isEnabled(World world) {
        return EndConfig.generateCities && world.getWorldChunkManager() instanceof EndBiomeSource
            && world.getWorldInfo()
                .isMapFeaturesEnabled();
    }

    private static MapGenEndCity get(World world) {
        return CITIES.computeIfAbsent(world, MapGenEndCity::new);
    }

    private static boolean isAt(World world, int chunkX, int chunkZ) {
        return isEnabled(world) && get(world).isAt(chunkX, chunkZ);
    }

    @SubscribeEvent
    public void onPopulate(PopulateChunkEvent.Pre event) {
        if (!event.world.isRemote && isEnabled(event.world))
            get(event.world).generate(event.rand, event.chunkX, event.chunkZ);
    }
}
