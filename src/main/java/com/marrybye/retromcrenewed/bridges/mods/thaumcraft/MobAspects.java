package com.marrybye.retromcrenewed.bridges.mods.thaumcraft;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Aspects of our mobs, on the scale of those that Thaumcraft gives to the mobs of 1.7.10. */
public final class MobAspects {

    private static final Map<String, Map<String, Integer>> EXACT = new HashMap<>();

    static {
        put("rabbit", of("bestia", 2, "motus", 2, "corpus", 1));
        put("killer_bunny", of("bestia", 3, "telum", 4, "mortuus", 2));
        put("bee", of("bestia", 2, "volatus", 2, "ordo", 2));
        put("camel", of("bestia", 4, "iter", 4, "terra", 2));
        put("armadillo", of("bestia", 3, "tutamen", 3, "terra", 2));
        put("frog", of("bestia", 2, "aqua", 2, "limus", 2));
        put("tadpole", of("bestia", 1, "aqua", 2, "victus", 1));
        put("axolotl", of("bestia", 2, "aqua", 3, "sano", 3));
        put("turtle", of("bestia", 3, "aqua", 3, "tutamen", 3));
        put("wandering_trader", of("humanus", 4, "lucrum", 3, "iter", 3));
        put("drowned", of("corpus", 3, "exanimis", 2, "aqua", 3));
        put("guardian", of("aqua", 4, "praecantatio", 3, "tutamen", 3, "telum", 2));
        put("elder_guardian", of("aqua", 8, "praecantatio", 6, "tutamen", 6, "spiritus", 4));
        put("piglin", of("humanus", 3, "lucrum", 3, "ignis", 2));
        put("piglin_brute", of("humanus", 4, "telum", 4, "lucrum", 3, "ignis", 2));
        put("hoglin", of("bestia", 4, "corpus", 3, "ignis", 2, "fames", 2));
        put("zoglin", of("bestia", 3, "exanimis", 3, "ignis", 2, "telum", 3));
        put("strider", of("bestia", 3, "ignis", 3, "iter", 3));
        put("happy_ghast", of("bestia", 4, "volatus", 4, "spiritus", 3, "aer", 3));
        put("shulker", of("alienis", 4, "tutamen", 4, "volatus", 2));
        put("endermite", of("alienis", 2, "bestia", 2, "iter", 1));
        put("creaking", of("arbor", 4, "tenebrae", 4, "spiritus", 3, "vinculum", 2));
        put("vex", of("spiritus", 3, "volatus", 3, "telum", 2));
        put("armor_stand", of("arbor", 3, "humanus", 1, "tutamen", 1));
        put("boat", of("arbor", 4, "iter", 3, "aqua", 2));
        put("chest_boat", of("arbor", 4, "iter", 3, "aqua", 2, "vacuos", 4));
        put("cushion", of("pannus", 2, "aer", 1));
        put("husk", of("corpus", 3, "exanimis", 2, "terra", 2, "fames", 2));
        put("mired", of("corpus", 3, "exanimis", 2, "aqua", 2, "terra", 1));
        put("frostbite", of("corpus", 3, "exanimis", 2, "gelum", 3));
        put("overgrown", of("corpus", 3, "exanimis", 2, "herba", 3));
        put("scorched", of("corpus", 3, "exanimis", 2, "ignis", 3));
        put("corroded", of("corpus", 3, "exanimis", 2, "venenum", 2, "perditio", 2));
        put("entangled", of("corpus", 3, "exanimis", 2, "herba", 2, "vinculum", 2));
        put("claybound", of("corpus", 3, "exanimis", 2, "terra", 3));
        put("petrified", of("corpus", 3, "exanimis", 2, "terra", 3, "tutamen", 2));
        put("parched", of("exanimis", 3, "telum", 2, "terra", 2));
        put("bogged", of("exanimis", 3, "telum", 2, "venenum", 2, "herba", 1));
        put("stray", of("exanimis", 3, "telum", 2, "gelum", 3));
        put("sprouted", of("exanimis", 3, "telum", 2, "herba", 3));
        put("charred", of("exanimis", 3, "telum", 2, "ignis", 3));
        put("caustic", of("exanimis", 3, "telum", 2, "venenum", 3));
        put("vinebound", of("exanimis", 3, "telum", 2, "herba", 2, "vinculum", 2));
        put("drifter", of("exanimis", 3, "telum", 2, "terra", 2, "aer", 1));
        put("calcified", of("exanimis", 3, "telum", 2, "terra", 3));
        put("thrown_trident", of("aqua", 4, "telum", 4, "motus", 2));
        put("ice_ball", of("gelum", 2, "motus", 1));
        put("shulker_bullet", of("alienis", 2, "volatus", 2, "motus", 2));
        put("evoker_fangs", of("praecantatio", 2, "telum", 3, "terra", 1));
        put("lingering_potion", of("aqua", 2, "praecantatio", 3, "aer", 2));
        put("area_effect_cloud", of("aer", 2, "praecantatio", 3));
        put("falling_stalactite", of("terra", 3, "motus", 2, "telum", 2));
        put("falling_tree", of("arbor", 4, "motus", 2));
    }

