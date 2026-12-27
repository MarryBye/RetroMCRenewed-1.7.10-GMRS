package com.marrybye.retromcrenewed.modules.village.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.gen.structure.StructureBoundingBox;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.marrybye.retromcrenewed.common.world.structure.Orientation;
import com.marrybye.retromcrenewed.modules.village.VillageModule;

/** Template pool of 26.4: the weighted choice of templates for the jigsaw blocks that name it. */
public final class TemplatePool {

    /** One choice of a pool. */
    public static final class Element {

        /** Name of the template or feature, or null for nothing. */
        public final String name;
        /** Trees, hay piles and similar decorations instead of a template. */
        public final boolean feature;
        public final String rules;
        /** Templates that are not rigid follow the ground column by column. */
        public final boolean rigid;
        public final int weight;

        Element(String name, boolean feature, String rules, boolean rigid, int weight) {
            this.name = name;
            this.feature = feature;
            this.rules = rules;
            this.rigid = rigid;
            this.weight = weight;
        }

        private static Element read(JsonObject json, int weight) {
            switch (JsonData.stripDomain(
                json.get("element_type")
                    .getAsString())) {
                case "empty_pool_element":
                    return new Element(null, false, BlockRules.NONE, true, weight);
                case "feature_pool_element":
                    return new Element(
                        JsonData.stripDomain(
                            json.get("feature")
                                .getAsString()),
                        true,
                        BlockRules.NONE,
                        true,
                        weight);
                default: {
                    JsonElement processors = json.get("processors");
                    return new Element(
                        JsonData.stripDomain(
                            json.get("location")
                                .getAsString()),
                        false,
                        processors.isJsonPrimitive() ? JsonData.stripDomain(processors.getAsString()) : BlockRules.NONE,
                        "rigid".equals(
                            json.get("projection")
                                .getAsString()),
                        weight);
                }
            }
        }

        public boolean isEmpty() {
            return this.name == null;
        }

        /** Jigsaw blocks in the order of the file. */
        public List<Jigsaw> getJigsaws(int x, int y, int z, int rotation) {
            List<Jigsaw> jigsaws = new ArrayList<Jigsaw>();
            if (this.feature) {
                jigsaws.add(Jigsaw.FEATURE.place(x, y, z, rotation));
            } else {
                for (Jigsaw jigsaw : StructureTemplate.get(this.name).jigsaws) {
                    jigsaws.add(jigsaw.place(x, y, z, rotation));
                }
            }
            return jigsaws;
        }

        public StructureBoundingBox getBox(int x, int y, int z, int rotation) {
            return this.feature ? new StructureBoundingBox(x, y, z, x, y, z)
                : TemplatePiece.getBox(this.name, x, y, z, rotation, Orientation.MIRROR_NONE);
        }
    }

    private static final Map<String, TemplatePool> CACHE = new HashMap<String, TemplatePool>();

    public final List<Element> elements = new ArrayList<Element>();
    private String fallback;
    private int maxHeight = -1;

    private TemplatePool() {}

    /** @param id name of the pool without its domain; {@code empty} is a pool without elements */
    public static TemplatePool get(String id) {
        TemplatePool pool = CACHE.get(id);
        if (pool == null) {
            pool = new TemplatePool();
            boolean isEmpty = "empty".equals(id);
            if (!isEmpty && !JsonData.exists("worldgen/template_pool/" + id)) {
                VillageModule.LOG.error("A structure uses the unknown template pool {}", id);
                isEmpty = true;
            }
            if (!isEmpty) {
                JsonObject json = JsonData.read("worldgen/template_pool/" + id);
                pool.fallback = JsonData.stripDomain(
                    json.get("fallback")
                        .getAsString());
                for (JsonElement entry : json.getAsJsonArray("elements")) {
                    pool.elements.add(
                        Element.read(
                            entry.getAsJsonObject()
                                .getAsJsonObject("element"),
                            entry.getAsJsonObject()
                                .get("weight")
                                .getAsInt()));
                }
            }
            CACHE.put(id, pool);
        }
        return pool;
    }

    /** Pool that is used where nothing of this one fits. */
    public TemplatePool getFallback() {
        return get(this.fallback != null ? this.fallback : "empty");
    }

    public int getTotalWeight() {
        int total = 0;
        for (Element element : this.elements) {
            total += element.weight;
        }
        return total;
    }

    /** Height of the highest template. */
    public int getMaxHeight() {
        if (this.maxHeight < 0) {
            this.maxHeight = 0;
            for (Element element : this.elements) {
                if (!element.isEmpty()) {
                    this.maxHeight = Math.max(
                        this.maxHeight,
                        element.getBox(0, 0, 0, 0)
                            .getYSize());
                }
            }
        }
        return this.maxHeight;
    }
}
