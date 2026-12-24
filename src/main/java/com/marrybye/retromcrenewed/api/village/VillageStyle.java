package com.marrybye.retromcrenewed.api.village;

/** The 1.14 villages. */
public enum VillageStyle {

    PLAINS("plains"),
    DESERT("desert"),
    SAVANNA("savanna"),
    SNOWY("snowy"),
    TAIGA("taiga");

    private final String id;

    VillageStyle(String id) {
        this.id = id;
    }

    public String getId() {
        return this.id;
    }
}
