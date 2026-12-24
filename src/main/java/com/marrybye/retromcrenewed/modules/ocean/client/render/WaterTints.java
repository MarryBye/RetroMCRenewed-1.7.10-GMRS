package com.marrybye.retromcrenewed.modules.ocean.client.render;

import java.util.ArrayList;
import java.util.List;

/** Places that change the colour of the water of their biome, such as the sulfur caves. */
public final class WaterTints {

    /** Called by chunk builders of other mods as well, so an implementation has to work on any thread. */
    public interface Tint {

        int tint(int color, int x, int y, int z);

        int tintFog(int color, int x, int y, int z);

        /** Whether the colour at this place differs from that of the biome. */
        boolean isTinted(int x, int y, int z);
    }

    private static final List<Tint> TINTS = new ArrayList<>();

    private WaterTints() {}

    /** Only while the game starts. */
    public static void register(Tint tint) {
        TINTS.add(tint);
    }

    public static int tint(int color, int x, int y, int z) {
        for (Tint tint : TINTS) color = tint.tint(color, x, y, z);
        return color;
    }

    public static int tintFog(int color, int x, int y, int z) {
        for (Tint tint : TINTS) color = tint.tintFog(color, x, y, z);
        return color;
    }

    public static boolean isTinted(int x, int y, int z) {
        for (Tint tint : TINTS) if (tint.isTinted(x, y, z)) return true;
        return false;
    }
}
