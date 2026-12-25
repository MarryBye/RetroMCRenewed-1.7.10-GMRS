import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

/**
 * Pictures of the accessories, which 26.4 does not have: belt and quiver in the colours of its leather and bundle, and
 * the eye that hides worn things. Run it from the project folder with the arrow of 26.4:
 * {@code java tools/AccessoryTextures.java <textures/item/arrow.png>}.
 */
public class AccessoryTextures {

    private static final String DIR = "src/main/resources/assets/retromcrenewed/textures/";

    /** Leather from dark to light, its seam, and iron from dark to light. */
    private static final String KEYS = "0123sabcd";
    private static final int[] COLORS = { 0x3B2412, 0x5C3519, 0x8A5228, 0xB5713A, 0xC9AE6E, 0x4B4F57, 0x8E9AA3,
        0xC6D2D8, 0xFFFFFF };

    private static final String[] BELT = {
        "................",
        "................",
        "................",
        "....01111110....",
        "..011000000110..",
        ".0110......0110.",
        ".010........010.",
        ".020........020.",
        ".0220......0220.",
        ".02320abba02320.",
        "..0232cd.b2320..",
        "...02sc..bs20...",
        ".....0abba0.....",
        "................",
        "................",
        "................" };

    /** Covers the lower ends of the arrows. */
    private static final String[] QUIVER = {
        "................",
        "................",
        "................",
        "................",
        "......0s0.......",
        ".....0s3s0......",
        "....0232ss0.....",
        "...02332 1s0....",
        "..023322110s0...",
        ".0233221100.....",
        ".033221100......",
        ".02s21100.......",
        ".012s100........",
        "..0110..........",
        "...00...........",
        "................" };

    private static final String[] EYE = {
        "..aaaaa..",
        ".accccca.",
        "accaaacca",
        "accadacca",
        "accaaacca",
        ".accccca.",
        "..aaaaa.." };
    private static final String[] EYE_CLOSED = {
        ".........",
        ".........",
        "ab.....ba",
        ".abbbbba.",
        "..aaaaa..",
        ".a.a.a.a.",
        "........." };

    public static void main(String[] args) throws IOException {
        save(draw(BELT, null), "items/belt");
        BufferedImage arrow = ImageIO.read(new File(args[0]));
        BufferedImage arrows = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        // The feathers look out: the arrow turned around.
        for (int[] shift : new int[][] { { -2, -1 }, { 1, 2 }, { 0, 0 } }) {
            for (int x = 0; x < 16; x++) {
                for (int y = 0; y < 16; y++) {
                    int color = arrow.getRGB(15 - x, 15 - y);
                    int toX = x + shift[0];
                    int toY = y + shift[1];
                    if (color >>> 24 != 0 && toX >= 0 && toY >= 0 && toX < 16 && toY < 16 && toX >= 6 && toY < 9)
                        arrows.setRGB(toX, toY, color);
                }
            }
        }
        save(draw(QUIVER, arrows), "items/quiver");
        save(draw(EYE, null), "gui/sprites/container/shown");
        save(draw(EYE_CLOSED, null), "gui/sprites/container/hidden");
    }

    private static BufferedImage draw(String[] rows, BufferedImage below) {
        int width = rows[0].length();
        BufferedImage image = new BufferedImage(width, rows.length, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < width; x++) {
                int key = KEYS.indexOf(rows[y].charAt(x));
                if (key >= 0) image.setRGB(x, y, 0xFF000000 | COLORS[key]);
                else if (below != null) image.setRGB(x, y, below.getRGB(x, y));
            }
        }
        return image;
    }

    private static void save(BufferedImage image, String name) throws IOException {
        File file = new File(DIR + name + ".png");
        file.getParentFile()
            .mkdirs();
        ImageIO.write(image, "png", file);
    }
}
