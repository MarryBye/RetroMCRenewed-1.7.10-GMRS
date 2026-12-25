package com.marrybye.retromcrenewed.common.client.animation;

/** The curves of net.minecraft.util.Ease of 26.4 that animations use, from 0 to 1. */
public final class Ease {

    private static final double ELASTIC = Math.PI * 4 / 9;
    private static final float BACK = 1.70158F;
    private static final float BACK_BOTH = 2.5949094F;

    private Ease() {}

    /** How far something is between two points in time. */
    public static float progress(float time, float start, float end) {
        float progress = (time - start) / (end - start);
        return progress > 0 ? Math.min(progress, 1) : 0;
    }

    public static float inQuad(float x) {
        return x * x;
    }

    public static float outCubic(float x) {
        return 1 - (1 - x) * (1 - x) * (1 - x);
    }

    public static float outQuart(float x) {
        return 1 - (1 - x) * (1 - x) * (1 - x) * (1 - x);
    }

    public static float inOutSine(float x) {
        return -((float) Math.cos(Math.PI * x) - 1) / 2;
    }

    public static float inCirc(float x) {
        return 1 - (float) Math.sqrt(1 - x * x);
    }

    public static float outCirc(float x) {
        return (float) Math.sqrt(1 - (x - 1) * (x - 1));
    }

    public static float inOutExpo(float x) {
        if (x == 0 || x == 1) return x;
        return (float) (x < 0.5F ? Math.pow(2, 20 * x - 10) / 2 : (2 - Math.pow(2, -20 * x + 10)) / 2);
    }

    public static float outBack(float x) {
        float left = x - 1;
        return 1 + (BACK + 1) * left * left * left + BACK * left * left;
    }

    public static float inOutBack(float x) {
        if (x < 0.5F) return 4 * x * x * ((BACK_BOTH + 1) * 2 * x - BACK_BOTH) / 2;
        float left = 2 * x - 2;
        return (left * left * ((BACK_BOTH + 1) * left + BACK_BOTH) + 2) / 2;
    }

    public static float inOutElastic(float x) {
        if (x == 0 || x == 1) return x;
        double wave = Math.sin((20 * x - 11.125D) * ELASTIC);
        return (float) (x < 0.5F ? -(Math.pow(2, 20 * x - 10) * wave) / 2 : Math.pow(2, -20 * x + 10) * wave / 2 + 1);
    }
}
