import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.IntPredicate;

import javax.imageio.ImageIO;

/**
 * Paints the spawn eggs of the mobs that 26.4 does not have. Each is the egg of the mob it is related to, with the
 * colours of its own texture: the darkest pixel of the egg gets the darkest colour there and so on. What grows on the
 * mob or glows is painted over it. Run it from the project folder after ModernTextures: java tools/SpawnEggs.java
 */
public class SpawnEggs {

    private static final String TEXTURES = "src/main/resources/assets/retromcrenewed/textures/";
    private static final int SIZE = 16;

    /** Growth on the upper left and a patch on the right, as on the egg of the drowned. */
    private static final String[] GROWTH = { "................", "......##........", ".....#####......", "....###.##......",
        "....##...#......", "...###..........", "...##......##...", "...#.......###..", "...........##...",
        "............#...", "....#...........", "....##....#.....", ".....#...##.....", "................",
        "................", "................" };
    /** Cracks that glow. */
    private static final String[] GLOW = { "................", "................", "................", "................",
        "......#.........", "......##........", ".......#..#.....", "....#..#.##.....", "....##...#......",
        ".....#...##.....", ".....#....##....", "...........#....", ".......#........", "......##........",
        "................", "................" };

    /** Where the textures of bipeds have the parts that the eggs show: x, y, width, height. */
    private static final int[] HEAD = { 0, 8, 32, 8 };
    private static final int[] BODY = { 16, 20, 24, 12 };
    private static final int[] LEG = { 0, 20, 16, 12 };
    private static final int[] SLIME = { 0, 0, 32, 16 };
    private static final int[] ALL = { 0, 0, 128, 128 };

    public static void main(String[] args) throws IOException {
        for (String kind : "mired overgrown scorched corroded entangled claybound petrified".split(" ")) {
            Egg egg = new Egg("zombie", "zombie/" + kind);
            egg.paint(SpawnEggs::isGreen, HEAD);
            egg.paint(color -> !isGreen(color) && green(color) > blue(color) * 0.75, BODY);
            egg.paint(color -> !isGreen(color) && green(color) <= blue(color) * 0.75, LEG);
            egg.save(kind);
        }
        for (String kind : "sprouted charred caustic vinebound drifter calcified".split(" "))
            new Egg("skeleton", "skeleton/" + kind).paint(color -> true, HEAD)
                .save(kind);
        for (String kind : "dune marsh frost moss ember acid vine canyon dripstone".split(" "))
            new Egg("spider", "spider/" + kind).paint(color -> true, ALL)
                .paintEyes(new int[][] { { 4, 11 }, { 11, 11 }, { 6, 12 }, { 9, 12 } })
                .save(kind + "_spider");
        for (String kind : "sand bog frozen blooming magma sulfur vine canyon dripstone".split(" ")) {
            new Egg("creeper", "creeper/" + kind).paint(color -> true, HEAD)
                .save(kind + "_creeper");
            new Egg("enderman", "enderman/" + kind).paint(color -> !isPurple(color), ALL)
                .paint(SpawnEggs::isPurple, "enderman/" + kind + "_eyes", ALL)
                .save(kind + "_enderman");
        }
        for (String kind : "sand mud ice moss ember vine clay dripstone".split(" "))
            new Egg("slime", "slime/" + kind).paint(color -> true, SLIME)
                .save(kind + "_slime");
        for (String style : "desert jungle savanna snow swamp taiga".split(" "))
            for (String kind : "pillager vindicator evoker ravager".split(" "))
                new Egg(kind, "illager/" + style + "_" + kind).paintClothes("illager/" + kind)
                    .save(style + "_" + kind);
    }

    private static final class Egg {

        private final BufferedImage source;
        private final BufferedImage result = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        private final String texture;

        Egg(String egg, String texture) throws IOException {
            this.source = read("items/" + egg + "_spawn_egg");
            this.texture = texture;
            for (int y = 0; y < SIZE; y++) for (int x = 0; x < SIZE; x++) result.setRGB(x, y, source.getRGB(x, y));
        }

        Egg paint(IntPredicate part, int[] area) throws IOException {
            return paint(part, texture, area);
        }

