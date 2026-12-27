package com.marrybye.retromcrenewed.common.world;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.WeakHashMap;

import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.MapGenBase;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.StructureStart;

import org.apache.logging.log4j.LogManager;

import com.marrybye.retromcrenewed.common.registry.IdTable;
import com.marrybye.retromcrenewed.common.registry.Ids;
import com.marrybye.retromcrenewed.mixins.early.common.MapGenBaseAccessor;
import com.marrybye.retromcrenewed.mixins.early.common.MapGenStructureAccessor;

/** Finds structures for /locate, also those of mods that use the structure classes of 1.7.10. */
public final class Structures {

    /** In chunks. 26.4 looks through 100 regions, whose size depends on the structure. */
    private static final int RADIUS = 1024;

    private static final String[] IDS = { "Village", "village", "Stronghold", "stronghold", "Mineshaft", "mineshaft",
        "Fortress", "fortress", "VTB_Mansion", "mansion", "VTB_Outpost", "pillager_outpost", "RMC_Bastion",
        "bastion_remnant" };
    /** One generator of 1.7.10 makes all of these. The class of the first piece tells which one it is. */
    private static final String[] TEMPLES = { "DesertPyramid", "desert_pyramid", "JunglePyramid", "jungle_pyramid",
        "SwampHut", "swamp_hut" };

    private static final Map<World, Set<MapGenStructure>> GENERATORS = new WeakHashMap<>();

    private Structures() {}

    public static synchronized void remember(World world, MapGenStructure structure) {
        if (world != null && !world.isRemote)
            GENERATORS.computeIfAbsent(world, key -> Collections.newSetFromMap(new WeakHashMap<>()))
                .add(structure);
    }

    /** In a world that is already generated, the generators are not asked before the player goes somewhere new. */
    private static void discover(World world) {
        if (!(world instanceof WorldServer server) || server.theChunkProviderServer == null) return;
        Object provider = server.theChunkProviderServer.currentChunkProvider;
        for (Class<?> type = provider.getClass(); type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !MapGenBase.class.isAssignableFrom(field.getType()))
                    continue;
                try {
                    field.setAccessible(true);
                    if (!(field.get(provider) instanceof MapGenStructure structure)) continue;
                    MapGenBaseAccessor access = (MapGenBaseAccessor) structure;
                    if (access.common$getWorld() == null) access.common$setWorld(world);
                    remember(world, structure);
                } catch (ReflectiveOperationException e) {
                    LogManager.getLogger("RetroMC Renewed")
                        .warn("Cannot read the structures of {}", type, e);
                }
            }
        }
    }

    private static synchronized List<MapGenStructure> generators(World world) {
        discover(world);
        return new ArrayList<>(GENERATORS.getOrDefault(world, Collections.emptySet()));
    }

    private static List<String> idsOf(MapGenStructure structure) {
        String name = structure.func_143025_a();
        List<String> ids = new ArrayList<>();
        // Every biome has a camp of its own, and their places are known by name.
        if (name.equals("RMC_Camp")) return ids;
        if (name.equals("Temple")) {
            for (int i = 1; i < TEMPLES.length; i += 2) ids.add("minecraft:" + TEMPLES[i]);
            return ids;
        }
        for (int i = 0; i < IDS.length; i += 2) if (IDS[i].equals(name)) ids.add("minecraft:" + IDS[i + 1]);
        if (ids.isEmpty()) ids.add(Ids.withNamespace(IdTable.snakeCase(name)));
        return ids;
    }

    public static Set<String> ids(World world) {
        Set<String> ids = new TreeSet<>();
        for (MapGenStructure structure : generators(world)) ids.addAll(idsOf(structure));
        for (String id : StructurePlaces.in(world.provider.dimensionId)
            .keySet()) ids.add(Ids.withNamespace(id));
        return ids;
    }

    /** Returns the chunk of the nearest one, or null. */
    public static ChunkCoordIntPair find(World world, String id, int chunkX, int chunkZ) {
        return find(world, Collections.singletonList(id), chunkX, chunkZ, 0);
    }

    /**
     * Returns the chunk of the nearest one of several kinds, or null.
     *
     * @param minDistance in chunks; nearer ones are left out
     */
    public static ChunkCoordIntPair find(World world, List<String> ids, int chunkX, int chunkZ, int minDistance) {
        List<StructurePlaces.Place> places = new ArrayList<>();
        for (String id : ids) places.addAll(placesOf(world, id));
        if (places.isEmpty()) return null;
        ChunkCoordIntPair best = null;
        long bestDistance = Long.MAX_VALUE;
        // Squares around the start. A corner is farther away than the next squares, so those are looked at as well.
        for (int ring = minDistance; ring <= RADIUS && (long) ring * ring < bestDistance; ring++) {
            for (int dx = -ring; dx <= ring; dx++) {
                int step = Math.abs(dx) == ring || ring == 0 ? 1 : 2 * ring;
                for (int dz = -ring; dz <= ring; dz += step) {
                    long distance = (long) dx * dx + (long) dz * dz;
                    if (distance >= bestDistance) continue;
                    for (StructurePlaces.Place place : places) if (place.isAt(world, chunkX + dx, chunkZ + dz)) {
                        best = new ChunkCoordIntPair(chunkX + dx, chunkZ + dz);
                        bestDistance = distance;
                        break;
                    }
                }
            }
        }
        return best;
    }

    private static List<StructurePlaces.Place> placesOf(World world, String id) {
        List<StructurePlaces.Place> places = new ArrayList<>();
        StructurePlaces.in(world.provider.dimensionId)
            .forEach(
                (name, place) -> {
                    if (Ids.withNamespace(name)
                        .equals(id)) places.add(place);
                });
        // Our own generators have told their places already.
        if (places.isEmpty()) for (MapGenStructure structure : generators(world))
            if (idsOf(structure).contains(id)) places.add(placeOf(world, structure, id));
        return places;
    }

    /** Asks in the same way as MapGenBase does while it generates, with the same random numbers. */
    private static StructurePlaces.Place placeOf(World world, MapGenStructure structure, String id) {
        Random random = ((MapGenBaseAccessor) structure).common$getRandom();
        MapGenStructureAccessor access = (MapGenStructureAccessor) structure;
        random.setSeed(world.getSeed());
        long factorX = random.nextLong();
        long factorZ = random.nextLong();
        String name = structure.func_143025_a();
        boolean temple = name.equals("Temple");
        boolean village = name.equals("Village");
        return (unused, chunkX, chunkZ) -> {
            random.setSeed(chunkX * factorX ^ chunkZ * factorZ ^ world.getSeed());
            random.nextInt();
            if (!access.common$isAt(chunkX, chunkZ)) return false;
            if (!temple && !village) return true;
            StructureStart start = access.common$createStart(chunkX, chunkZ);
            // Villages with too few houses are not built.
            if (village) return start.isSizeableStructure();
            if (start.getComponents()
                .isEmpty()) return false;
            String piece = start.getComponents()
                .getFirst()
                .getClass()
                .getSimpleName();
            for (int i = 0; i < TEMPLES.length; i += 2)
                if (id.equals("minecraft:" + TEMPLES[i + 1])) return TEMPLES[i].equals(piece);
            return false;
        };
    }
}
