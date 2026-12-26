package com.marrybye.retromcrenewed.modules.terrain.noise;

/** The classic terrain noise: two 16-octave limits blended by an 8-octave selector. */
public final class BlendedNoise {

    private static final double BASE_SCALE = 684.412;

    private final GradientNoise[] low;
    private final GradientNoise[] high;
    private final GradientNoise[] selector;
    private final double scaleXZ;
    private final double scaleY;
    private final double factorXZ;
    private final double factorY;
    private final double smear;

    public BlendedNoise(Xoroshiro random, double xzScale, double yScale, double xzFactor, double yFactor,
        double smearMultiplier) {
        low = octaves(random, 16);
        high = octaves(random, 16);
        selector = octaves(random, 8);
        scaleXZ = BASE_SCALE * xzScale;
        scaleY = BASE_SCALE * yScale;
        factorXZ = xzFactor;
        factorY = yFactor;
        smear = scaleY * smearMultiplier;
    }

    private static GradientNoise[] octaves(Xoroshiro random, int count) {
        GradientNoise[] result = new GradientNoise[count];
        for (int i = 0; i < count; i++) {
            result[i] = new GradientNoise(random);
        }
        return result;
    }

    public double sample(double blockX, double blockY, double blockZ) {
        double x = blockX * scaleXZ;
        double y = blockY * scaleY;
        double z = blockZ * scaleXZ;
        double select = sum(selector, x / factorXZ, y / factorY, z / factorXZ, smear / factorY);
        double t = (select / 10.0 + 1.0) / 2.0;
        double a = t >= 1.0 ? 0.0 : sum(low, x, y, z, smear) / 512.0;
        double b = t <= 0.0 ? 0.0 : sum(high, x, y, z, smear) / 512.0;
        double value = t <= 0.0 ? a : t >= 1.0 ? b : GradientNoise.lerp(t, a, b);
        return value / 128.0;
    }

    private static double sum(GradientNoise[] octaves, double x, double y, double z, double smear) {
        double total = 0.0;
        double f = 1.0;
        for (GradientNoise octave : octaves) {
            total += octave.sample(
                GradientNoise.wrap(x * f),
                GradientNoise.wrap(y * f),
                GradientNoise.wrap(z * f),
                smear * f,
                y * f) / f;
            f /= 2.0;
        }
        return total;
    }
}
