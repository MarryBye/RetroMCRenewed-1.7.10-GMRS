package com.marrybye.retromcrenewed.common.util;

import java.util.Arrays;

/** The sixteen dyes in the order of wool: 0 is white and 15 is black. */
public final class DyeColors {

    private static final String[] NAMES = { "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink",
        "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black" };
    /** Texture tints of 26.4 DyeColor. */
    private static final int[] TINTS = { 0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52,
        0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21 };

    private DyeColors() {}

    public static String getName(int color) {
        return NAMES[color & 15];
    }

    /** The colour with this 26.4 name, or -1. */
    public static int byName(String name) {
        return Arrays.asList(NAMES)
            .indexOf(name);
    }

    /** What a grey texture is multiplied with, as 0xRRGGBB. */
    public static int getTint(int color) {
        return TINTS[color & 15];
    }
}
