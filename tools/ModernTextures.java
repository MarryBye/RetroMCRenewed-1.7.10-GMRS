import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import javax.imageio.ImageIO;

/**
 * Builds the resource pack of the {@code textures} module: the textures of 26.4 under the names and in the layouts of
 * 1.7.10. Nothing is drawn here, the pixels are only copied and moved. Run it from the project folder with the client
 * jars of both versions: {@code java tools/ModernTextures.java <1.7.10 jar> <26.4 jar>}.
 */
public class ModernTextures {

    private static final Path OUT = Path.of("src/main/resources/modern_textures/assets/minecraft/textures");
    private static final String DARK_EFFECT = "src/main/resources/assets/retromcrenewed/textures/gui/sprites/container/inventory/"
        + "effect_background.png";
    private static final String ROOT = "assets/minecraft/textures/";
    private static final String[] COLORS = { "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
        "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black" };
    private static final String[] WOODS = { "oak", "spruce", "birch", "jungle", "acacia", "dark_oak" };

    private static ZipFile old;
    private static ZipFile modern;

    public static void main(String[] args) throws Exception {
        old = new ZipFile(args[0]);
        modern = new ZipFile(args[1]);
        List<String> missing = new ArrayList<>();
        copyAll("blocks", "block", blocks(), missing);
        copyAll("items", "item", items(), missing);
        slots();
        armor();
        copy("entity/enchanting_table_book", "entity/enchantment/enchanting_table_book");
        leaves();
        redstone();
        // The bed of 1.7.10 lies along the other axis.
        write("blocks/bed_feet_top", rotate(read("block/red_bed_foot_up")));
        write("blocks/bed_head_top", rotate(read("block/red_bed_head_up")));
        sign();
        for (String chest : new String[] { "normal", "trapped", "christmas" }) {
            write("entity/chest/" + chest, chest(chest));
            write("entity/chest/" + chest + "_double", doubleChest(chest));
        }
        write("entity/chest/ender", chest("ender"));
        own();
        strip("clock", 64);
        strip("compass", 32);
        gui();
        hud();
        maps();
        for (String name : new String[] { "pumpkinblur", "shadow", "underwater", "vignette", "unknown_pack" }) {
            copy("misc/" + name, "misc/" + name);
            keepMeta("misc/" + name);
        }
        System.out.println("Without a counterpart in 26.4: " + missing);
    }

    /** Copies every texture of a folder of 1.7.10 that 26.4 has under the same name or the one in the table. */
    private static void copyAll(String folder, String modernFolder, Map<String, String> names, List<String> missing)
        throws IOException {
        String prefix = ROOT + folder + "/";
        for (ZipEntry entry : Collections.list(old.entries())) {
            String path = entry.getName();
            if (!path.startsWith(prefix) || !path.endsWith(".png")) continue;
            String name = path.substring(prefix.length(), path.length() - 4);
            // The ocean module already has the water and the fish.
            if (name.startsWith("water_") || name.startsWith("fish_")) continue;
            String source = modernFolder + "/" + names.getOrDefault(name, name);
            if (modern.getEntry(ROOT + source + ".png") == null) missing.add(folder + "/" + name);
            else copy(folder + "/" + name, source);
        }
    }

    private static Map<String, String> blocks() {
        Map<String, String> names = new LinkedHashMap<>();
        for (String color : COLORS) {
            String name = oldColor(color);
            names.put("glass_" + name, color + "_stained_glass");
            names.put("glass_pane_top_" + name, color + "_stained_glass_pane_top");
            names.put("hardened_clay_stained_" + name, color + "_terracotta");
            names.put("wool_colored_" + name, color + "_wool");
        }
        for (String wood : WOODS) {
            String name = wood.equals("dark_oak") ? "big_oak" : wood;
            names.put("leaves_" + name, wood + "_leaves");
            names.put("log_" + name, wood + "_log");
            names.put("log_" + name + "_top", wood + "_log_top");
            names.put("planks_" + name, wood + "_planks");
            names.put("sapling_" + (wood.equals("dark_oak") ? "roofed_oak" : wood), wood + "_sapling");
        }
        for (int stage = 0; stage < 8; stage++) {
            for (String crop : new String[] { "wheat", "carrots", "potatoes", "nether_wart", "cocoa" }) {
                names.put(crop + "_stage_" + stage, crop + "_stage" + stage);
            }
        }
        for (String half : new String[] { "_bottom", "_top" }) {
            names.put("double_plant_fern" + half, "large_fern" + half);
            names.put("double_plant_grass" + half, "tall_grass" + half);
            names.put("double_plant_paeonia" + half, "peony" + half);
            names.put("double_plant_rose" + half, "rose_bush" + half);
            names.put("double_plant_sunflower" + half, "sunflower" + half);
            names.put("double_plant_syringa" + half, "lilac" + half);
        }
        for (String color : new String[] { "orange", "pink", "red", "white" }) {
            names.put("flower_tulip_" + color, color + "_tulip");
        }
        put(names, """
            anvil_base anvil
            anvil_top_damaged_0 anvil_top
            anvil_top_damaged_1 chipped_anvil_top
            anvil_top_damaged_2 damaged_anvil_top
            bed_feet_end red_bed_foot_south
            bed_feet_side red_bed_foot_west
            bed_feet_top red_bed_foot_up
            bed_head_end bed_head_north
            bed_head_side red_bed_head_west
            bed_head_top red_bed_head_up
            brick bricks
            cobblestone_mossy mossy_cobblestone
            command_block command_block_back
            comparator_off comparator
            deadbush dead_bush
            dirt_podzol_side podzol_side
            dirt_podzol_top podzol_top
            dispenser_front_horizontal dispenser_front
            door_iron_lower iron_door_bottom
            door_iron_upper iron_door_top
            door_wood_lower oak_door_bottom
            door_wood_upper oak_door_top
            double_plant_sunflower_back sunflower_back
            double_plant_sunflower_front sunflower_front
            dropper_front_horizontal dropper_front
            endframe_eye end_portal_frame_eye
            endframe_side end_portal_frame_side
            endframe_top end_portal_frame_top
            farmland_dry farmland
            farmland_wet farmland_moist
            fire_layer_0 fire_0
            fire_layer_1 fire_1
            flower_allium allium
            flower_blue_orchid blue_orchid
            flower_dandelion dandelion
            flower_houstonia azure_bluet
            flower_oxeye_daisy oxeye_daisy
            flower_rose poppy
            furnace_front_off furnace_front
            grass_side grass_block_side
            grass_side_overlay grass_block_side_overlay
            grass_side_snowed grass_block_snow
            grass_top grass_block_top
            hardened_clay terracotta
            ice_packed packed_ice
            itemframe_background item_frame
            melon_stem_connected attached_melon_stem
            melon_stem_disconnected melon_stem
            mob_spawner spawner
            mushroom_block_skin_brown brown_mushroom_block
            mushroom_block_skin_red red_mushroom_block
            mushroom_block_skin_stem mushroom_stem
            mushroom_brown brown_mushroom
            mushroom_red red_mushroom
            nether_brick nether_bricks
            noteblock note_block
            piston_top_normal piston_top
            portal nether_portal
            pumpkin_face_off carved_pumpkin
            pumpkin_face_on jack_o_lantern
            pumpkin_stem_connected attached_pumpkin_stem
            pumpkin_stem_disconnected pumpkin_stem
            quartz_block_chiseled chiseled_quartz_block
            quartz_block_chiseled_top chiseled_quartz_block_top
            quartz_block_lines quartz_pillar_side
            quartz_block_lines_top quartz_pillar_top
            quartz_ore nether_quartz_ore
            rail_activator activator_rail
            rail_activator_powered activator_rail_on
            rail_detector detector_rail
            rail_detector_powered detector_rail_on
            rail_golden powered_rail
            rail_golden_powered powered_rail_on
            rail_normal rail
            rail_normal_turned rail_corner
            redstone_lamp_off redstone_lamp
            redstone_torch_on redstone_torch
            reeds sugar_cane
            repeater_off repeater
            sandstone_carved chiseled_sandstone
            sandstone_normal sandstone
            sandstone_smooth cut_sandstone
            stone_slab_side smooth_stone_slab_side
            stone_slab_top smooth_stone
            stonebrick stone_bricks
            stonebrick_carved chiseled_stone_bricks
            stonebrick_cracked cracked_stone_bricks
            stonebrick_mossy mossy_stone_bricks
            tallgrass short_grass
            torch_on torch
            trapdoor oak_trapdoor
            trip_wire tripwire
            trip_wire_source tripwire_hook
            waterlily lily_pad
            web cobweb
            """);
        return names;
    }

