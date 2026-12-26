package com.marrybye.retromcrenewed.modules.terrain.noise;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Xoroshiro128++ generator with the seeding rules modern Minecraft uses for world generation. */
public final class Xoroshiro {

    private static final long GOLDEN = 0x9E3779B97F4A7C15L;
    private static final long SILVER = 0x6A09E667F3BCC909L;

    private long lo;
    private long hi;

    public Xoroshiro(long lo, long hi) {
        this.lo = lo;
        this.hi = hi;
        if ((lo | hi) == 0L) {
            this.lo = GOLDEN;
            this.hi = SILVER;
        }
    }

    public static Xoroshiro ofSeed(long seed) {
        long low = seed ^ SILVER;
        return new Xoroshiro(mix(low), mix(low + GOLDEN));
    }

    private static long mix(long v) {
        v = (v ^ v >>> 30) * 0xBF58476D1CE4E5B9L;
        v = (v ^ v >>> 27) * 0x94D049BB133111EBL;
        return v ^ v >>> 31;
    }

    public long nextLong() {
        long a = lo;
        long b = hi;
        long result = Long.rotateLeft(a + b, 17) + a;
        b ^= a;
        lo = Long.rotateLeft(a, 49) ^ b ^ b << 21;
        hi = Long.rotateLeft(b, 28);
        return result;
    }

    public int nextInt(int bound) {
        long product = (nextLong() & 0xFFFFFFFFL) * bound;
        long low = product & 0xFFFFFFFFL;
        if (low < bound) {
            long threshold = (0x100000000L - bound) % bound;
            while (low < threshold) {
                product = (nextLong() & 0xFFFFFFFFL) * bound;
                low = product & 0xFFFFFFFFL;
            }
        }
        return (int) (product >>> 32);
    }

    public double nextDouble() {
        return (nextLong() >>> 11) * (double) 1.110223E-16F;
    }

    public Factory fork() {
        return new Factory(nextLong(), nextLong());
    }

    /** Derives independent generators from names or block positions. */
    public static final class Factory {

        private final long lo;
        private final long hi;

        Factory(long lo, long hi) {
            this.lo = lo;
            this.hi = hi;
        }

        public Xoroshiro named(String name) {
            byte[] hash;
            try {
                hash = MessageDigest.getInstance("MD5")
                    .digest(name.getBytes(StandardCharsets.UTF_8));
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException(e);
            }
            return new Xoroshiro(toLong(hash, 0) ^ lo, toLong(hash, 8) ^ hi);
        }

        public Xoroshiro at(int x, int y, int z) {
            long seed = (long) (x * 3129871) ^ (long) z * 116129781L ^ (long) y;
            seed = seed * seed * 42317861L + seed * 11L;
            return new Xoroshiro(seed >> 16 ^ lo, hi);
        }

        private static long toLong(byte[] bytes, int from) {
            long value = 0L;
            for (int i = 0; i < 8; i++) {
                value = value << 8 | bytes[from + i] & 0xFF;
            }
            return value;
        }
    }
}
