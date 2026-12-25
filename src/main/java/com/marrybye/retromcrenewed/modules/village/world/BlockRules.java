package com.marrybye.retromcrenewed.modules.village.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Processor list of 26.4 that varies the blocks of a template; only the kinds of rules that our structures use. */
public final class BlockRules {

    public static final String NONE = "";
    private static final String ANY = "*";

    private static final class Rule {

        /** Block that is replaced; null for doors and {@link #ANY} for all. */
        private final String input;
        private final Map<String, String> inputProperties;
        private final float probability;
        /** Block in the world that is needed, or null. */
        private final String location;
        private final TemplateBlock output;
        /** axis_aligned_linear_pos: the higher above the start of the structure, the more likely; 0 for always. */
        private final float heightChance;
        private final int maxHeight;

        private Rule(JsonObject json) {
            JsonObject inputJson = json.getAsJsonObject("input_predicate");
            JsonObject locationJson = json.getAsJsonObject("location_predicate");
            Map<String, String> properties = Collections.emptyMap();
            String block = null;
            switch (getType(inputJson)) {
                case "block_match":
                case "random_block_match":
                    block = getPath(inputJson.get("block"));
                    break;
                case "blockstate_match":
                    block = getPath(
                        inputJson.getAsJsonObject("block_state")
                            .get("id"));
                    properties = getProperties(inputJson.getAsJsonObject("block_state"));
                    break;
                case "always_true":
                    block = ANY;
                    break;
                case "tag_match":
                    if (!"doors".equals(getPath(inputJson.get("tag")))) {
                        throw new IllegalArgumentException("Unknown block tag in " + json);
                    }
                    break;
                default:
                    throw new IllegalArgumentException("Unknown predicate in " + json);
            }
            this.input = block;
            this.inputProperties = properties;
            this.probability = inputJson.has("probability") ? inputJson.get("probability")
                .getAsFloat() : 1.0F;
            this.location = "always_true".equals(getType(locationJson)) ? null : getPath(locationJson.get("block"));
            JsonObject position = json.getAsJsonObject("position_predicate");
            this.heightChance = position == null ? 0
                : position.get("max_chance")
                    .getAsFloat();
            this.maxHeight = position == null ? 0
                : position.get("max_dist")
                    .getAsInt();
            JsonElement state = json.get("output_state");
            this.output = state.isJsonPrimitive() ? TemplateBlock.parse(state.getAsString())
                : TemplateBlock.create(
                    state.getAsJsonObject()
                        .get("id")
                        .getAsString(),
                    getProperties(state.getAsJsonObject()));
        }

        private boolean matches(TemplateBlock block, Block current, int height, Random random) {
            if (this.heightChance > 0
                && random.nextFloat() > this.heightChance * Math.min((float) Math.abs(height) / this.maxHeight, 1))
                return false;
            return (this.input == null ? block.isDoor()
                : ANY.equals(this.input) || this.input.equals(block.name) && block.hasProperties(this.inputProperties))
                && (this.probability >= 1.0F || random.nextFloat() < this.probability)
                && (this.location == null || isLocation(current));
        }

        private boolean isLocation(Block current) {
            return "water".equals(this.location) ? current == Blocks.water || current == Blocks.flowing_water
                : "ice".equals(this.location) && current == Blocks.ice;
        }
    }

    private static final BlockRules EMPTY = new BlockRules();
    private static final Map<String, BlockRules> CACHE = new HashMap<String, BlockRules>();

    private final List<Rule> rules = new ArrayList<Rule>();

    private BlockRules() {}

    public static BlockRules get(String id) {
        if (NONE.equals(id)) {
            return EMPTY;
        }
        BlockRules rules = CACHE.get(id);
        if (rules == null) {
            rules = new BlockRules();
            for (JsonElement processor : JsonData.read("worldgen/processor_list/" + id)
                .getAsJsonArray("processors")) {
                for (JsonElement rule : processor.getAsJsonObject()
                    .getAsJsonArray("rules")) {
                    rules.rules.add(new Rule(rule.getAsJsonObject()));
                }
            }
            CACHE.put(id, rules);
        }
        return rules;
    }

    private static String getType(JsonObject predicate) {
        return getPath(predicate.get("predicate_type"));
    }

    private static String getPath(JsonElement id) {
        return JsonData.stripDomain(id.getAsString());
    }

    private static Map<String, String> getProperties(JsonObject state) {
        Map<String, String> properties = new HashMap<String, String>();
        if (state.has("properties")) {
            for (Map.Entry<String, JsonElement> property : state.getAsJsonObject("properties")
                .entrySet()) {
                properties.put(
                    property.getKey(),
                    property.getValue()
                        .getAsString());
            }
        }
        return properties;
    }

    /** The first matching rule decides; a position always gives the same result. */
    public TemplateBlock apply(TemplateBlock block, Block current, int x, int y, int z) {
        return this.apply(block, current, x, y, z, 0);
    }

    /** @param height above the start of the structure */
    public TemplateBlock apply(TemplateBlock block, Block current, int x, int y, int z, int height) {
        if (this.rules.isEmpty()) {
            return block;
        }
        Random random = new Random((long) (x * 3129871) ^ (long) z * 116129781L ^ (long) y);
        for (Rule rule : this.rules) {
            if (rule.matches(block, current, height, random)) {
                return rule.output;
            }
        }
        return block;
    }
}
