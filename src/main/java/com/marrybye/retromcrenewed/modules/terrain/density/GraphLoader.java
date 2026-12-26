package com.marrybye.retromcrenewed.modules.terrain.density;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.marrybye.retromcrenewed.modules.terrain.density.Nodes.CacheKind;
import com.marrybye.retromcrenewed.modules.terrain.density.Nodes.Function;
import com.marrybye.retromcrenewed.modules.terrain.density.Nodes.Operator;
import com.marrybye.retromcrenewed.modules.terrain.noise.DoubleNoise;

/** Builds density graphs from the unmodified Tectonic JSON files bundled with the mod. */
public final class GraphLoader {

    private static final String ROOT = "/assets/retromcrenewed/worldgen/terrain/";
    /** The only Tectonic function that follows the bottom of the world by reading the height directly. */
    private static final String LAVA_RIVERS = "tectonic:overworld/lava_rivers";

    private final DensityGraph graph = new DensityGraph();
    private final NoiseSource noises;
    private final GameFunctions game;
    private final Map<String, Double> options;
    private final Map<String, Density> functions = new HashMap<>();
    private boolean heightFromBottom;

    /** @param options values of the {@code tectonic:config} functions by option name */
    public GraphLoader(NoiseSource noises, Map<String, Double> options) {
        this.noises = noises;
        this.options = options;
        this.game = new GameFunctions(graph, noises);
    }

    public DensityGraph graph() {
        return graph;
    }

    /** Replaces a named function. Must be called before anything that refers to it is loaded. */
    public void replace(String name, Density density) {
        functions.put(name, graph.cache(CacheKind.FLAT, density));
    }

    public Density load(String name) {
        Density known = functions.get(name);
        if (known != null) {
            return known;
        }
        Density result = game.create(name, this::load);
        if (result == null) {
            boolean outer = heightFromBottom;
            heightFromBottom = name.equals(LAVA_RIVERS);
            result = parse(read("density_function", name));
            heightFromBottom = outer;
        }
        functions.put(name, result);
        return result;
    }