    private static Map<String, String> items() {
        Map<String, String> names = new LinkedHashMap<>();
        for (String color : COLORS) names.put("dye_powder_" + oldColor(color), color + "_dye");
        for (String tool : new String[] { "axe", "hoe", "pickaxe", "shovel", "sword" }) {
            names.put("wood_" + tool, "wooden_" + tool);
            names.put("gold_" + tool, "golden_" + tool);
        }
        for (String armor : new String[] { "boots", "chestplate", "helmet", "leggings", "horse_armor" }) {
            names.put("gold_" + armor, "golden_" + armor);
        }
        for (String record : "11 13 blocks cat chirp far mall mellohi stal strad wait ward".split(" ")) {
            names.put("record_" + record, "music_disc_" + record);
        }
        put(names, """
            apple_golden golden_apple
            beef_cooked cooked_beef
            beef_raw beef
            boat oak_boat
            book_enchanted enchanted_book
            book_normal book
            book_writable writable_book
            book_written written_book
            bow_standby bow
            bucket_empty bucket
            bucket_lava lava_bucket
            bucket_milk milk_bucket
            bucket_water water_bucket
            carrot_golden golden_carrot
            chicken_cooked cooked_chicken
            chicken_raw chicken
            door_iron iron_door
            door_wood oak_door
            dye_powder_black ink_sac
            dye_powder_blue lapis_lazuli
            dye_powder_brown cocoa_beans
            dye_powder_white bone_meal
            fireball fire_charge
            fireworks firework_rocket
            fireworks_charge firework_star
            fireworks_charge_overlay firework_star_overlay
            fishing_rod_uncast fishing_rod
            map_empty map
            map_filled filled_map
            melon melon_slice
            melon_speckled glistering_melon_slice
            minecart_chest chest_minecart
            minecart_command_block command_block_minecart
            minecart_furnace furnace_minecart
            minecart_hopper hopper_minecart
            minecart_normal minecart
            minecart_tnt tnt_minecart
            netherbrick nether_brick
            porkchop_cooked cooked_porkchop
            porkchop_raw porkchop
            potato_baked baked_potato
            potato_poisonous poisonous_potato
            potion_bottle_drinkable potion
            potion_bottle_empty glass_bottle
            potion_bottle_splash splash_potion
            redstone_dust redstone
            reeds sugar_cane
            seeds_melon melon_seeds
            seeds_pumpkin pumpkin_seeds
            seeds_wheat wheat_seeds
            sign oak_sign
            slimeball slime_ball
            spider_eye_fermented fermented_spider_eye
            """);
        return names;
    }

    private static void put(Map<String, String> names, String table) {
        table.lines()
            .map(line -> line.split(" "))
            .forEach(pair -> names.put(pair[0], pair[1]));
    }

    private static String oldColor(String color) {
        return color.equals("light_gray") ? "silver" : color;
    }

    private static void slots() throws IOException {
        for (String armor : new String[] { "boots", "chestplate", "helmet", "leggings" }) {
            copy("items/empty_armor_slot_" + armor, "gui/sprites/container/slot/" + armor);
        }
    }

    /** What players and mobs wear. */
    private static void armor() throws IOException {
        for (String material : new String[] { "chainmail", "diamond", "gold", "iron", "leather" }) {
            copy("models/armor/" + material + "_layer_1", "entity/equipment/humanoid/" + material);
            copy("models/armor/" + material + "_layer_2", "entity/equipment/humanoid_leggings/" + material);
        }
        copy("models/armor/leather_layer_1_overlay", "entity/equipment/humanoid/leather_overlay");
        copy("models/armor/leather_layer_2_overlay", "entity/equipment/humanoid_leggings/leather_overlay");
    }

    /** The leaves of the fast graphics, with the colour that 26.4 puts into the gaps ({@code dark_cutout}). */
    private static void leaves() throws IOException {
        for (String wood : WOODS) {
            write("blocks/leaves_" + (wood.equals("dark_oak") ? "big_oak" : wood) + "_opaque", opaqueLeaves(wood));
        }
    }

    private static BufferedImage opaqueLeaves(String wood) throws IOException {
        BufferedImage leaves = read("block/" + wood + "_leaves");
        int darkest = 0;
        int least = Integer.MAX_VALUE;
        for (int x = 0; x < leaves.getWidth(); x++) {
            for (int y = 0; y < leaves.getHeight(); y++) {
                int color = leaves.getRGB(x, y);
                int brightness = (color >> 16 & 255) + (color >> 8 & 255) + (color & 255);
                if (color >>> 24 != 0 && brightness < least) {
                    least = brightness;
                    darkest = color;
                }
            }
        }
        int gap = (darkest >> 16 & 255) * 3 / 4 << 16 | (darkest >> 8 & 255) * 3 / 4 << 8 | (darkest & 255) * 3 / 4;
        for (int x = 0; x < leaves.getWidth(); x++) {
            for (int y = 0; y < leaves.getHeight(); y++) {
                int color = leaves.getRGB(x, y);
                leaves.setRGB(x, y, 0xFF000000 | (color >>> 24 == 0 ? gap : color));
            }
        }
        return leaves;
    }

    /** The sign of 26.4 is a block model, see {@code template_sign_rot_0}; 1.7.10 has the sides of two boxes. */
    private static void sign() throws IOException {
        BufferedImage from = read("block/oak_sign");
        BufferedImage to = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
        int[][] parts = {
            // Board: top, bottom, west, south, east, north.
            { 0, 0, 24, 2, 2, 0 }, { 0, 28, 24, 2, 26, 0 }, { 24, 16, 2, 12, 0, 2 }, { 0, 2, 24, 12, 2, 2 },
            { 24, 2, 2, 12, 26, 2 }, { 0, 16, 24, 12, 28, 2 },
            // Post, whose top is hidden.
            { 28, 30, 2, 2, 4, 14 }, { 30, 16, 2, 14, 0, 16 }, { 28, 0, 2, 14, 2, 16 }, { 30, 0, 2, 14, 4, 16 },
            { 28, 16, 2, 14, 6, 16 } };
        for (int[] part : parts) {
            move(from, part[0], part[1], part[2], part[3], to, part[4], part[5], false);
        }
        write("entity/sign", to);
    }

