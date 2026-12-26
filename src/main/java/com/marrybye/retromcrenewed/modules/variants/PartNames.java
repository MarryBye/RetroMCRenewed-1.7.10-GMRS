package com.marrybye.retromcrenewed.modules.variants;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapePattern;

/** Reads out of the name of a block what it is made of, and which shape or pattern it has. */
final class PartNames {

    /** Words that say nothing about the material. */
    private static final Set<String> FILLERS = new HashSet<>(
        Arrays.asList("plank", "wood", "wooden", "block", "of", "the", "half", "double"));
    private static final Set<String> SHAPES = new HashSet<>(
        Arrays.asList(
            "stair",
            "slab",
            "wall",
            "fence",
            "gate",
            "door",
            "trapdoor",
            "trap",
            "button",
            "pressure",
            "plate",
            "sign",
            "hanging",
            "stripped",
            "log",
            "trunk"));
    /** Sizes of bricks and tiles. */
    private static final Set<String> SIZES = new HashSet<>(Arrays.asList("small", "large", "big"));

    private static final String[] PATTERNS = { "crack", "chisel", "engrave", "carve", "mosaic", "panel", "frame",
        "brick", "tile", "polish", "smooth", "cobble" };

    private final Set<String> words = new TreeSet<>();

    /** @param name either an English one or that of the code, such as {@code tile.sacredoakStairs} */
    PartNames(String name, String mod) {
        String own = mod.toLowerCase(Locale.ROOT);
        String spaced = name.replaceAll("(\\p{Ll})(\\p{Lu})", "$1 $2")
            .toLowerCase(Locale.ROOT);
        for (String word : spaced.split("[^\\p{L}\\p{Nd}]+")) {
            if (word.isEmpty() || word.equals(own)) continue;
            // Stairs, bricks and planks, but not glass.
            this.words.add(
                word.length() > 3 && word.endsWith("s") && !word.endsWith("ss") ? word.substring(0, word.length() - 1)
                    : word);
        }
    }

    /** Null for a full block. */
    Shape getShape() {
        if (has("stripped")) return Shape.STRIPPED_LOG;
        if (has("stair")) return Shape.STAIRS;
        if (has("slab")) return Shape.SLAB;
        if (has("gate")) return Shape.FENCE_GATE;
        if (has("fence")) return Shape.FENCE;
        if (has("wall")) return Shape.WALL;
        if (has("trapdoor") || has("trap") && has("door")) return Shape.TRAPDOOR;
        if (has("door")) return Shape.DOOR;
        if (has("button")) return Shape.BUTTON;
        if (has("pressure") && has("plate")) return Shape.PRESSURE_PLATE;
        return !has("sign") ? null : has("hanging") ? Shape.HANGING_SIGN : Shape.SIGN;
    }

    /** Null for a block without one. */
    ShapePattern getPattern() {
        if (hasStart("crack") && hasStart("brick")) return ShapePattern.CRACKED_BRICKS;
        if (hasStart("chisel")) return ShapePattern.CHISELED;
        if (hasStart("engrave")) return ShapePattern.ENGRAVED;
        if (hasStart("carve")) return ShapePattern.CARVED;
        if (hasStart("mosaic")) return ShapePattern.MOSAIC;
        if (hasStart("panel")) return ShapePattern.PANELS;
        if (hasStart("frame")) return ShapePattern.FRAMED;
        if (hasStart("brick")) return ShapePattern.BRICKS;
        if (has("tile") || has("tiled")) return ShapePattern.TILES;
        if (hasStart("polish")) return ShapePattern.POLISHED;
        if (has("smooth")) return ShapePattern.SMOOTH;
        return hasStart("cobble") ? ShapePattern.COBBLED : null;
    }

    /** What is left of the name without the shape. Empty if that is nothing. */
    String getMaterial() {
        Set<String> left = new TreeSet<>(this.words);
        left.removeAll(SHAPES);
        left.removeAll(FILLERS);
        return String.join(" ", left);
    }

    /** The same without the pattern as well. */
    String getOrigin() {
        Set<String> left = new TreeSet<>(this.words);
        left.removeAll(SHAPES);
        left.removeAll(FILLERS);
        left.removeAll(SIZES);
        left.removeIf(PartNames::isPattern);
        return String.join(" ", left);
    }

    /** The same without spaces: some write endstone, others end stone. */
    String getStone() {
        return getOrigin().replace(" ", "");
    }

    private static boolean isPattern(String word) {
        for (String start : PATTERNS) if (word.startsWith(start)) return true;
        return false;
    }

    private boolean has(String word) {
        return this.words.contains(word);
    }

    private boolean hasStart(String start) {
        for (String word : this.words) if (word.startsWith(start)) return true;
        return false;
    }
}
