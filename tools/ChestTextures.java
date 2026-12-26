import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
import java.util.function.IntPredicate;
import java.util.zip.ZipFile;

import javax.imageio.ImageIO;

/**
 * Chests of gold, iron, diamond and netherite, which 26.4 does not have: the copper chest in the colours of the blocks of
 * these metals, and the edges of the shulker boxes and the chests of boats of the same size. Also the templates that upgrade chests, and the picture of a chest for the empty slot of the smithing
 * table. The same for satchels: seam and buckle are of the metal, the template is of leather.
 *
 * java tools/ChestTextures.java <26.4 client.jar>
 */
public class ChestTextures {

    private static final String ASSETS = "src/main/resources/assets/retromcrenewed/textures/";
    private static final String BLOCKS = "assets/minecraft/textures/block/";
    private static final String TEMPLATE = "netherite_upgrade_smithing_template";
    private static final int SLOT_COLOR = 0xFF555555;
    private static final int SEAM = 0xFFC9AE6E;
    /** Of the satchel, from dark to bright. */
    private static final List<Integer> LEATHER = List.of(0xFF3B2412, 0xFF5C3519, 0xFF8A5228, 0xFFB5713A);
    private static final String[] SATCHEL = {
        "................",
        "......####......",
        "....##....##....",
        "...#........#...",
        "..#..........#..",
        ".##############.",
        "#..............#",
        "#..............#",
        "#..............#",
        "##....####....##",
        "#.####.##.####.#",
        "#......##......#",
        "#..............#",
        ".#............#.",
        "..############..",
        "................" };
    private static final String[] CHEST = {
        "................",
        "................",
        "..############..",
        ".#............#.",
        ".#............#.",
        ".#............#.",
        ".#.....##.....#.",
        ".######..######.",
        ".#....#..#....#.",
        ".#.....##.....#.",
        ".#............#.",
        ".#............#.",
        ".#............#.",
        ".##############.",
        "................",
        "................" };

    public static void main(String[] args) throws IOException {
        try (ZipFile modern = new ZipFile(args[0])) {
            BufferedImage template = ImageIO.read(new File(ASSETS + "items/" + TEMPLATE + ".png"));
            BufferedImage shulker = ImageIO.read(new File(ASSETS + "entity/shulker/shulker.png"));
            BufferedImage satchel = ImageIO.read(new File(ASSETS + "items/satchel.png"));
            List<Integer> wood = getColors(modern, "oak_planks");
            for (String metal : new String[] { "copper", "gold", "iron", "diamond", "netherite" }) {
                List<Integer> colors = getColors(modern, metal + "_block");
                write(paint(paint(template, wood, ChestTextures::isRed), colors, ChestTextures::isBlue), "items/" + metal + "_chest_smithing_template");
                write(paint(paint(template, LEATHER, ChestTextures::isRed), colors, ChestTextures::isBlue), "items/" + metal + "_satchel_smithing_template");
                write(paint(satchel, colors, ChestTextures::isMetal), "items/" + metal + "_satchel");
                write(paintEdges(shulker, colors), "entity/shulker/" + metal + "_edges");
                if (!metal.equals("copper")) for (String size : new String[] { "", "_double" }) {
                    BufferedImage copper = ImageIO.read(new File(ASSETS + "entity/chest/copper" + size + ".png"));
                    write(paint(copper, colors, ChestTextures::isRed), "entity/chest/" + metal + size);
                }
                BufferedImage chest = ImageIO.read(new File(ASSETS + "entity/chest/" + metal + ".png"));
                write(shrink(chest), "entity/chest_boat/" + metal + "_chest");
            }
        }
        write(drawSlot(CHEST), "gui/sprites/container/slot/chest");
        write(drawSlot(SATCHEL), "gui/sprites/container/slot/satchel");
    }