    /** Boxes of a chest: position in the texture, width, height and depth. */
    private static final int[][] CHEST = { { 0, 0, 14, 5, 14 }, { 0, 19, 14, 10, 14 }, { 0, 0, 2, 4, 1 } };

    /** Since 1.15 the boxes of chests stand on their head: every side is turned and the front is at the back. */
    private static BufferedImage chest(String name) throws IOException {
        BufferedImage from = read("entity/chest/" + name);
        BufferedImage to = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        for (int[] box : CHEST) {
            int u = box[0];
            int v = box[1];
            int width = box[2];
            int height = box[3];
            int depth = box[4];
            move(from, u + depth + width, v, width, depth, to, u + depth, v, true);
            move(from, u + depth, v, width, depth, to, u + depth + width, v, true);
            turn(from, u, v + depth, depth, height, to, u);
            turn(from, u + 2 * depth + width, v + depth, width, height, to, u + depth);
            turn(from, u + depth + width, v + depth, depth, height, to, u + depth + width);
            turn(from, u + depth, v + depth, width, height, to, u + 2 * depth + width);
        }
        return to;
    }

    /** 26.4 has one texture for each half. */
    private static BufferedImage doubleChest(String name) throws IOException {
        BufferedImage left = read("entity/chest/" + name + "_left");
        BufferedImage right = read("entity/chest/" + name + "_right");
        BufferedImage to = new BufferedImage(128, 64, BufferedImage.TYPE_INT_ARGB);
        for (int[] box : CHEST) {
            int u = box[0];
            int v = box[1];
            int half = box[2] == 2 ? 1 : 15;
            int height = box[3];
            int depth = box[4];
            int width = 2 * half;
            for (int i = 0; i < 2; i++) {
                BufferedImage top = i == 0 ? right : left;
                move(top, u + depth + half, v, half, depth, to, u + depth + i * half, v, true);
                move(top, u + depth, v, half, depth, to, u + depth + width + i * half, v, true);
                turn(top, u + 2 * depth + half, v + depth, half, height, to, u + depth + i * half);
                BufferedImage back = i == 0 ? left : right;
                turn(back, u + depth, v + depth, half, height, to, u + 2 * depth + width + i * half);
            }
            turn(right, u, v + depth, depth, height, to, u);
            turn(left, u + depth + half, v + depth, depth, height, to, u + depth + width);
        }
        return to;
    }

