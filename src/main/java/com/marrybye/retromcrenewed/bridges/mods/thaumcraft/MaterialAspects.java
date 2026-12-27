package com.marrybye.retromcrenewed.bridges.mods.thaumcraft;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Aspects of the things that are found, not made. Everything else follows from the recipes, see {@link AspectRules}.
 *
 * <p>
 * The amounts are on the scale of Thaumcraft: an iron ingot has 4, a stone 2, a flower 3 and a pearl of the End 10.
 * What
 * grows on farms has at most one point of a rare aspect. {@code name@5} is only the variant with this damage value.
 */
public final class MaterialAspects {

    private static final Map<String, Map<String, Integer>> ALL = new LinkedHashMap<>();

    static {
        // Sea
        put("aqua 1 victus 1 terra 1", "coral_block");
        put("terra 1 perditio 1", "coral_block@5", "coral_block@6", "coral_block@7", "coral_block@8", "coral_block@9");
        put("aqua 1 victus 1", "coral_plant", "coral_fan");
        put(
            "perditio 1",
            "coral_plant@5",
            "coral_plant@6",
            "coral_plant@7",
            "coral_plant@8",
            "coral_plant@9",
            "coral_fan@5",
            "coral_fan@6",
            "coral_fan@7",
            "coral_fan@8",
            "coral_fan@9");
        put("herba 1 aqua 1", "kelp", "seagrass");
        put("herba 1 fames 1", "dried_kelp");
        put("aqua 1 lux 1 victus 1", "sea_pickle");
        put("vacuos 2 aqua 1 herba 1", "sponge");
        put("aqua 4 herba 1", "sponge@1");
        put("victus 2 aqua 1 bestia 1", "turtle_egg");
        put("tutamen 2 aqua 1", "turtle_scute");
        put("terra 1 aqua 1", "prismarine_shard");
        put("aqua 1 vitreus 1 lux 1", "prismarine_crystals");
        put("aqua 2 tutamen 1", "nautilus_shell");
        put("aqua 8 praecantatio 4 spiritus 2", "heart_of_the_sea");
        put("metallum 6 aqua 6 telum 4", "trident");
        put("metallum 8 vacuos 1 aqua 5 corpus 3 victus 1", "cod_bucket", "salmon_bucket", "tropical_fish_bucket");
        put("metallum 8 vacuos 1 aqua 5 corpus 2 venenum 2", "pufferfish_bucket");
        put("metallum 8 vacuos 1 aqua 5 bestia 2 victus 1", "axolotl_bucket");
        put("metallum 8 vacuos 1 aqua 5 bestia 1 victus 1", "tadpole_bucket");
        put("aqua 1 limus 1 victus 1", "frogspawn");
        // Stones and soils
        put("terra 2", "granite", "diorite", "andesite", "tuff", "calcite", "deepslate");
        put("terra 1 perditio 1", "cobbled_deepslate");
        put("terra 2 bestia 1 vinculum 1", "deepslate@1");
        put("terra 2 ignis 1", "scorched_stone", "blackstone", "basalt");
        put("terra 2 ignis 1 metallum 1 lucrum 1", "gilded_blackstone");
        put("terra 2 aqua 1", "mud");
        put("terra 1 herba 1", "rooted_dirt", "moss_block", "pale_moss_block");
        put("terra 2", "dirt_path");
        put("terra 1", "pointed_dripstone", "pointed_red_dripstone");
        put("terra 1 ignis 1", "brittle_crust");
        put("terra 1 ignis 1 perditio 1", "sulfur");
        put("terra 1 ignis 1", "sulfur_spike");
        put("ignis 1 perditio 1 vitreus 1", "sulfur_crystal");
        put("ignis 1 vitreus 1", "ember_crystal");
        put("terra 1 permutatio 1 venenum 1", "cinnabar");
        put("terra 1", "concrete");
        put("terra 1 vinculum 1 spiritus 1", "soul_soil");
        put("terra 2 ignis 2 tenebrae 1 praecantatio 1", "crying_obsidian");
        put("terra 1 herba 1 ignis 1", "crimson_nylium", "warped_nylium");
        put("terra 2 ignis 2", "magma_block");
        // Ice
        put("gelum 1", "icicle", "ice_ball");
        put("gelum 1 vitreus 1", "ice_crystal");
        put("gelum 2", "brittle_ice");
        put("gelum 3", "powder_snow");
        put("metallum 8 vacuos 1 gelum 3", "powder_snow_bucket");
        // Crystals and metals
        put("vitreus 1 sensus 1", "amethyst_shard");
        put("vitreus 1", "small_amethyst_bud", "medium_amethyst_bud");
        put("vitreus 2", "large_amethyst_bud");
        put("vitreus 4 sensus 4", "amethyst_cluster");
        put("vitreus 4 sensus 4 victus 1", "budding_amethyst");
        put("terra 1 ignis 1 metallum 1 lucrum 1", "nether_gold_ore");
        put("metallum 4 ignis 2 tutamen 2 terra 2", "ancient_debris");
        put("metallum 3 permutatio 1", "copper_ingot");
        put("tutamen 2 bestia 2", "copper_horse_armor");
        put("tutamen 8 bestia 2", "netherite_horse_armor");
        put("metallum 9 lucrum 6 sensus 2 aer 2", "bell");
        put("metallum 12 potentia 1 iter 2", "lodestone_compass");
        // Plants
        put("arbor 2", "mangrove_roots");
        put("herba 1", "hanging_roots", "bush", "red_shrub", "leaf_litter", "bamboo", "pale_hanging_moss");
        put("herba 1 perditio 1", "short_dry_grass", "tall_dry_grass");
        put("arbor 1 herba 2", "azalea", "azalea@1");
        put("herba 1 aer 1 sensus 1", "spore_blossom");
        put("herba 2 aqua 1", "big_dripleaf");
        put("herba 1 aqua 1", "small_dripleaf");
        put("herba 1 tenebrae 1 terra 1", "shelf_mushroom");
        put("herba 1 sensus 1", "pink_petals", "wildflowers");
        put("herba 1 victus 1 sensus 1", "cornflower", "lily_of_the_valley", "cactus_flower");
        put("herba 1 mortuus 2", "wither_rose");
        put("herba 1 lux 1", "firefly_bush");
        put("herba 1 sensus 1 tenebrae 1", "closed_eyeblossom");
        put("herba 1 sensus 1 lux 1", "open_eyeblossom");
        put("herba 2 praecantatio 1", "nether_wart_block", "warped_wart_block");
        put("herba 1 ignis 1", "crimson_fungus", "warped_fungus");
        put("herba 1", "crimson_roots", "warped_roots", "nether_sprouts", "weeping_vines", "twisting_vines");
        put("herba 1 lux 3", "shroomlight");
        put("herba 1 alienis 1", "chorus_plant");
        put("herba 1 alienis 1 iter 1", "chorus_flower");
        put("fames 1 alienis 1 iter 1", "chorus_fruit");
        put("alienis 1 iter 1", "popped_chorus_fruit");
        put("herba 1", "beetroot_seeds");
        put("arbor 1 limus 1", "resin_clump");
        put("arbor 4 victus 1 ordo 1", "bee_nest");
        put("ordo 1 limus 1", "honeycomb");
        // Food
        put("messis 1 fames 1", "beetroot", "sweet_berries");
        put("messis 1 fames 1 lux 1", "glow_berries");
        put("corpus 2 victus 1 bestia 1", "rabbit");
        put("corpus 3 victus 1 bestia 1", "mutton");
        put("corpus 2 fames 2 fabrico 1", "cooked_rabbit");
        put("corpus 3 fames 3 fabrico 1", "cooked_mutton");
        put("fames 2 limus 1 vacuos 1", "honey_bottle");
        // Drops of mobs and treasures
        put("motus 2 bestia 1", "rabbit_foot");
        put("pannus 1", "rabbit_hide");
        put("tutamen 1 bestia 1", "armadillo_scute");
        put("alienis 2 tutamen 2 vacuos 2", "shulker_shell");
        put("alienis 3 praecantatio 3 perditio 1", "dragon_breath");
        put("mortuus 4 spiritus 4 alienis 4 bestia 4", "dragon_head");
        put("mortuus 4 spiritus 4 lucrum 4", "piglin_head");
        put("victus 4 sano 4 spiritus 4 praecantatio 4", "totem_of_undying");
        put("volatus 8 aer 4 alienis 4", "elytra");
        put("cognitio 3 iter 2", "treasure_map", "explorer_map");
        put("cognitio 1", "loom_pattern");
        put("terra 2 ordo 2 fabrico 1", "armor_trim_smithing_template");
        put("terra 2 ordo 2 fabrico 1 ignis 1", "netherite_upgrade_smithing_template");
        put("aqua 1 perditio 2 praecantatio 2 alienis 1", "lingering_potion");
        put("telum 1 praecantatio 1", "tipped_arrow");
        // The four of a disc: three are the same for all, as in Thaumcraft
        put("sensus 4 aer 4 lucrum 4 alienis 4", "music_disc_otherside");
        put("sensus 4 aer 4 lucrum 4 ignis 4", "music_disc_pigstep", "music_disc_lava_chicken");
        put("sensus 4 aer 4 lucrum 4 terra 4", "music_disc_relic");
        put("sensus 4 aer 4 lucrum 4 machina 4", "music_disc_creator");
        put("sensus 4 aer 4 lucrum 4 ordo 4", "music_disc_creator_music_box");
        put("sensus 4 aer 4 lucrum 4 volatus 4", "music_disc_precipice");
        put("sensus 4 aer 4 lucrum 4 spiritus 4", "music_disc_tears");
        put("sensus 4 aer 4 lucrum 4 motus 4", "music_disc_bounce");
        put("sensus 4 aer 4 lucrum 4 gelum 4", "music_disc_flurry");
        // Lights, which would lose their light to the rounding
        put("lux 2 alienis 1", "end_rod");
        put("lux 1", "candle", "soul_torch", "copper_torch");
        put("metallum 3 lux 1", "lantern", "soul_lantern", "copper_lantern");
    }

    private MaterialAspects() {}

    public static Map<String, Map<String, Integer>> getAll() {
        return Collections.unmodifiableMap(ALL);
    }

    private static void put(String text, String... names) {
        String[] parts = text.split(" ");
        Map<String, Integer> aspects = new LinkedHashMap<>();
        for (int i = 0; i < parts.length; i += 2) aspects.put(parts[i], Integer.valueOf(parts[i + 1]));
        for (String name : names) ALL.put(name, Collections.unmodifiableMap(aspects));
    }
}
