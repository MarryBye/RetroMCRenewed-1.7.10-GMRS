package com.marrybye.retromcrenewed.modules.terrain.noise;

/** Two decorrelated octave stacks averaged into one roughly normally distributed value. */
public final class DoubleNoise {

    private static final double SECOND_SCALE = 1.0181268882175227;

    private final GradientNoise[] first;
    private final GradientNoise[] second;
    private final double[] frequencies;
    private final double[] weights;
    private final double factor;

    public DoubleNoise(Xoroshiro random, int firstOctave, double... amplitudes) {
        first = octaves(random.fork(), firstOctave, amplitudes);
        second = octaves(random.fork(), firstOctave, amplitudes);
        int count = amplitudes.length;
        frequencies = new double[count];
        weights = new double[count];
        double frequency = Math.pow(2.0, firstOctave);
        double weight = Math.pow(2.0, count - 1) / (Math.pow(2.0, count) - 1.0);
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        for (int i = 0; i < count; i++) {
            frequencies[i] = frequency;
            weights[i] = weight * amplitudes[i];
            frequency *= 2.0;
            weight /= 2.0;
            if (amplitudes[i] != 0.0) {
                lowest = Math.min(lowest, i);
                highest = Math.max(highest, i);
            }
        }
        factor = 1.0 / 6.0 / (0.1 * (1.0 + 1.0 / (highest - lowest + 1)));
    }

    private static GradientNoise[] octaves(Xoroshiro.Factory factory, int firstOctave, double[] amplitudes) {
        GradientNoise[] result = new GradientNoise[amplitudes.length];
        for (int i = 0; i < amplitudes.length; i++) {
            if (amplitudes[i] != 0.0) {
                result[i] = new GradientNoise(factory.named("octave_" + (firstOctave + i)));
            }
        }
        return result;
    }

    public double sample(double x, double y, double z) {
        return (stack(first, x, y, z) + stack(second, x * SECOND_SCALE, y * SECOND_SCALE, z * SECOND_SCALE)) * factor;
    }

    private double stack(GradientNoise[] octaves, double x, double y, double z) {
        double sum = 0.0;
        for (int i = 0; i < octaves.length; i++) {
            GradientNoise octave = octaves[i];
            if (octave != null) {
                double f = frequencies[i];
                sum += weights[i] * octave
                    .sample(GradientNoise.wrap(x * f), GradientNoise.wrap(y * f), GradientNoise.wrap(z * f), 0.0, 0.0);
            }
        }
        return sum;
    }
}
