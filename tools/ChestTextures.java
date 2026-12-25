import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
import java.util.zip.ZipFile;

import javax.imageio.ImageIO;

/**
 * Chests of gold, iron, diamond and netherite, which 26.4 does not have: the copper chest in the colours of the blocks of
 * these metals. Also the templates that upgrade chests, and the picture of a chest for the empty slot of the smithing
 * table.
 *
 * java tools/ChestTextures.java <26.4 client.jar>
 */
public class ChestTextures {

    private static final String ASSETS = "src/main/resources/assets/retromcrenewed/textures/";
    private static final String BLOCKS = "assets/minecraft/textures/block/";
    private static final String TEMPLATE = "netherite_upgrade_smithing_template";
    private static final int SLOT_COLOR = 0xFF555555;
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
            List<Integer> wood = getColors(modern, "oak_planks");
            for (String metal : new String[] { "copper", "gold", "iron", "diamond", "netherite" }) {
                List<Integer> colors = getColors(modern, metal + "_block");
                write(paint(paint(template, wood, false), colors, true), "items/" + metal + "_chest_smithing_template");
                if (metal.equals("copper")) continue;
                for (String size : new String[] { "", "_double" }) {
                    BufferedImage copper = ImageIO.read(new File(ASSETS + "entity/chest/copper" + size + ".png"));
                    write(paint(copper, colors, false), "entity/chest/" + metal + size);
                }
            }
        }
        BufferedImage slot = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++)
            if (CHEST[y].charAt(x) == '#') slot.setRGB(x, y, SLOT_COLOR);
        write(slot, "gui/sprites/container/slot/chest");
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

    /** Whether a pixel belongs to the part that is painted: the blue sign of the template, or all that is reddish. */
    private static boolean isPart(int color, boolean blue) {
        int red = color >> 16 & 255;
        int other = color & 255;
        return color >>> 24 != 0 && (blue ? other > red + 20 : red > other + 20);
    }

    /** Every colour becomes the one with the same place between the darkest and the brightest. */
    private static BufferedImage paint(BufferedImage image, List<Integer> colors, boolean blue) {
        int darkest = Integer.MAX_VALUE;
        int brightest = 0;
        for (int y = 0; y < image.getHeight(); y++) for (int x = 0; x < image.getWidth(); x++) {
            int color = image.getRGB(x, y);
            if (!isPart(color, blue)) continue;
            darkest = Math.min(darkest, getLight(color));
            brightest = Math.max(brightest, getLight(color));
        }
        int from = getLight(colors.get(0));
        int to = getLight(colors.get(colors.size() - 1));
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < image.getHeight(); y++) for (int x = 0; x < image.getWidth(); x++) {
            int color = image.getRGB(x, y);
            if (isPart(color, blue)) {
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

    private static void write(BufferedImage image, String name) throws IOException {
        ImageIO.write(image, "png", new File(ASSETS + name + ".png"));
    }
}
