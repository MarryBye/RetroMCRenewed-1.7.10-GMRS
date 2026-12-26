package com.marrybye.retromcrenewed.modules.terrain.density;

import java.util.HashMap;
import java.util.Map;

import com.marrybye.retromcrenewed.modules.terrain.noise.BlendedNoise;
import com.marrybye.retromcrenewed.modules.terrain.noise.DoubleNoise;
import com.marrybye.retromcrenewed.modules.terrain.noise.Xoroshiro;

/** Creates the seeded noises of one world. The same name always yields the same noise. */
public final class NoiseSource {

    private static final Map<String, Object[]> GAME_NOISES = new HashMap<>();

    static {
        game("offset", -3, 1, 1, 1, 0);
        game("temperature", -10, 1.5, 0, 1, 0, 0, 0);
        game("temperature_large", -12, 1.5, 0, 1, 0, 0, 0);
        game("vegetation", -8, 1, 1, 0, 0, 0, 0);
        game("vegetation_large", -10, 1, 1, 0, 0, 0, 0);
        game("aquifer_barrier", -3, 1);
        game("aquifer_fluid_level_floodedness", -7, 1);
        game("aquifer_fluid_level_spread", -5, 1);
        game("aquifer_lava", -1, 1);
        game("cave_cheese", -8, 0.5, 1, 2, 1, 2, 1, 0, 2, 0);
        game("cave_entrance", -7, 0.4, 0.5, 1);
        game("cave_layer", -8, 1);
        game("noodle", -8, 1);
        game("noodle_ridge_a", -7, 1);
        game("noodle_ridge_b", -7, 1);
        game("noodle_thickness", -8, 1);
        game("pillar", -7, 1, 1);
        game("pillar_rareness", -8, 1);
        game("pillar_thickness", -8, 1);
        game("spaghetti_2d", -7, 1);
        game("spaghetti_2d_elevation", -8, 1);
        game("spaghetti_2d_modulator", -11, 1);
        game("spaghetti_2d_thickness", -11, 1);
        game("spaghetti_3d_1", -7, 1);
        game("spaghetti_3d_2", -7, 1);
        game("spaghetti_3d_rarity", -11, 1);
        game("spaghetti_3d_thickness", -8, 1);
        game("spaghetti_roughness", -5, 1);
        game("spaghetti_roughness_modulator", -8, 1);
    }

    private final Xoroshiro.Factory random;
    private final Map<String, DoubleNoise> noises = new HashMap<>();

    public NoiseSource(long seed) {
        random = Xoroshiro.ofSeed(seed)
            .fork();
    }

    private static void game(String name, int firstOctave, double... amplitudes) {
        GAME_NOISES.put(name, new Object[] { firstOctave, amplitudes });
    }

    /** A noise that modern Minecraft itself defines, by its short name. */
    public DoubleNoise game(String name) {
        Object[] parameters = GAME_NOISES.get(name);
        if (parameters == null) {
            throw new IllegalArgumentException("Unknown noise minecraft:" + name);
        }
        return create("minecraft:" + name, (Integer) parameters[0], (double[]) parameters[1]);
    }

    /** @param seedName name that selects the random sequence */
    public DoubleNoise create(String seedName, int firstOctave, double... amplitudes) {
        DoubleNoise noise = noises.get(seedName);
        if (noise == null) {
            noise = new DoubleNoise(random.named(seedName), firstOctave, amplitudes);
            noises.put(seedName, noise);
        }
        return noise;
    }

    public BlendedNoise terrain() {
        return new BlendedNoise(random.named("minecraft:terrain"), 0.25, 0.125, 80.0, 160.0, 8.0);
    }

    public Xoroshiro.Factory positional(String name) {
        return random.named(name)
            .fork();
    }
}