        Egg paint(IntPredicate part, String from, int[] area) throws IOException {
            List<int[]> pixels = new ArrayList<>();
            for (int y = 0; y < SIZE; y++) for (int x = 0; x < SIZE; x++) {
                int color = source.getRGB(x, y);
                if (color >>> 24 > 0 && part.test(color)) pixels.add(new int[] { x, y });
            }
            fill(pixels, colors(read("entity/" + from), area));
            return this;
        }

        /** The pixels in the order of their brightness get the colours in the order of theirs. */
        private void fill(List<int[]> pixels, List<Integer> colors) {
            if (colors.isEmpty()) return;
            pixels.sort(Comparator.comparingDouble(pixel -> light(source.getRGB(pixel[0], pixel[1]))));
            for (int i = 0; i < pixels.size(); i++) {
                int color = colors.get((int) ((i + 0.5) * colors.size() / pixels.size()));
                result.setRGB(pixels.get(i)[0], pixels.get(i)[1], 0xFF000000 | color);
            }
        }

        Egg paintEyes(int[][] places) throws IOException {
            List<Integer> colors = colors(read("entity/" + texture + "_eyes"), ALL);
            for (int[] place : places)
                result.setRGB(place[0], place[1], 0xFF000000 | colors.get(colors.size() * 3 / 4));
            return this;
        }

        /** The lower part of the egg, where that of 26.4 shows the clothes, in the colours that only this style has. */
        Egg paintClothes(String plain) throws IOException {
            BufferedImage own = read("entity/" + texture);
            BufferedImage other = read("entity/" + plain);
            List<Integer> colors = new ArrayList<>();
            for (int y = 0; y < own.getHeight(); y++) for (int x = 0; x < own.getWidth(); x++) {
                int color = own.getRGB(x, y);
                if (color >>> 24 > 128 && color != other.getRGB(x, y)) colors.add(color);
            }
            colors.sort(Comparator.comparingDouble(SpawnEggs::light));
            List<int[]> pixels = new ArrayList<>();
            for (int y = 8; y < SIZE; y++) for (int x = 0; x < SIZE; x++)
                if (source.getRGB(x, y) >>> 24 > 0 && Math.abs(x - 7.5) > 14 - y) pixels.add(new int[] { x, y });
            fill(pixels, colors);
            return this;
        }

        void save(String name) throws IOException {
            cover(texture + "_overlay", GROWTH);
            cover(texture + "_glow", GLOW);
            cover(texture + "_overlay_glow", GLOW);
            ImageIO.write(result, "png", new File(TEXTURES + "items/" + name + "_spawn_egg.png"));
        }

        private void cover(String from, String[] mask) throws IOException {
            if (!new File(TEXTURES + "entity/" + from + ".png").exists()) return;
            List<int[]> pixels = new ArrayList<>();
            for (int y = 0; y < SIZE; y++) for (int x = 0; x < SIZE; x++)
                if (mask[y].charAt(x) == '#' && source.getRGB(x, y) >>> 24 > 0) pixels.add(new int[] { x, y });
            fill(pixels, colors(read("entity/" + from), ALL));
        }
    }

    /** The colours of a part of a texture from dark to bright. */
    private static List<Integer> colors(BufferedImage image, int[] area) {
        List<Integer> colors = new ArrayList<>();
        for (int y = area[1]; y < Math.min(image.getHeight(), area[1] + area[3]); y++)
            for (int x = area[0]; x < Math.min(image.getWidth(), area[0] + area[2]); x++) {
                int color = image.getRGB(x, y);
                if (color >>> 24 > 128) colors.add(color);
            }
        colors.sort(Comparator.comparingDouble(SpawnEggs::light));
        return colors;
    }

    private static BufferedImage read(String name) throws IOException {
        return ImageIO.read(new File(TEXTURES + name + ".png"));
    }

    private static int red(int color) {
        return color >> 16 & 255;
    }

    private static int green(int color) {
        return color >> 8 & 255;
    }

    private static int blue(int color) {
        return color & 255;
    }

    private static boolean isGreen(int color) {
        return green(color) > blue(color) * 1.1;
    }

    private static boolean isPurple(int color) {
        return red(color) > green(color) + 40;
    }

    private static double light(int color) {
        return 0.299 * red(color) + 0.587 * green(color) + 0.114 * blue(color);
    }
}
