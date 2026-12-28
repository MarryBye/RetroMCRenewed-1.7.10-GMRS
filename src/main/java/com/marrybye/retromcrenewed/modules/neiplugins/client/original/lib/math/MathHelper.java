package com.marrybye.retromcrenewed.modules.neiplugins.client.original.lib.math;

/** For the windows of ModularUI. */
public final class MathHelper {

    private MathHelper() {}

    public static double clip(double value, double least, double most) {
        return Math.max(least, Math.min(most, value));
    }

    public static int clip(int value, int least, int most) {
        return Math.max(least, Math.min(most, value));
    }
}