    /** Copies a part of a texture, upside down if wanted. */
    private static void move(BufferedImage from, int x, int y, int width, int height, BufferedImage to, int toX,
        int toY, boolean flip) {
        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                to.setRGB(toX + column, toY + (flip ? height - 1 - row : row), from.getRGB(x + column, y + row));
            }
        }
    }

    /** Copies a part of a texture turned by 180 degrees into the same rows. */
    private static void turn(BufferedImage from, int x, int y, int width, int height, BufferedImage to, int toX) {
        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                to.setRGB(toX + width - 1 - column, y + height - 1 - row, from.getRGB(x + column, y + row));
            }
        }
    }

    /**
     * Textures that 1.7.10 has no file for: the spawn eggs, the bed as an item, the menu of game modes, the second
     * hand and the font.
     */
    private static void own() throws IOException {
        Path assets = Path.of("src/main/resources/assets/retromcrenewed/textures");
        String list = Files.readString(Path.of("src/main/java/com/marrybye/retromcrenewed/common/item/SpawnEggIcons.java"));
        Matcher names = Pattern.compile("\"([a-z_]+ [a-z_ ]+)\"")
            .matcher(list.substring(list.indexOf("MOBS ="), list.indexOf(";", list.indexOf("MOBS ="))));
        while (names.find()) {
            for (String mob : names.group(1)
                .trim()
                .split(" ")) {
                // tools/SpawnEggs.java paints the others.
                if (modern.getEntry(ROOT + "item/" + mob + "_spawn_egg.png") == null) continue;
                write(assets, "items/" + mob + "_spawn_egg", read("item/" + mob + "_spawn_egg"));
            }
        }
        for (String part : "foot_east foot_south foot_up foot_west head_east head_up head_west".split(" ")) {
            write(assets, "blocks/red_bed_" + part, read("block/red_bed_" + part));
        }
        for (String name : new String[] { "container/gamemode_switcher", "sprites/gamemode_switcher/slot",
            "sprites/gamemode_switcher/selection", "sprites/hud/hotbar_offhand_left", "container/inventory",
            "container/creative_inventory/tab_inventory" }) {
            write(assets, "gui/" + name, read("gui/" + name));
        }
        write(assets, "items/empty_slot_shield", read("gui/sprites/container/slot/shield"));
        for (String name : ("iron_nugget copper_ingot copper_nugget netherite_scrap netherite_ingot "
            + "netherite_upgrade_smithing_template white_dye blue_dye brown_dye black_dye armor_stand "
            + "dragon_breath lingering_potion tipped_arrow_head tipped_arrow_base spectral_arrow "
            + "spruce_boat birch_boat jungle_boat acacia_boat dark_oak_boat mangrove_boat oak_chest_boat "
            + "spruce_chest_boat birch_chest_boat jungle_chest_boat acacia_chest_boat dark_oak_chest_boat "
            + "mangrove_chest_boat music_disc_otherside music_disc_pigstep "
            + "music_disc_relic music_disc_creator music_disc_creator_music_box music_disc_precipice "
            + "music_disc_tears music_disc_lava_chicken music_disc_bounce music_disc_flurry").split(" ")) {
            write(assets, "items/" + name, read("item/" + name));
        }
        for (String mob : new String[] { "armorstand/armorstand", "projectiles/arrow_tipped", "projectiles/arrow_spectral",
            "piglin/piglin", "piglin/piglin_baby", "piglin/piglin_brute", "piglin/zombified_piglin",
            "piglin/zombified_piglin_baby", "hoglin/hoglin", "hoglin/hoglin_baby", "hoglin/zoglin",
            "hoglin/zoglin_baby", "strider/strider", "strider/strider_baby", "strider/strider_cold",
            "strider/strider_cold_baby", "ghast/happy_ghast", "ghast/happy_ghast_baby",
            "boat/oak", "boat/spruce", "boat/birch", "boat/jungle", "boat/acacia", "boat/dark_oak", "boat/mangrove",
            "chest_boat/oak", "chest_boat/spruce", "chest_boat/birch", "chest_boat/jungle", "chest_boat/acacia",
            "chest_boat/dark_oak", "chest_boat/mangrove" }) {
            write(assets, "entity/" + mob, read("entity/" + mob));
        }
        for (String block : ("bone_block_side bone_block_top nether_gold_ore ancient_debris_side ancient_debris_top netherite_block blackstone "
            + "blackstone_top gilded_blackstone polished_blackstone polished_blackstone_bricks "
            + "cracked_polished_blackstone_bricks chiseled_polished_blackstone basalt_side basalt_top "
            + "polished_basalt_side polished_basalt_top smooth_basalt red_nether_bricks "
            + "chiseled_nether_bricks cracked_nether_bricks quartz_bricks nether_wart_block "
            + "warped_wart_block shroomlight crimson_planks crimson_stem crimson_stem_top "
            + "stripped_crimson_stem stripped_crimson_stem_top "
            + "crimson_trapdoor crimson_sign crimson_nylium crimson_nylium_side crimson_fungus "
            + "crimson_roots warped_planks warped_stem warped_stem_top stripped_warped_stem "
            + "stripped_warped_stem_top warped_trapdoor "
            + "warped_sign warped_nylium warped_nylium_side warped_fungus warped_roots nether_sprouts "
            + "end_stone_bricks purpur_block purpur_pillar_side purpur_pillar_top chorus_plant chorus_flower "
            + "chorus_flower_dead end_rod weeping_vines weeping_vines_plant twisting_vines twisting_vines_plant soul_soil "
            + "soul_fire_0 soul_fire_1 soul_torch soul_lantern soul_campfire_fire "
            + "soul_campfire_log_lit crying_obsidian respawn_anchor_bottom respawn_anchor_side0 "
            + "respawn_anchor_side1 respawn_anchor_side2 respawn_anchor_side3 respawn_anchor_side4 "
            + "respawn_anchor_top respawn_anchor_top_off lodestone_side lodestone_top iron_chain").split(" ")) {
            copyOwn(assets, "blocks/" + block, "block/" + block);
        }
        for (String wood : new String[] { "crimson", "warped" }) {
            write(assets, "blocks/" + wood + "_door_upper", read("block/" + wood + "_door_top"));
            write(assets, "blocks/" + wood + "_door_lower", read("block/" + wood + "_door_bottom"));
        }
        // Items that show the texture of their block.
        for (String plant : "crimson_fungus warped_fungus crimson_roots warped_roots weeping_vines".split(" ")) {
            write(assets, "items/" + plant, read("block/" + plant));
        }
        write(assets, "items/twisting_vines", read("block/twisting_vines_plant"));
        for (String item : ("shulker_shell elytra elytra_broken crossbow_firework end_crystal chorus_fruit popped_chorus_fruit nether_sprouts iron_chain soul_lantern soul_campfire crimson_door warped_door "
            + "crimson_sign warped_sign warped_fungus_on_a_stick").split(" ")) {
            write(assets, "items/" + item, read("item/" + item));
        }
        for (int i = 0; i < 32; ++i) {
            String frame = "compass_" + (i < 10 ? "0" : "") + i;
            write(assets, "items/" + frame, read("item/" + frame));
        }
        for (String sign : new String[] { "crimson", "warped" }) {
            write(assets, "gui/signs/" + sign, read("gui/signs/" + sign));
        }
        for (String particle : ("glitter_0 glitter_1 glitter_2 glitter_3 glitter_4 glitter_5 glitter_6 "
            + "glitter_7 soul_fire_flame drip_hang drip_fall drip_land generic_0 generic_1 generic_2 "
            + "generic_3 generic_4 generic_5 generic_6 generic_7").split(" ")) {
            write(assets, "blocks/particle/" + particle, read("particle/" + particle));
        }
        for (String color : ("white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown "
            + "green red black").split(" ")) {
            write(assets, "blocks/" + color + "_shulker_box", read("block/" + color + "_shulker_box"));
            write(assets, "entity/shulker/shulker_" + color, read("entity/shulker/shulker_" + color));
        }
        write(assets, "blocks/shulker_box", read("block/shulker_box"));
        write(assets, "entity/shulker/shulker", read("entity/shulker/shulker"));
        write(assets, "entity/shulker/spark", read("entity/shulker/spark"));
        copper(assets);
        nature(assets);
        shapePatterns(assets);
        for (String item : ("rabbit cooked_rabbit rabbit_stew rabbit_foot rabbit_hide mutton cooked_mutton honeycomb "
            + "honey_bottle").split(" ")) {
            write(assets, "items/" + item, read("item/" + item));
        }
        for (String block : ("bee_nest_bottom bee_nest_front bee_nest_front_honey bee_nest_side bee_nest_top "
            + "beehive_end beehive_front beehive_front_honey beehive_side honey_block_bottom honey_block_side "
            + "honey_block_top honeycomb_block").split(" ")) {
            write(assets, "blocks/" + block, read("block/" + block));
        }
        for (String age : new String[] { "", "_baby" }) {
            for (String rabbit : "black brown caerbannog gold salt toast white white_splotched".split(" ")) {
                write(assets, "entity/rabbit/rabbit_" + rabbit + age, read("entity/rabbit/rabbit_" + rabbit + age));
            }
            for (String bee : new String[] { "bee", "bee_angry", "bee_nectar", "bee_angry_nectar" }) {
                write(assets, "entity/bee/" + bee + age, read("entity/bee/" + bee + age));
            }
        }
        mobs(assets);
        write(assets, "entity/endermite/endermite", read("entity/endermite/endermite"));
        write(assets, "entity/enderdragon/dragon_fireball", read("entity/enderdragon/dragon_fireball"));
        write(assets, "entity/elytra", read("entity/equipment/wings/elytra"));
        write(assets, "environment/end_flash", read("environment/celestial/end_flash"));
        write(assets, "entity/end_gateway_beam", read("entity/end_portal/end_gateway_beam"));
        for (String color : ("white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green "
            + "red black").split(" ")) {
            write(assets, "entity/ghast/" + color + "_harness", read("entity/equipment/happy_ghast_body/" + color + "_harness"));
            write(assets, "items/" + color + "_harness", read("item/" + color + "_harness"));
        }
        for (int hydration = 0; hydration < 4; ++hydration) {
            for (String side : "bottom east north south tentacles top west".split(" ")) {
                String name = "dried_ghast_hydration_" + hydration + "_" + side;
                write(assets, "blocks/" + name, read("block/" + name));
            }
        }
        write(assets, "entity/strider/strider_saddle", read("entity/equipment/strider_saddle/saddle"));
        for (String effect : new String[] { "glowing", "levitation", "slow_falling" }) {
            write(assets, "mob_effect/" + effect, read("mob_effect/" + effect));
        }
        for (String metal : new String[] { "copper", "netherite" }) {
            for (String kind : "sword shovel pickaxe axe hoe helmet chestplate leggings boots".split(" ")) {
                write(assets, "items/" + metal + "_" + kind, read("item/" + metal + "_" + kind));
            }
            write(assets, "models/armor/" + metal + "_layer_1", read("entity/equipment/humanoid/" + metal));
            write(assets, "models/armor/" + metal + "_layer_2", read("entity/equipment/humanoid_leggings/" + metal));
        }
        write(assets, "gui/container/smithing", read("gui/container/smithing"));
        write(assets, "gui/sprites/container/smithing/error", read("gui/sprites/container/smithing/error"));
        for (String slot : ("smithing_template_netherite_upgrade ingot sword shovel pickaxe axe hoe helmet chestplate "
            + "leggings boots").split(" ")) {
            write(assets, "gui/sprites/container/slot/" + slot, read("gui/sprites/container/slot/" + slot));
        }
        write(assets, "gui/tab_header_background", read("gui/tab_header_background"));
        write(assets, "misc/unknown_server", read("misc/unknown_server"));
        for (String sprite : ("widget/tab widget/tab_highlighted widget/tab_selected widget/tab_selected_highlighted "
            + "world_list/join world_list/join_highlighted world_list/error world_list/error_highlighted "
            + "server_list/join server_list/join_highlighted server_list/move_up server_list/move_up_highlighted "
            + "server_list/move_down server_list/move_down_highlighted tooltip/background tooltip/frame").split(" ")) {
            write(assets, "gui/sprites/" + sprite, read("gui/sprites/" + sprite));
        }
        write(assets, "font/accented", read("font/accented"));
        write(assets, "font/ascii", read("font/ascii"));
        write(assets, "font/nonlatin_european", read("font/nonlatin_european"));
    }

    /** What the models of 26.4 need for mobs that 1.7.10 has too. Animals with own looks are in {@code AnimalTextures}. */
    private static void mobs(Path assets) throws IOException {
        for (String mob : ("cow/mooshroom_red cow/mooshroom_red_baby sheep/sheep_wool_baby sheep/sheep_wool_undercoat "
            + "wolf/wolf_baby wolf/wolf_tame_baby wolf/wolf_angry_baby wolf/wolf_collar_baby cat/ocelot_baby "
            + "cat/cat_black_baby cat/cat_red_baby cat/cat_siamese_baby zombie/zombie_baby zombie/husk_baby "
            + "zombie/frostbite_baby zombie/drowned_baby zombie/drowned_outer_layer_baby villager/villager_baby "
            + "zombie_villager/zombie_villager_baby equipment/pig_saddle/saddle equipment/horse_saddle/saddle "
            + "equipment/donkey_saddle/saddle equipment/mule_saddle/saddle equipment/zombie_horse_saddle/saddle "
            + "equipment/skeleton_horse_saddle/saddle").split(" ")) {
            write(assets, "entity/" + mob, read("entity/" + mob));
        }
        for (String biome : "desert jungle plains savanna snow swamp taiga".split(" ")) {
            write(assets, "entity/villager/baby/" + biome, read("entity/villager/baby/" + biome));
            write(assets, "entity/zombie_villager/baby/" + biome, read("entity/zombie_villager/baby/" + biome));
        }
        for (String age : new String[] { "", "_baby" }) {
            for (String horse : ("donkey mule horse_white horse_creamy horse_chestnut horse_brown horse_black horse_gray "
                + "horse_darkbrown horse_zombie horse_skeleton horse_markings_white horse_markings_whitefield "
                + "horse_markings_whitedots horse_markings_blackdots").split(" ")) {
                write(assets, "entity/horse/" + horse + age, read("entity/horse/" + horse + age));
            }
        }
        for (String armor : "iron gold diamond copper netherite".split(" ")) {
            write(assets, "entity/equipment/horse_body/" + armor, read("entity/equipment/horse_body/" + armor));
        }
        for (String armor : "leather leather_overlay chainmail iron gold diamond copper netherite turtle_scute"
            .split(" ")) {
            write(assets, "entity/equipment/humanoid_baby/" + armor, read("entity/equipment/humanoid_baby/" + armor));
        }
    }

    /** 1.7.10 has one texture for a line and one for the cross of two lines, 26.4 a dot and one line per direction. */
    private static void redstone() throws IOException {
        BufferedImage cross = read("block/redstone_dust_dot");
        Graphics2D graphics = cross.createGraphics();
        graphics.drawImage(read("block/redstone_dust_line0"), 0, 0, null);
        graphics.drawImage(rotate(read("block/redstone_dust_line1")), 0, 0, null);
        graphics.dispose();
        write("blocks/redstone_dust_cross", cross);
        write("blocks/redstone_dust_line", rotate(read("block/redstone_dust_line0")));
        copy("blocks/redstone_dust_cross_overlay", "block/redstone_dust_overlay");
        copy("blocks/redstone_dust_line_overlay", "block/redstone_dust_overlay");
    }

    /**
     * The screens. 26.4 has the same panels, but a file for every button, arrow and icon on them, which belong into the
     * sheets of 1.7.10. The rest of the sheets stays, because some slots are at other places in 26.4.
     */
    private static void gui() throws IOException {
        BufferedImage sheet = readOld("gui/widgets");
        put(sheet, "hud/hotbar", 0, 0);
        clear(sheet, 0, 22, 24, 24);
        put(sheet, "hud/hotbar_selection", 0, 22);
        put(sheet, "widget/button_disabled", 0, 46);
        put(sheet, "widget/button", 0, 66);
        put(sheet, "widget/button_highlighted", 0, 86);
        for (int hovered = 0; hovered < 2; hovered++) {
            clear(sheet, 0, 106 + 20 * hovered, 20, 20);
            BufferedImage button = read("gui/sprites/widget/button" + (hovered == 0 ? "" : "_highlighted"));
            blend(sheet, slice(button, 20, 20, 3), 0, 106 + 20 * hovered);
            blend(sheet, read("gui/sprites/icon/language"), 2, 108 + 20 * hovered);
        }
        write("gui/widgets", sheet);

        sheet = readOld("gui/book");
        put(sheet, "widget/page_forward", 0, 192);
        put(sheet, "widget/page_forward_highlighted", 23, 192);
        put(sheet, "widget/page_backward", 0, 205);
        put(sheet, "widget/page_backward_highlighted", 23, 205);
        write("gui/book", sheet);

        sheet = readOld("gui/resource_packs");
        String[] buttons = { "select", "unselect", "move_down", "move_up" };
        for (int index = 0; index < buttons.length; index++) {
            put(sheet, "transferable_list/" + buttons[index], 32 * index, 0);
            put(sheet, "transferable_list/" + buttons[index] + "_highlighted", 32 * index, 32);
        }
        write("gui/resource_packs", sheet);

        sheet = readOld("gui/achievement/achievement_background");
        put(sheet, "advancements/task_frame_unobtained", 0, 202);
        put(sheet, "advancements/challenge_frame_unobtained", 26, 202);
        put(sheet, "toast/advancement", 96, 202);
        write("gui/achievement/achievement_background", sheet);

        containers();
        logo();
        for (String name : new String[] { "menu_background", "menu_list_background", "inworld_menu_background",
            "inworld_menu_list_background", "header_separator", "footer_separator", "inworld_header_separator",
            "inworld_footer_separator", "title/edition", "sprites/widget/slider", "sprites/widget/slider_handle",
            "sprites/widget/slider_handle_highlighted", "sprites/widget/text_field",
            "sprites/widget/text_field_highlighted", "sprites/widget/scroller", "sprites/widget/scroller_background",
            "sprites/container/slot_highlight_back", "sprites/container/slot_highlight_front" }) {
            copy("gui/" + name, "gui/" + name);
        }
    }

    private static void containers() throws IOException {
        for (String name : new String[] { "crafting_table", "dispenser", "generic_54", "hopper",
            "creative_inventory/tab_items", "creative_inventory/tab_item_search" }) {
            copy("gui/container/" + name, "gui/container/" + name);
        }

        BufferedImage sheet = readOld("gui/container/anvil");
        put(sheet, "container/anvil/text_field", 0, 166);
        put(sheet, "container/anvil/text_field_disabled", 0, 182);
        put(sheet, "container/anvil/error", 176, 0);
        write("gui/container/anvil", sheet);

        sheet = readOld("gui/container/beacon");
        put(sheet, "container/beacon/button", 0, 219);
        put(sheet, "container/beacon/button_selected", 22, 219);
        put(sheet, "container/beacon/button_disabled", 44, 219);
        put(sheet, "container/beacon/button_highlighted", 66, 219);
        put(sheet, "container/beacon/confirm", 90, 220);
        put(sheet, "container/beacon/cancel", 112, 220);
        write("gui/container/beacon", sheet);

        sheet = readOld("gui/container/brewing_stand");
        put(sheet, "container/brewing_stand/brew_progress", 176, 0);
        put(sheet, "container/brewing_stand/bubbles", 185, 0);
        for (int[] slot : new int[][] { { 56, 46 }, { 79, 53 }, { 102, 46 } }) {
            put(sheet, "container/slot", slot[0] - 1, slot[1] - 1);
            blend(sheet, read("gui/sprites/container/slot/potion"), slot[0], slot[1]);
        }
        write("gui/container/brewing_stand", sheet);

        sheet = readOld("gui/container/enchanting_table");
        put(sheet, "container/enchanting_table/enchantment_slot", 0, 166);
        put(sheet, "container/enchanting_table/enchantment_slot_disabled", 0, 185);
        put(sheet, "container/enchanting_table/enchantment_slot_highlighted", 0, 204);
        write("gui/container/enchanting_table", sheet);

        sheet = readOld("gui/container/furnace");
        put(sheet, "container/furnace/lit_progress", 176, 0);
        put(sheet, "container/furnace/burn_progress", 176, 14);
        write("gui/container/furnace", sheet);

        sheet = readOld("gui/container/horse");
        put(sheet, "container/horse/chest_slots", 0, 166);
        put(sheet, "container/slot", 7, 17);
        blend(sheet, read("gui/sprites/container/slot/saddle"), 8, 18);
        put(sheet, "container/slot", 0, 220);
        blend(sheet, read("gui/sprites/container/slot/horse_armor"), 1, 221);
        write("gui/container/horse", sheet);

        sheet = readOld("gui/container/inventory");
        clear(sheet, 0, 166, 140, 32);
        // The game draws 140 pixels, but only 120 fit beside the window. The dark tile is that of 1.21.
        blend(sheet, slice(ImageIO.read(new File(DARK_EFFECT)), 120, 32, 4), 0, 166);
        String[] effects = { "speed 0 0", "slowness 1 0", "haste 2 0", "mining_fatigue 3 0", "strength 4 0",
            "weakness 5 0", "poison 6 0", "regeneration 7 0", "invisibility 0 1", "hunger 1 1", "jump_boost 2 1",
            "nausea 3 1", "night_vision 4 1", "blindness 5 1", "resistance 6 1", "fire_resistance 7 1",
            "water_breathing 0 2", "wither 1 2", "absorption 2 2" };
        for (String effect : effects) {
            String[] parts = effect.split(" ");
            int x = 18 * Integer.parseInt(parts[1]);
            int y = 198 + 18 * Integer.parseInt(parts[2]);
            clear(sheet, x, y, 18, 18);
            blend(sheet, read("mob_effect/" + parts[0]), x, y);
        }
        write("gui/container/inventory", sheet);

        sheet = readOld("gui/container/stats_icons");
        String[] icons = { "header 0 0", "header 0 18", "sort_down 18 0", "sort_up 36 0", "item_crafted 18 18",
            "item_used 36 18", "block_mined 54 18", "item_broken 72 18" };
        for (String icon : icons) {
            String[] parts = icon.split(" ");
            put(sheet, "statistics/" + parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
        }
        write("gui/container/stats_icons", sheet);

        sheet = readOld("gui/container/creative_inventory/tabs");
        put(sheet, "container/creative_inventory/scroller", 232, 0);
        put(sheet, "container/creative_inventory/scroller_disabled", 244, 0);
        String[] rows = { "top_unselected", "top_selected", "bottom_unselected", "bottom_selected" };
        for (int row = 0; row < rows.length; row++) {
            for (int column = 0; column < 6; column++) {
                // 26.4 has seven tabs in a row, which are two pixels narrower.
                int number = column == 5 ? 7 : column + 1;
                BufferedImage tab = read("gui/sprites/container/creative_inventory/tab_" + rows[row] + "_" + number);
                for (int y = 0; y < 32; y++) {
                    for (int x = 0; x < 28; x++) {
                        int from = x < 13 ? x : Math.max(13, x - 2);
                        sheet.setRGB(28 * column + x, 32 * row + y, tab.getRGB(from, y));
                    }
                }
            }
        }
        write("gui/container/creative_inventory/tabs", sheet);
    }

    /** Two halves below each other, 155 wide with a line between them, here with four pixels for every one. */
    private static void logo() throws IOException {
        BufferedImage logo = read("gui/title/minecraft");
        BufferedImage sheet = new BufferedImage(1024, 1024, BufferedImage.TYPE_INT_ARGB);
        // The one of 1.7.10 is 274 wide, the new one 256.
        int margin = 9 * 4;
        int half = 155 * 4;
        blend(sheet, logo.getSubimage(0, 0, half - margin, 176), margin, 0);
        blend(sheet, logo.getSubimage(half - margin, 0, 1024 - half + margin, 176), 0, 45 * 4);
        write("gui/title/minecraft", sheet);
    }

    /** Hearts, armour, food, bars and the connection to a server. */
    private static void hud() throws IOException {
        BufferedImage sheet = readOld("gui/icons");
        clear(sheet, 0, 0, 16, 16);
        put(sheet, "hud/crosshair", 0, 0);
        for (int hardcore = 0; hardcore < 2; hardcore++) {
            int y = 45 * hardcore;
            String kind = hardcore == 0 ? "" : "hardcore_";
            String end = hardcore == 0 ? "" : "_hardcore";
            put(sheet, "hud/heart/container" + end, 16, y);
            put(sheet, "hud/heart/container" + end + "_blinking", 25, y);
            String[] hearts = { "", "poisoned_", "withered_" };
            for (int heart = 0; heart < hearts.length; heart++) {
                String name = "hud/heart/" + hearts[heart] + kind;
                put(sheet, name + "full", 52 + 36 * heart, y);
                put(sheet, name + "half", 61 + 36 * heart, y);
                put(sheet, name + "full_blinking", 70 + 36 * heart, y);
                put(sheet, name + "half_blinking", 79 + 36 * heart, y);
            }
            put(sheet, "hud/heart/absorbing_" + kind + "full", 160, y);
            put(sheet, "hud/heart/absorbing_" + kind + "half", 169, y);
        }
        put(sheet, "hud/armor_empty", 16, 9);
        put(sheet, "hud/armor_half", 25, 9);
        put(sheet, "hud/armor_full", 34, 9);
        put(sheet, "hud/heart/vehicle_container", 52, 9);
        put(sheet, "hud/heart/vehicle_full", 88, 9);
        put(sheet, "hud/heart/vehicle_half", 97, 9);
        put(sheet, "hud/air", 16, 18);
        put(sheet, "hud/air_bursting", 25, 18);
        put(sheet, "hud/food_empty", 16, 27);
        put(sheet, "hud/food_full", 52, 27);
        put(sheet, "hud/food_half", 61, 27);
        put(sheet, "hud/food_full_hunger", 88, 27);
        put(sheet, "hud/food_half_hunger", 97, 27);
        put(sheet, "hud/food_empty_hunger", 133, 27);
        put(sheet, "hud/experience_bar_background", 0, 64);
        put(sheet, "hud/experience_bar_progress", 0, 69);
        put(sheet, "boss_bar/pink_background", 0, 74);
        put(sheet, "boss_bar/pink_progress", 0, 79);
        put(sheet, "hud/jump_bar_background", 0, 84);
        put(sheet, "hud/jump_bar_progress", 0, 89);
        for (int bars = 1; bars <= 5; bars++) {
            put(sheet, "icon/ping_" + bars, 0, 176 + 8 * (5 - bars));
            put(sheet, "server_list/pinging_" + bars, 10, 176 + 8 * (bars - 1));
        }
        put(sheet, "icon/ping_unknown", 0, 216);
        write("gui/icons", sheet);
    }

    private static void maps() throws IOException {
        copy("map/map_background", "map/map_background");
        BufferedImage sheet = readOld("map/map_icons");
        String[] icons = { "player", "frame", "red_marker", "blue_marker", "target_x", "target_point",
            "player_off_map" };
        for (int index = 0; index < icons.length; index++) {
            int x = 8 * (index % 4);
            int y = 8 * (index / 4);
            clear(sheet, x, y, 8, 8);
            blend(sheet, read("map/decorations/" + icons[index]), x, y);
        }
        write("map/map_icons", sheet);
    }

    /** Puts a sprite of the interface into a sheet instead of what was there. */
    private static void put(BufferedImage sheet, String sprite, int x, int y) throws IOException {
        BufferedImage image = read("gui/sprites/" + sprite);
        clear(sheet, x, y, image.getWidth(), image.getHeight());
        blend(sheet, image, x, y);
    }

    private static void clear(BufferedImage sheet, int x, int y, int width, int height) {
        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) sheet.setRGB(x + column, y + row, 0);
        }
    }

    private static void blend(BufferedImage sheet, BufferedImage image, int x, int y) {
        Graphics2D graphics = sheet.createGraphics();
        graphics.drawImage(image, x, y, null);
        graphics.dispose();
    }

    /** Another size of a sprite whose border keeps its width and whose middle is repeated. */
    private static BufferedImage slice(BufferedImage image, int width, int height, int border) {
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                result.setRGB(
                    x,
                    y,
                    image.getRGB(slice(x, width, image.getWidth(), border), slice(y, height, image.getHeight(), border)));
            }
        }
        return result;
    }

    private static int slice(int position, int size, int from, int border) {
        if (position < border) return position;
        if (position >= size - border) return from - size + position;
        return border + (position - border) % (from - 2 * border);
    }

    private static BufferedImage readOld(String name) throws IOException {
        try (InputStream in = old.getInputStream(old.getEntry(ROOT + name + ".png"))) {
            BufferedImage image = ImageIO.read(in);
            BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            blend(result, image, 0, 0);
            return result;
        }
    }

    /** 1.7.10 does not look into other packs for the file that belongs to a texture. */
    private static void keepMeta(String name) throws IOException {
        ZipEntry meta = old.getEntry(ROOT + name + ".png.mcmeta");
        if (meta == null) return;
        try (InputStream in = old.getInputStream(meta)) {
            Files.copy(in, OUT.resolve(name + ".png.mcmeta"), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** Copper in its four ages; wax is not to be seen. */
    private static void copper(Path assets) throws IOException {
        for (String age : new String[] { "", "exposed_", "weathered_", "oxidized_" }) {
            for (String kind : ("cut_copper chiseled_copper copper_grate copper_bulb copper_bulb_lit "
                + "copper_bulb_powered copper_bulb_lit_powered copper_trapdoor copper_bars copper_chain "
                + "copper_lantern lightning_rod").split(" ")) {
                write(assets, "blocks/" + age + kind, read("block/" + age + kind));
            }
            String full = age.isEmpty() ? "copper_block" : age + "copper";
            write(assets, "blocks/" + full, read("block/" + full));
            write(assets, "blocks/" + age + "copper_door_upper", read("block/" + age + "copper_door_top"));
            write(assets, "blocks/" + age + "copper_door_lower", read("block/" + age + "copper_door_bottom"));
            for (String item : new String[] { "copper_door", "copper_chain", "copper_lantern" }) {
                write(assets, "items/" + age + item, read("item/" + age + item));
            }
            String chest = age.isEmpty() ? "copper" : "copper_" + age.substring(0, age.length() - 1);
            write(assets, "entity/chest/" + chest, chest(chest));
            write(assets, "entity/chest/" + chest + "_double", doubleChest(chest));
        }
        write(assets, "blocks/lightning_rod_on", read("block/lightning_rod_on"));
        write(assets, "blocks/copper_torch", read("block/copper_torch"));
        write(assets, "blocks/particle/copper_fire_flame", read("particle/copper_fire_flame"));
        write(assets, "blocks/particle/glow", read("particle/glow"));
    }

    private static BufferedImage rotate(BufferedImage image) {
        int size = image.getWidth();
        BufferedImage turned = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) turned.setRGB(size - 1 - y, x, image.getRGB(x, y));
        return turned;
    }

    /** 1.7.10 keeps the pictures of the clock and the compass in one file. */
    private static void strip(String item, int frames) throws IOException {
        BufferedImage strip = new BufferedImage(16, 16 * frames, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = strip.createGraphics();
        for (int frame = 0; frame < frames; frame++) {
            graphics.drawImage(read("item/" + item + "_" + (frame < 10 ? "0" : "") + frame), 0, 16 * frame, null);
        }
        graphics.dispose();
        write("items/" + item, strip);
        try (InputStream meta = old.getInputStream(old.getEntry(ROOT + "items/" + item + ".png.mcmeta"))) {
            Files.copy(meta, OUT.resolve("items/" + item + ".png.mcmeta"), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void copy(String name, String source) throws IOException {
        write(name, read(source));
        ZipEntry meta = modern.getEntry(ROOT + source + ".png.mcmeta");
        if (meta == null) return;
        try (InputStream in = modern.getInputStream(meta)) {
            String text = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            // Other sections are unknown to 1.7.10.
            if (text.contains("\"animation\"")) Files.writeString(OUT.resolve(name + ".png.mcmeta"), text);
        }
    }

    /** A texture of our own content, with its animation. */
    private static void copyOwn(Path folder, String name, String source) throws IOException {
        write(folder, name, read(source));
        ZipEntry meta = modern.getEntry(ROOT + source + ".png.mcmeta");
        if (meta == null) return;
        try (InputStream in = modern.getInputStream(meta)) {
            String text = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            if (text.contains("\"animation\"")) Files.writeString(folder.resolve(name + ".png.mcmeta"), text);
        }
    }

    /** What {@code ShapePattern} paints in the colours of other materials. */
    private static void shapePatterns(Path assets) throws IOException {
        for (String block : ("stone_bricks cracked_stone_bricks chiseled_stone_bricks polished_andesite smooth_stone "
            + "deepslate_tiles cobblestone bamboo_mosaic chiseled_bookshelf_top chiseled_bookshelf_side "
            + "dark_oak_trapdoor chiseled_tuff").split(" ")) {
            write(assets, "blocks/shape_pattern/" + block, read("block/" + block));
        }
    }

    private static void nature(Path assets) throws IOException {
        for (String block : ("cherry_planks cherry_log cherry_log_top stripped_cherry_log stripped_cherry_log_top "
            + "cherry_leaves cherry_sapling cherry_trapdoor cherry_sign bamboo_planks bamboo_mosaic bamboo_block "
            + "bamboo_block_top stripped_bamboo_block stripped_bamboo_block_top bamboo_trapdoor bamboo_sign "
            + "bamboo_fence bamboo_fence_particle bamboo_fence_gate bamboo_fence_gate_particle bamboo_stage0 "
            + "bamboo_stalk bamboo_small_leaves bamboo_large_leaves mangrove_sign wither_rose cornflower "
            + "lily_of_the_valley bush firefly_bush firefly_bush_emissive short_dry_grass tall_dry_grass "
            + "cactus_flower pink_petals pink_petals_stem wildflowers wildflowers_stem leaf_litter "
            + "poplar_planks poplar_log poplar_log_top stripped_poplar_log stripped_poplar_log_top poplar_sapling "
            + "poplar_trapdoor poplar_sign poplar_hanging_sign poplar_shelf red_shrub shelf_mushroom_particle "
            + "shelf_mushroom_stage0 shelf_mushroom_stage1 red_poplar_leaves orange_poplar_leaves "
            + "yellow_poplar_leaves pale_oak_planks pale_oak_log pale_oak_log_top stripped_pale_oak_log "
            + "stripped_pale_oak_log_top pale_oak_sapling pale_oak_trapdoor pale_oak_sign pale_oak_hanging_sign "
            + "pale_oak_shelf pale_oak_leaves pale_moss_block pale_moss_carpet pale_moss_carpet_side_small "
            + "pale_moss_carpet_side_tall pale_hanging_moss pale_hanging_moss_tip open_eyeblossom "
            + "open_eyeblossom_emissive closed_eyeblossom resin_clump resin_block resin_bricks chiseled_resin_bricks "
            + "creaking_heart creaking_heart_top creaking_heart_awake creaking_heart_top_awake "
            + "creaking_heart_dormant creaking_heart_top_dormant").split(" ")) {
            copyOwn(assets, "blocks/" + block, "block/" + block);
        }
        write(assets, "blocks/cherry_leaves_opaque", opaqueLeaves("cherry"));
        write(assets, "blocks/pale_oak_leaves_opaque", opaqueLeaves("pale_oak"));
        for (String color : new String[] { "red", "orange", "yellow" }) {
            write(assets, "blocks/" + color + "_poplar_leaves_opaque", opaqueLeaves(color + "_poplar"));
            for (int i = 1; i <= 4; i++) {
                write(assets, "blocks/particle/" + color + "_poplar_" + i, read("particle/" + color + "_poplar_" + i));
            }
        }
        for (String wood : new String[] { "poplar", "pale_oak" })
            write(assets, "gui/hanging_signs/" + wood, read("gui/hanging_signs/" + wood));
        for (String wood : new String[] { "cherry", "bamboo", "poplar", "pale_oak" }) {
            write(assets, "blocks/" + wood + "_door_upper", read("block/" + wood + "_door_top"));
            write(assets, "blocks/" + wood + "_door_lower", read("block/" + wood + "_door_bottom"));
        }
        for (String plant : ("cherry_sapling wither_rose cornflower lily_of_the_valley bush firefly_bush "
            + "short_dry_grass tall_dry_grass cactus_flower poplar_sapling red_shrub pale_oak_sapling pale_hanging_moss "
            + "open_eyeblossom closed_eyeblossom").split(" ")) {
            write(assets, "items/" + plant, read("block/" + plant));
        }
        for (String item : ("bamboo pink_petals wildflowers leaf_litter barrier cherry_door cherry_sign cherry_boat "
            + "cherry_chest_boat bamboo_door bamboo_sign bamboo_raft bamboo_chest_raft mangrove_sign "
            + "poplar_door poplar_sign poplar_hanging_sign poplar_boat poplar_chest_boat "
            + "pale_oak_door pale_oak_sign pale_oak_hanging_sign pale_oak_boat pale_oak_chest_boat resin_clump "
            + "resin_brick creaking_spawn_egg").split(" ")) {
            write(assets, "items/" + item, read("item/" + item));
        }
        // As items and as the particles that show the blocks.
        write(assets, "blocks/barrier", read("item/barrier"));
        for (int level = 0; level < 16; level++) {
            String light = String.format("light_%02d", level);
            write(assets, "items/" + light, read("item/" + light));
            write(assets, "blocks/" + light, read("item/" + light));
        }
        for (String wood : new String[] { "cherry", "bamboo", "mangrove", "poplar", "pale_oak" }) {
            write(assets, "gui/signs/" + wood, read("gui/signs/" + wood));
        }
        for (String wood : new String[] { "cherry", "bamboo", "poplar", "pale_oak" }) {
            write(assets, "entity/boat/" + wood, read("entity/boat/" + wood));
            write(assets, "entity/chest_boat/" + wood, read("entity/chest_boat/" + wood));
        }
        for (int i = 0; i < 12; i++) {
            write(assets, "blocks/particle/leaf_" + i, read("particle/leaf_" + i));
            write(assets, "blocks/particle/cherry_" + i, read("particle/cherry_" + i));
            write(assets, "blocks/particle/pale_oak_" + i, read("particle/pale_oak_" + i));
        }
        write(assets, "blocks/particle/firefly", read("particle/firefly"));
        for (String part : new String[] { "creaking", "creaking_eyes" })
            write(assets, "entity/creaking/" + part, read("entity/creaking/" + part));
        write(assets, "trims/palettes/resin", read("palettes/trim/resin"));
        write(assets, "colormap/dry_foliage", read("colormap/dry_foliage"));
    }

    /** With an alpha channel, because Java 8 loses the transparency of the other formats. */
    private static BufferedImage read(String name) throws IOException {
        ZipEntry entry = modern.getEntry(ROOT + name + ".png");
        if (entry == null) throw new IOException("26.4 has no " + name);
        try (InputStream in = modern.getInputStream(entry)) {
            BufferedImage image = ImageIO.read(in);
            BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            // Not getRGB, which would convert the grey ones to another brightness.
            int bands = image.getRaster()
                .getNumBands();
            boolean grey = bands < 3 && !(image.getColorModel() instanceof java.awt.image.IndexColorModel);
            int max = (1 << image.getSampleModel()
                .getSampleSize(0)) - 1;
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int color = image.getRGB(x, y);
                    if (grey) {
                        int value = image.getRaster()
                            .getSample(x, y, 0) * 255 / max;
                        color = color & 0xFF000000 | value * 0x010101;
                    }
                    result.setRGB(x, y, color);
                }
            }
            return result;
        }
    }

    private static void write(String name, BufferedImage image) throws IOException {
        write(OUT, name, image);
    }

    private static void write(Path folder, String name, BufferedImage image) throws IOException {
        File file = folder.resolve(name + ".png")
            .toFile();
        file.getParentFile()
            .mkdirs();
        ImageIO.write(image, "png", file);
    }
}
