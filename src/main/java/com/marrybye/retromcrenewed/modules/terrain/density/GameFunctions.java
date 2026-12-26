package com.marrybye.retromcrenewed.modules.terrain.density;

import com.marrybye.retromcrenewed.modules.terrain.density.Nodes.CacheKind;
import com.marrybye.retromcrenewed.modules.terrain.density.Nodes.Function;
import com.marrybye.retromcrenewed.modules.terrain.density.Nodes.Operator;

/** The 1.21 overworld functions that Tectonic refers to but does not define: climate warp, base noise and caves. */
final class GameFunctions {

    private final DensityGraph graph;
    private final NoiseSource noises;

    GameFunctions(DensityGraph graph, NoiseSource noises) {
        this.graph = graph;
        this.noises = noises;
    }

    /** @return the function, or null when the name is not one of the supported game functions */
    Density create(String name, java.util.function.Function<String, Density> lookup) {
        switch (name) {
            case "minecraft:y":
                return new Nodes.Height(false);
            case "minecraft:shift_x":
                return graph.cache(CacheKind.FLAT, new Nodes.Shift(noises.game("offset"), false));
            case "minecraft:shift_z":
                return graph.cache(CacheKind.FLAT, new Nodes.Shift(noises.game("offset"), true));
            case "minecraft:overworld/base_3d_noise":
                return graph.cache(CacheKind.ONCE, new Nodes.Blended(noises.terrain()));
            case "minecraft:overworld/caves/spaghetti_roughness_function":
                return roughness();
            case "minecraft:overworld/caves/spaghetti_2d_thickness_modulator":
                return thickness();
            case "minecraft:overworld/caves/spaghetti_2d":
                return wideTunnels(lookup.apply("minecraft:overworld/caves/spaghetti_2d_thickness_modulator"));
            case "minecraft:overworld/caves/entrances":
                return entrances(lookup.apply("minecraft:overworld/caves/spaghetti_roughness_function"));
            case "minecraft:overworld/caves/pillars":
                return pillars();
            case "minecraft:overworld/caves/noodle":
                return noodles();
            default:
                return null;
        }
    }

    private Density roughness() {
        Density strength = linear(-0.05, -0.05, noise("spaghetti_roughness_modulator", 1, 1));
        Density shape = linear(-0.4, 1.0, abs(noise("spaghetti_roughness", 1, 1)));
        return once(mul(strength, shape));
    }

    private Density thickness() {
        return once(linear(-0.95, -0.35000000000000003, noise("spaghetti_2d_thickness", 2, 1)));
    }

    private Density wideTunnels(Density thickness) {
        Density tunnel = new Nodes.RarityNoise(
            noise("spaghetti_2d_modulator", 2, 1),
            noises.game("spaghetti_2d"),
            true);
        Density elevation = add(
            linear(0.0, 8.0, noise("spaghetti_2d_elevation", 1, 0)),
            new Nodes.Gradient(false, -64, 320, 8, -40));
        Density layer = new Nodes.Unary(Function.CUBE, add(abs(elevation), thickness));
        return new Nodes.Clamp(max(add(tunnel, mul(constant(0.083), thickness)), layer), -1, 1);
    }

    private Density entrances(Density roughness) {
        Density openings = add(
            linear(0.37, 1.0, noise("cave_entrance", 0.75, 0.5)),
            new Nodes.Gradient(false, -10, 30, 0.3, 0));
        Density rarity = once(noise("spaghetti_3d_rarity", 2, 1));
        Density tunnels = max(
            new Nodes.RarityNoise(rarity, noises.game("spaghetti_3d_1"), false),
            new Nodes.RarityNoise(rarity, noises.game("spaghetti_3d_2"), false));
        Density size = linear(-0.0765, -0.011499999999999996, noise("spaghetti_3d_thickness", 1, 1));
        return once(
            new Nodes.Binary(Operator.MIN, openings, add(roughness, new Nodes.Clamp(add(tunnels, size), -1, 1))));
    }

    private Density pillars() {
        Density shape = add(
            linear(0.0, 2.0, noise("pillar", 25, 0.3)),
            linear(-1.0, -1.0, noise("pillar_rareness", 1, 1)));
        Density size = new Nodes.Unary(Function.CUBE, linear(0.55, 0.55, noise("pillar_thickness", 1, 1)));
        return once(mul(shape, size));
    }

    private Density noodles() {
        Density height = new Nodes.Height(false);
        Density toggle = noodlePart(height, noise("noodle", 1, 1), -1);
        Density size = noodlePart(height, linear(-0.07500000000000001, -0.025, noise("noodle_thickness", 1, 1)), 0);
        double scale = 2.6666666666666665;
        Density ridges = max(
            abs(noodlePart(height, noise("noodle_ridge_a", scale, scale), 0)),
            abs(noodlePart(height, noise("noodle_ridge_b", scale, scale), 0)));
        return new Nodes.RangeChoice(toggle, -1000000, 0, constant(64), add(size, mul(constant(1.5), ridges)));
    }

    private Density noodlePart(Density height, Density inside, double outside) {
        return graph.interpolate(new Nodes.RangeChoice(height, -60, 321, inside, constant(outside)));
    }

    private Density noise(String name, double scaleXZ, double scaleY) {
        return new Nodes.Noise(noises.game(name), scaleXZ, scaleY);
    }

    private Density once(Density source) {
        return graph.cache(CacheKind.ONCE, source);
    }

    private static Density constant(double value) {
        return new Nodes.Constant(value);
    }

    private static Density linear(double offset, double factor, Density input) {
        Density scaled = factor == 1.0 ? input : mul(constant(factor), input);
        return offset == 0.0 ? scaled : add(constant(offset), scaled);
    }

    private static Density abs(Density input) {
        return new Nodes.Unary(Function.ABS, input);
    }

    private static Density add(Density a, Density b) {
        return new Nodes.Binary(Operator.ADD, a, b);
    }

    private static Density mul(Density a, Density b) {
        return new Nodes.Binary(Operator.MUL, a, b);
    }

    private static Density max(Density a, Density b) {
        return new Nodes.Binary(Operator.MAX, a, b);
    }
}
