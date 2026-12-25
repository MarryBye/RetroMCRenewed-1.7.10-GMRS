package com.marrybye.retromcrenewed.common.shape;

/**
 * Looks that 26.4 gives some of its stones and woods and that every other one can get as well. The client draws the
 * texture named here with the colours of the material. The numbers are part of the damage of saved items: new patterns
 * go to the end, 15 are possible.
 */
public enum ShapePattern {

    BRICKS("bricks", "brick", false, "stone_bricks"),
    CRACKED_BRICKS("cracked_%s_bricks", "cracked_%s_brick", false, "cracked_stone_bricks"),
    CHISELED("chiseled_%s", "chiseled_%s", false, "chiseled_stone_bricks"),
    POLISHED("polished_%s", "polished_%s", false, "polished_andesite"),
    SMOOTH("smooth_%s", "smooth_%s", false, "smooth_stone"),
    TILES("tiles", "tile", false, "deepslate_tiles"),
    COBBLED("cobbled_%s", "cobbled_%s", false, "cobblestone"),
    MOSAIC("mosaic", "mosaic", true, "bamboo_mosaic"),
    PANELS("panels", "panel", true, "chiseled_bookshelf_top"),
    CARVED("carved_%s", "carved_%s", true, "chiseled_bookshelf_side"),
    FRAMED("framed_%s", "framed_%s", true, "dark_oak_trapdoor"),
    ENGRAVED("engraved_%s", "engraved_%s", false, "chiseled_tuff");

    public final String id;
    private final String full;
    private final String part;
    final boolean wooden;
    /** In {@code textures/blocks/shape_pattern}. */
    public final String texture;

    ShapePattern(String full, String part, boolean wooden, String texture) {
        this.id = name().toLowerCase(java.util.Locale.ROOT);
        this.full = full;
        this.part = part;
        this.wooden = wooden;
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
    String nameOf(String material, boolean isPart) {
        String name = isPart ? this.part : this.full;
        return name.contains("%s") ? name.replace("%s", material) : material + "_" + name;
    }
}
