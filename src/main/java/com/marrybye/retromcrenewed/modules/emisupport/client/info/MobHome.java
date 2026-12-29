package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.api.info.MobSpawn;
import com.marrybye.retromcrenewed.api.info.MobSpawns;

/** One kind of place where a mob lives. */
public final class MobHome {

    /** Key of the text that says what kind of place it is. */
    public final String place;
    public final int dimension;
    /** Empty if they do not matter. */
    public final List<BiomeGenBase> biomes = new ArrayList<>();
    public int minGroup = Integer.MAX_VALUE;
    public int maxGroup;
    public int minY = -1;
    public int maxY = -1;
    /** How many of the mobs of its sort in these biomes are of this kind. 0 if that is not known. */
    public double minShare = 1;
    public double maxShare;

    private MobHome(String place, int dimension) {
        this.place = place;
        this.dimension = dimension;
    }

    /** From the lists of the biomes, by the class of the mob. */
    public static Map<Class<?>, List<MobHome>> findNatural() {
        Map<String, MobHome> homes = new LinkedHashMap<>();
        Map<Class<?>, List<MobHome>> byMob = new LinkedHashMap<>();
        for (int dimension : Places.getDimensions()) {
            for (BiomeGenBase biome : Places.getBiomes(dimension, biome -> true)) {
                for (EnumCreatureType sort : EnumCreatureType.values()) {
                    List<?> list = biome.getSpawnableList(sort);
                    if (list == null) continue;
                    int total = 0;
                    for (Object entry : list) total += ((BiomeGenBase.SpawnListEntry) entry).itemWeight;
                    for (Object entry : list) {
                        BiomeGenBase.SpawnListEntry spawn = (BiomeGenBase.SpawnListEntry) entry;
                        if (spawn.itemWeight <= 0) continue;
                        Class<?> mob = MobSpawns.change(spawn.entityClass, biome);
                        MobHome home = homes.computeIfAbsent(mob.getName() + " " + dimension + " " + sort, key -> {
                            MobHome found = new MobHome(getPlace(sort, dimension, mob), dimension);
                            byMob.computeIfAbsent(mob, other -> new ArrayList<>())
                                .add(found);
                            return found;
                        });
                        home.add(biome, spawn, (double) spawn.itemWeight / total);
                    }
                }
            }
        }
        return byMob;
    }

    private void add(BiomeGenBase biome, BiomeGenBase.SpawnListEntry spawn, double share) {
        if (!this.biomes.contains(biome)) this.biomes.add(biome);
        this.minGroup = Math.min(this.minGroup, spawn.minGroupCount);
        this.maxGroup = Math.max(this.maxGroup, spawn.maxGroupCount);
        this.minShare = Math.min(this.minShare, share);
        this.maxShare = Math.max(this.maxShare, share);
    }

    private static String getPlace(EnumCreatureType sort, int dimension, Class<?> mob) {
        String known = MobSpawns.getPlace(mob);
        if (known != null) return known;
        String place = switch (sort) {
            case monster -> dimension == Places.NETHER || dimension == Places.END ? "anywhere" : "dark";
            case creature -> "grass";
            case ambient -> "caves";
            case waterCreature -> "water";
            default -> "anywhere";
        };
        boolean isSlime = EntitySlime.class.isAssignableFrom(mob) && !EntityMagmaCube.class.isAssignableFrom(mob);
        return "spawn.retromcrenewed." + (isSlime ? "slime" : place);
    }

    /** From those who spawn mobs by themselves. */
    public static List<MobHome> findDeclared(EntityLiving mob) {
        List<MobHome> homes = new ArrayList<>();
        for (MobSpawn spawn : MobSpawns.getAll()) {
            if (!spawn.isFor(mob)) continue;
            String place = spawn.getPlace() == null ? "spawn.retromcrenewed.anywhere" : spawn.getPlace();
            MobHome home = new MobHome(place, spawn.getDimension());
            home.minGroup = spawn.getMinGroup();
            home.maxGroup = spawn.getMaxGroup();
            home.minY = spawn.getMinY();
            home.maxY = spawn.getMaxY();
            home.biomes.addAll(
                spawn.getBiomes() == null ? Collections.emptyList()
                    : Places.getBiomes(spawn.getDimension(), spawn.getBiomes()));
            // Mobs of a biome that does not exist here.
            if (spawn.getBiomes() == null || !home.biomes.isEmpty()) homes.add(home);
        }
        return homes;
    }
}
