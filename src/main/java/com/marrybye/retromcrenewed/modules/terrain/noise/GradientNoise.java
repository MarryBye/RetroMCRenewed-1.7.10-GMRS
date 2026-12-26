package com.marrybye.retromcrenewed.modules.terrain.noise;

/** One octave of improved Perlin noise with a random offset and an optional vertical smear. */
public final class GradientNoise {

    private static final byte[] GX = { 1, -1, 1, -1, 1, -1, 1, -1, 0, 0, 0, 0, 1, 0, -1, 0 };
    private static final byte[] GY = { 1, 1, -1, -1, 0, 0, 0, 0, 1, -1, 1, -1, 1, -1, 1, -1 };
    private static final byte[] GZ = { 0, 0, 0, 0, 1, 1, -1, -1, 1, 1, -1, -1, 0, 1, 0, -1 };

    private final int[] table = new int[512];
    private final double offsetX;
    private final double offsetY;
    private final double offsetZ;

    public GradientNoise(Xoroshiro random) {
        offsetX = random.nextDouble() * 256.0;
        offsetY = random.nextDouble() * 256.0;
        offsetZ = random.nextDouble() * 256.0;
        for (int i = 0; i < 256; i++) {
            table[i] = i;
        }
        for (int i = 0; i < 256; i++) {
            int other = i + random.nextInt(256 - i);
            int swap = table[i];
            table[i] = table[other];
            table[other] = swap;
        }
        System.arraycopy(table, 0, table, 256, 256);
    }

    public double sample(double x, double y, double z, double smearScale, double smearLimit) {
        double px = x + offsetX;
        double py = y + offsetY;
        double pz = z + offsetZ;
        int ix = floor(px);
        int iy = floor(py);
        int iz = floor(pz);
        double fx = px - ix;
        double fy = py - iy;
        double fz = pz - iz;
        double gy = fy;
        if (smearScale != 0.0) {
            double limit = smearLimit >= 0.0 && smearLimit < fy ? smearLimit : fy;
            gy = fy - floor(limit / smearScale + 1.0E-7F) * smearScale;
        }

        int[] p = table;
        int x0 = p[ix & 255];
        int x1 = p[ix + 1 & 255];
        int y0 = iy & 255;
        int z0 = iz & 255;
        int a = p[x0 + y0];
        int b = p[x0 + y0 + 1 & 255];
        int c = p[x1 + y0];
        int d = p[x1 + y0 + 1 & 255];
        int z1 = z0 + 1;
        double v000 = dot(p[a + z0], fx, gy, fz);
        double v100 = dot(p[c + z0], fx - 1.0, gy, fz);
        double v010 = dot(p[b + z0], fx, gy - 1.0, fz);
        double v110 = dot(p[d + z0], fx - 1.0, gy - 1.0, fz);
        double v001 = dot(p[a + z1 & 255], fx, gy, fz - 1.0);
        double v101 = dot(p[c + z1 & 255], fx - 1.0, gy, fz - 1.0);
        double v011 = dot(p[b + z1 & 255], fx, gy - 1.0, fz - 1.0);
        double v111 = dot(p[d + z1 & 255], fx - 1.0, gy - 1.0, fz - 1.0);

        double sx = fade(fx);
        double sy = fade(fy);
        double sz = fade(fz);
        double low = lerp(sy, lerp(sx, v000, v100), lerp(sx, v010, v110));
        double high = lerp(sy, lerp(sx, v001, v101), lerp(sx, v011, v111));
        return lerp(sz, low, high);
    }

    private static double dot(int hash, double x, double y, double z) {
        int g = hash & 15;
        return GX[g] * x + GY[g] * y + GZ[g] * z;
    }

    private static double fade(double t) {
        return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
    }

    static double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }

    static int floor(double v) {
        int i = (int) v;
        return v < i ? i - 1 : i;
    }

    /** Keeps coordinates small enough to stay precise far from the origin. */
    static double wrap(double v) {
        return v - Math.floor(v / 3.3554432E7 + 0.5) * 3.3554432E7;
    }
}