    private static JsonElement read(String kind, String name) {
        int colon = name.indexOf(':');
        String path = ROOT + name.substring(0, colon) + "/" + kind + "/" + name.substring(colon + 1) + ".json";
        try (InputStream stream = GraphLoader.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException("Missing world generation file " + path);
            }
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                return new JsonParser().parse(reader);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path, e);
        }
    }

    private Density parse(JsonElement element) {
        if (element.isJsonPrimitive()) {
            if (element.getAsJsonPrimitive()
                .isNumber()) {
                return new Nodes.Constant(element.getAsDouble());
            }
            String name = element.getAsString();
            return heightFromBottom && name.equals("minecraft:y") ? new Nodes.Height(true) : load(name);
        }
        JsonObject o = element.getAsJsonObject();
        String type = o.get("type")
            .getAsString();
        switch (type) {
            case "minecraft:add":
                return binary(Operator.ADD, o);
            case "minecraft:mul":
                return binary(Operator.MUL, o);
            case "minecraft:min":
                return binary(Operator.MIN, o);
            case "minecraft:max":
                return binary(Operator.MAX, o);
            case "minecraft:abs":
                return unary(Function.ABS, o);
            case "minecraft:square":
                return unary(Function.SQUARE, o);
            case "minecraft:cube":
                return unary(Function.CUBE, o);
            case "minecraft:quarter_negative":
                return unary(Function.QUARTER_NEGATIVE, o);
            case "minecraft:squeeze":
                return unary(Function.SQUEEZE, o);
            case "minecraft:clamp":
                return new Nodes.Clamp(parse(o.get("input")), number(o, "min"), number(o, "max"));
            case "minecraft:range_choice":
                return new Nodes.RangeChoice(
                    parse(o.get("input")),
                    number(o, "min_inclusive"),
                    number(o, "max_exclusive"),
                    parse(o.get("when_in_range")),
                    parse(o.get("when_out_of_range")));
            case "minecraft:y_clamped_gradient":
                double from = number(o, "from_y");
                double to = number(o, "to_y");
                // The short gradient at the original bottom fades terrain into the floor of the world.
                boolean bottom = from == -64.0 && to == -40.0;
                return new Nodes.Gradient(bottom, from, to, number(o, "from_value"), number(o, "to_value"));
            case "minecraft:noise":
                return columnCached(new Nodes.Noise(noise(o), number(o, "xz_scale"), number(o, "y_scale")));
            case "minecraft:shifted_noise":
                return columnCached(
                    new Nodes.ShiftedNoise(
                        noise(o),
                        number(o, "xz_scale"),
                        number(o, "y_scale"),
                        parse(o.get("shift_x")),
                        parse(o.get("shift_y")),
                        parse(o.get("shift_z"))));
            case "tectonic:config_noise":
                return new Nodes.ShiftedNoise(
                    noise(o),
                    option(o),
                    0.0,
                    parse(o.get("shift_x")),
                    new Nodes.Constant(0.0),
                    parse(o.get("shift_z")));
            case "tectonic:config":
                return new Nodes.Constant(option(o));
            case "minecraft:spline":
                return spline(o.getAsJsonObject("spline"));
            case "minecraft:interpolated":
                return graph.interpolate(parse(o.get("argument")));
            case "minecraft:flat_cache":
                return graph.cache(CacheKind.FLAT, parse(o.get("argument")));
            case "minecraft:cache_2d":
                return graph.cache(CacheKind.COLUMN, parse(o.get("argument")));
            case "minecraft:cache_once":
                return graph.cache(CacheKind.ONCE, parse(o.get("argument")));
            // Blending with chunks from older versions does not exist here, so these have their neutral values.
            case "minecraft:blend_density":
                return parse(o.get("argument"));
            case "minecraft:blend_alpha":
                return new Nodes.Constant(1.0);
            case "minecraft:blend_offset":
                return new Nodes.Constant(0.0);
            default:
                throw new IllegalStateException("Unsupported density function " + type);
        }
    }

    private Density columnCached(Density density) {
        return density.isFlat() ? graph.cache(CacheKind.COLUMN, density) : density;
    }

    private Density binary(Operator operator, JsonObject o) {
        Density a = parse(o.get("argument1"));
        Density b = parse(o.get("argument2"));
        Nodes.Binary result = new Nodes.Binary(operator, a, b);
        boolean fixed = a instanceof Nodes.Constant && b instanceof Nodes.Constant;
        return fixed ? new Nodes.Constant(result.compute(null)) : result;
    }

    private Density unary(Function function, JsonObject o) {
        return new Nodes.Unary(function, parse(o.get("argument")));
    }

    private Nodes.Spline spline(JsonObject o) {
        Density coordinate = parse(o.get("coordinate"));
        JsonArray points = o.getAsJsonArray("points");
        int count = points.size();
        float[] locations = new float[count];
        float[] derivatives = new float[count];
        float[] values = new float[count];
        Nodes.Spline[] nested = new Nodes.Spline[count];
        for (int i = 0; i < count; i++) {
            JsonObject point = points.get(i)
                .getAsJsonObject();
            locations[i] = point.get("location")
                .getAsFloat();
            derivatives[i] = point.get("derivative")
                .getAsFloat();
            JsonElement value = point.get("value");
            if (value.isJsonPrimitive()) {
                values[i] = value.getAsFloat();
            } else {
                values[i] = Float.NaN;
                nested[i] = spline(value.getAsJsonObject());
            }
        }
        return new Nodes.Spline(coordinate, locations, derivatives, values, nested);
    }

    private DoubleNoise noise(JsonObject o) {
        String name = o.get("noise")
            .getAsString();
        if (name.startsWith("minecraft:")) {
            return noises.game(name.substring("minecraft:".length()));
        }
        JsonObject data = read("noise", name).getAsJsonObject();
        JsonArray list = data.getAsJsonArray("amplitudes");
        double[] amplitudes = new double[list.size()];
        for (int i = 0; i < amplitudes.length; i++) {
            amplitudes[i] = list.get(i)
                .getAsDouble();
        }
        // Tectonic seeds its climate noises like the game's noises of the same name.
        String parameter = "tectonic:parameter/";
        String seedName = name.startsWith(parameter) ? "minecraft:" + name.substring(parameter.length()) : name;
        return noises.create(
            seedName,
            data.get("firstOctave")
                .getAsInt(),
            amplitudes);
    }

    private double option(JsonObject o) {
        String name = o.get("option")
            .getAsString();
        Double value = options.get(name);
        if (value == null) {
            throw new IllegalStateException("Unknown option " + name);
        }
        return value;
    }

    private static double number(JsonObject o, String key) {
        return o.get(key)
            .getAsDouble();
    }
}
