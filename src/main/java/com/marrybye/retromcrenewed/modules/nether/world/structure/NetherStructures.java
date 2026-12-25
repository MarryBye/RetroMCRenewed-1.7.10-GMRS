package com.marrybye.retromcrenewed.modules.nether.world.structure;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;

import com.marrybye.retromcrenewed.common.world.StructurePlaces;
import com.marrybye.retromcrenewed.modules.nether.NetherConfig;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Builds the structures of this module before trees and ores, as 26.4 does. */
public final class NetherStructures {

    static final int NETHER = -1;
    private static final int OVERWORLD = 0;

    private final Map<World, MapGenBastion> bastions = new WeakHashMap<>();

    private NetherStructures() {}

    public static void init() {
        MapGenStructureIO.registerStructure(MapGenBastion.Start.class, MapGenBastion.NAME);
        MapGenStructureIO.func_143031_a(BastionPiece.class, MapGenBastion.NAME + "Piece");
        MinecraftForge.EVENT_BUS.register(new NetherStructures());
        StructurePlaces.add("bastion_remnant", NETHER, NetherComplexes::isBastion);
        StructurePlaces.add("nether_fossil", NETHER, NetherFossils::isAt);
        for (RuinedPortals.Kind kind : RuinedPortals.Kind.values())
            StructurePlaces.add(kind.id, kind == RuinedPortals.Kind.NETHER ? NETHER : OVERWORLD, kind::isAt);
    }

    @SubscribeEvent
    public void onPopulate(PopulateChunkEvent.Pre event) {
        World world = event.world;
        int dimension = world.provider.dimensionId;
        if (world.isRemote || dimension != NETHER && dimension != OVERWORLD
            || !world.getWorldInfo()
                .isMapFeaturesEnabled())
            return;
        // The other dimensions of a flat world are the usual ones.
        if (dimension == OVERWORLD && world.getWorldInfo()
            .getTerrainType() == WorldType.FLAT) return;
        if (dimension == NETHER) {
            if (NetherConfig.generateBastions) this.bastions.computeIfAbsent(world, MapGenBastion::new)
                .generate(event.rand, event.chunkX, event.chunkZ);
            if (NetherConfig.generateFossils) NetherFossils.generate(world, event.rand, event.chunkX, event.chunkZ);
        }
        if (NetherConfig.generateRuinedPortals) RuinedPortals.generate(world, event.rand, event.chunkX, event.chunkZ);
    }
}
