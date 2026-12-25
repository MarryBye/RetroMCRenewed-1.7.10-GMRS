package com.marrybye.retromcrenewed.common.shape;

/**
 * Looks that 26.4 gives some of its stones and woods and that every other one can get as well. The client draws the
 * texture named here with the colours of the material. The numbers are part of the damage of saved items: new patterns
 * go to the end, 15 are possible.
 */
public enum ShapePattern {

    BRICKS("bricks", "brick", "stone_bricks"),
    CRACKED_BRICKS("cracked_%s_bricks", "cracked_%s_brick", "cracked_stone_bricks"),
    CHISELED("chiseled_%s", "chiseled_%s", "chiseled_stone_bricks"),
    POLISHED("polished_%s", "polished_%s", "polished_andesite"),
    SMOOTH("smooth_%s", "smooth_%s", "smooth_stone"),
    TILES("tiles", "tile", "deepslate_tiles"),
    COBBLED("cobbled_%s", "cobbled_%s", "cobblestone"),
    MOSAIC("mosaic", "mosaic", "bamboo_mosaic"),
    PANELS("panels", "panel", "chiseled_bookshelf_top"),
    CARVED("carved_%s", "carved_%s", "chiseled_bookshelf_side"),
    FRAMED("framed_%s", "framed_%s", "dark_oak_trapdoor"),
    ENGRAVED("engraved_%s", "engraved_%s", "chiseled_tuff");

    public final String id;
    private final String full;
    private final String part;
    /** In {@code textures/blocks/shape_pattern}. */
    public final String texture;

    ShapePattern(String full, String part, String texture) {
        this.id = name().toLowerCase(java.util.Locale.ROOT);
        this.full = full;
        this.part = part;
        this.texture = texture;
    }

    int getNumber() {
        return ordinal() + 1;
    }

    static ShapePattern byNumber(int number) {
        return number > 0 && number <= values().length ? values()[number - 1] : null;
    }

    static ShapePattern byId(String id) {
        for (ShapePattern pattern : values()) {
            if (pattern.id.equals(id)) return pattern;
        }
        return null;
    }

    /** {@code andesite} gives {@code andesite_bricks}, as 26.4 would call it. */
    public String nameOf(String material, boolean isPart) {
        String name = isPart ? this.part : this.full;
        return name.contains("%s") ? name.replace("%s", material) : material + "_" + name;
    }
}