    private static BufferedImage drawSlot(String[] picture) {
        BufferedImage slot = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++)
            if (picture[y].charAt(x) == '#') slot.setRGB(x, y, SLOT_COLOR);
        return slot;
    }

    /** Buckle and seam of the satchel. */
    private static boolean isMetal(int color) {
        return color == SEAM || color >>> 24 != 0 && (color & 255) >= (color >> 16 & 255);
    }

    /** The colours of a block from dark to bright, and two darker ones for deep shadows. */
    private static List<Integer> getColors(ZipFile modern, String block) throws IOException {
        try (InputStream in = modern.getInputStream(modern.getEntry(BLOCKS + block + ".png"))) {
            BufferedImage image = ImageIO.read(in);
            TreeSet<Integer> found = new TreeSet<>(Comparator.comparingInt(ChestTextures::getLight).thenComparing(color -> color));
            for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) found.add(image.getRGB(x, y) | 0xFF000000);
            List<Integer> colors = new ArrayList<>(found);
            colors.add(0, darken(colors.get(0), 0.8F));
            colors.add(0, darken(colors.get(0), 0.7F));
            return colors;
        }
    }

    private static int darken(int color, float factor) {
        return 0xFF000000 | (int) ((color >> 16 & 255) * factor) << 16
            | (int) ((color >> 8 & 255) * factor) << 8
            | (int) ((color & 255) * factor);
    }

    private static int getLight(int color) {
        return (color >> 16 & 255) * 299 + (color >> 8 & 255) * 587 + (color & 255) * 114;
    }

    /** The sign on the template. */
    private static boolean isBlue(int color) {
        return color >>> 24 != 0 && (color & 255) > (color >> 16 & 255) + 20;
    }

    private static boolean isRed(int color) {
        return color >>> 24 != 0 && (color >> 16 & 255) > (color & 255) + 20;
    }

    /** Every colour becomes the one with the same place between the darkest and the brightest. */
    private static BufferedImage paint(BufferedImage image, List<Integer> colors, IntPredicate part) {
        int darkest = Integer.MAX_VALUE;
        int brightest = 0;
        for (int y = 0; y < image.getHeight(); y++) for (int x = 0; x < image.getWidth(); x++) {
            int color = image.getRGB(x, y);
            if (!part.test(color)) continue;
            darkest = Math.min(darkest, getLight(color));
            brightest = Math.max(brightest, getLight(color));
        }
        int from = getLight(colors.get(0));
        int to = getLight(colors.get(colors.size() - 1));
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < image.getHeight(); y++) for (int x = 0; x < image.getWidth(); x++) {
            int color = image.getRGB(x, y);
            if (part.test(color)) {
                double place = (double) (getLight(color) - darkest) / (brightest - darkest);
                double wanted = from + place * (to - from);
                color = colors.stream()
                    .min(Comparator.comparingDouble(other -> Math.abs(getLight(other) - wanted)))
                    .get();
            }
            result.setRGB(x, y, color);
        }
        return result;
    }

    /** The edges of a shulker box, drawn over the box of any colour. */
    private static BufferedImage paintEdges(BufferedImage shulker, List<Integer> colors) {
        BufferedImage edges = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 52; y++) for (int x = 0; x < 64; x++)
            if (isEdge(x, y)) edges.setRGB(x, y, shulker.getRGB(x, y));
        return paint(edges, colors, color -> color >>> 24 != 0);
    }

    private static boolean isEdge(int x, int y) {
        int column = Math.min(x % 16, 15 - x % 16);
        if (y < 16) return x >= 16 && x < 32 && (column < 2 || y < 2 || y > 13);
        if (y < 28) return column < 2 || y < 18;
        return y >= 50;
    }

    /** The chest of a boat is 12 pixels wide instead of 14, and lower. The middle of every face is left out. */
    private static BufferedImage shrink(BufferedImage chest) {
        BufferedImage boat = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
        shrinkBox(chest, 0, 5, boat, 59, 4);
        shrinkBox(chest, 19, 10, boat, 76, 8);
        for (int y = 0; y < 5; y++) for (int x = 0; x < 6; x++) boat.setRGB(x, 59 + y, chest.getRGB(x, y));
        return boat;
    }

    private static void shrinkBox(BufferedImage chest, int fromY, int fromHeight, BufferedImage boat, int toY,
        int toHeight) {
        for (int face = 0; face < 4; face++) {
            if (face == 1 || face == 2) shrinkFace(chest, face * 14, fromY, 14, boat, face * 12, toY, 12);
            shrinkFace(chest, face * 14, fromY + 14, fromHeight, boat, face * 12, toY + 12, toHeight);
        }
    }

    private static void shrinkFace(BufferedImage chest, int fromX, int fromY, int fromHeight, BufferedImage boat,
        int toX, int toY, int toHeight) {
        for (int y = 0; y < toHeight; y++) for (int x = 0; x < 12; x++) {
            int column = x < 6 ? x : x + 2;
            int row = y < toHeight / 2 ? y : y + fromHeight - toHeight;
            boat.setRGB(toX + x, toY + y, chest.getRGB(fromX + column, fromY + row));
        }
    }

    private static void write(BufferedImage image, String name) throws IOException {
        ImageIO.write(image, "png", new File(ASSETS + name + ".png"));
    }
}
