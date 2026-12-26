package com.marrybye.retromcrenewed.modules.camps.item;

import java.util.Collections;
import java.util.List;

import com.marrybye.retromcrenewed.modules.camps.world.CampBiome;

/** Where explorer maps lead. The order is that of the marks in misc/map_targets.png, see tools/CampTextures.java. */
public enum ExplorerTarget {

    CAMP("abandoned_camp_map", 0, null),
    END_CITY("end_city_map", 1, "end_city"),
    BASTION("bastion_map", -1, "bastion_remnant"),
    FORTRESS("fortress_map", -1, "fortress"),
    MINESHAFT("buried_mineshaft_map", 0, "mineshaft"),
    DESERT_PYRAMID("desert_pyramid_map", 0, "desert_pyramid"),
    JUNGLE_PYRAMID("jungle_pyramid_map", 0, "jungle_pyramid"),
    WARM_OCEAN_RUINS("warm_ocean_ruins_map", 0, "ocean_ruin_warm"),
    WOODLAND_MANSION("woodland_mansion_map", 0, "mansion");

    /** The first free place in map_icons.png of 1.7.10. */
    public static final int FIRST_MARK = 7;

    /** Name of the item, in 26.4 if it exists there. */
    public final String name;
    public final int dimension;
    private final String structure;

    ExplorerTarget(String name, int dimension, String structure) {
        this.name = name;
        this.dimension = dimension;
        this.structure = structure;
    }

    public int getMark() {
        return FIRST_MARK + this.ordinal();
    }

    /** Ids of the structures. @param biome of the camp, or an empty text for any */
    List<String> getStructures(String biome) {
        if (this == CAMP) return CampBiome.getStructures(biome);
        return Collections.singletonList("minecraft:" + this.structure);
    }

    static ExplorerTarget byName(String name) {
        for (ExplorerTarget target : values()) if (target.name.equals(name)) return target;
        return CAMP;
    }
}