    private MobAspects() {}

    /** Empty for things that nobody can scan, like the seat of a boat. */
    public static Map<String, Integer> of(String name) {
        Map<String, Integer> exact = EXACT.get(name);
        if (exact != null) return exact;
        Map<String, Integer> out = new LinkedHashMap<>();
        if (name.endsWith("_pillager") || "pillager".equals(name)) {
            add(out, "humanus", 4, "telum", 3, "lucrum", 1);
        } else if (name.endsWith("_vindicator") || "vindicator".equals(name)) {
            add(out, "humanus", 4, "telum", 4, "instrumentum", 2);
        } else if (name.endsWith("_evoker") || "evoker".equals(name)) {
            add(out, "humanus", 4, "praecantatio", 4, "spiritus", 3);
        } else if (name.endsWith("_ravager") || "ravager".equals(name)) {
            add(out, "bestia", 6, "tutamen", 4, "telum", 4, "terra", 2);
        } else if (name.endsWith("_spider")) {
            add(out, "bestia", 3, "venenum", 2, "vinculum", 1);
        } else if (name.endsWith("_creeper")) {
            add(out, "ignis", 3, "perditio", 3, "herba", 1);
        } else if (name.endsWith("_enderman")) {
            add(out, "alienis", 4, "iter", 3, "tenebrae", 2);
        } else if (name.endsWith("_slime") || "sulfur_cube".equals(name)) {
            add(out, "limus", 3, "aqua", 2);
        } else if (name.contains("fish") || "cod".equals(name) || "salmon".equals(name)) {
            add(out, "bestia", 2, "aqua", 3);
            if (name.contains("puffer")) addAspect(out, "venenum", 2);
        } else if (name.contains("guardian")) {
            add(out, "aqua", 4, "praecantatio", 3, "tutamen", 3, "telum", 2);
        } else {
            return Collections.emptyMap();
        }

        // Biome modifier aspects for biome-specific mob variants.
        if (name.contains("sand") || name.contains("dune") || name.contains("desert") || name.contains("canyon")) {
            addAspect(out, "terra", 2);
        } else if (name.contains("bog") || name.contains("marsh") || name.contains("swamp") || name.contains("mud")) {
            addAspect(out, "aqua", 2);
            addAspect(out, "venenum", 1);
        } else if (name.contains("frost") || name.contains("frozen") || name.contains("ice") || name.contains("snow")) {
            addAspect(out, "gelum", 2);
        } else if (name.contains("moss") || name.contains("blooming")
            || name.contains("vine")
            || name.contains("jungle")) {
                addAspect(out, "herba", 2);
            } else if (name.contains("ember") || name.contains("magma") || name.contains("scorched")) {
                addAspect(out, "ignis", 2);
            } else if (name.contains("sulfur") || name.contains("acid") || name.contains("caustic")) {
                addAspect(out, "venenum", 2);
                addAspect(out, "perditio", 1);
            } else if (name.contains("dripstone") || name.contains("clay")) {
                addAspect(out, "terra", 2);
            }
        return out;
    }

    private static void put(String name, Map<String, Integer> aspects) {
        EXACT.put(name, aspects);
    }

    private static Map<String, Integer> of(Object... pairs) {
        Map<String, Integer> aspects = new LinkedHashMap<>();
        add(aspects, pairs);
        return aspects;
    }

    private static void add(Map<String, Integer> aspects, Object... pairs) {
        for (int i = 0; i < pairs.length; i += 2) addAspect(aspects, (String) pairs[i], (Integer) pairs[i + 1]);
    }

    private static void addAspect(Map<String, Integer> aspects, String aspect, int amount) {
        aspects.merge(aspect, amount, Integer::sum);
    }
}
