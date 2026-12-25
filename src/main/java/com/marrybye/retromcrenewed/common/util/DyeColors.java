package com.marrybye.retromcrenewed.common.util;

import java.util.Arrays;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/** The sixteen dyes in the order of wool: 0 is white and 15 is black. */
public final class DyeColors {

    private static final String[] NAMES = { "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink",
        "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black" };
    /** Texture tints of 26.4 DyeColor. */
    private static final int[] TINTS = { 0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52,
        0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21 };

    private static final String[] DYE_ORES = { "dyeWhite", "dyeOrange", "dyeMagenta", "dyeLightBlue", "dyeYellow",
        "dyeLime", "dyePink", "dyeGray", "dyeLightGray", "dyeCyan", "dyePurple", "dyeBlue", "dyeBrown", "dyeGreen",
        "dyeRed", "dyeBlack" };

    /** How many there are. */
    public static final int COUNT = 16;

    private DyeColors() {}

    public static String getName(int color) {
        return NAMES[color & 15];
    }

    /** The colour with this 26.4 name, or -1. */
    public static int byName(String name) {
        return Arrays.asList(NAMES)
            .indexOf(name);
    }

    /** Name of the dye in the ore dictionary. */
    public static String getOre(int color) {
        return DYE_ORES[color & 15];
    }

    /** What a grey texture is multiplied with, as 0xRRGGBB. */
    public static int getTint(int color) {
        return TINTS[color & 15];
    }

    /** Colour of a dye in wool order, or -1. */
    public static int ofDye(ItemStack stack) {
        if (stack == null) {
            return -1;
        }
        if (stack.getItem() == Items.dye) {
            return 15 - (stack.getItemDamage() & 15);
        }
        for (int ore : OreDictionary.getOreIDs(stack)) {
            String name = OreDictionary.getOreName(ore);
            for (int color = 0; color < DYE_ORES.length; ++color) {
                if (DYE_ORES[color].equals(name)) {
                    return color;
                }
            }
        }
        return -1;
    }
}
