import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

/**
 * Saddlebags, which 26.4 does not have: the icon and the sheet of {@code horse_saddlebags} and {@code camel_saddlebags},
 * each in leather and with the grey cloth that gets the colour of a dye. Run it from the project folder:
 * {@code java tools/SaddlebagTextures.java}.
 */
public class SaddlebagTextures {

    private static final String DIR = "src/main/resources/assets/retromcrenewed/textures/";

    /** Leather from dark to light, its seam, iron, and the cloth from dark to light. */
    private static final String KEYS = "0123sabcdef";
    private static final int[] COLORS = { 0x3B2412, 0x5C3519, 0x8A5228, 0xB5713A, 0xC9AE6E, 0x4B4F57, 0x8E9AA3, 0x8A8A8A,
        0xB4B4B4, 0xD8D8D8, 0xF4F4F4 };
    private static final int FIRST_CLOTH = 7;

    private static final String[] ICON = {
        "................",
        "................",
        ".....011110.....",
        "...0112222110...",
        "..012200002210..",
        ".01210....01210.",
        "0122210..0122210",
        "0effed0..0effed0",
        "0feeed0..0feeed0",
        "0eeabd0..0eeabd0",
        "01ddd10..01ddd10",
        "0123210..0123210",
        "0122210..0122210",
        ".01110....01110.",
        "..000......000..",
        "................" };

    private interface Painter {

        /** The number of a colour. */
        int getColor(int x, int y, int width, int height);
    }

    public static void main(String[] args) throws IOException {
        BufferedImage leather = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        BufferedImage cloth = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            int color = KEYS.indexOf(ICON[y].charAt(x));
            if (color < 0) continue;
            leather.setRGB(x, y, 0xFF000000 | COLORS[color < FIRST_CLOTH ? color : 2]);
            if (color >= FIRST_CLOTH) cloth.setRGB(x, y, 0xFF000000 | COLORS[color]);
        }
        save(leather, "items/saddlebags");
        save(cloth, "items/saddlebags_cloth");

        BufferedImage bags = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
        box(bags, 0, 0, 8, 7, 3, SaddlebagTextures::getLeather);
        box(bags, 0, 12, 8, 4, 3, SaddlebagTextures::getLeather);
        box(bags, 24, 0, 2, 2, 1, (x, y, width, height) -> y == 0 ? 6 : 5);
        // Large enough for the wider back of a camel.
        box(bags, 0, 20, 15, 4, 2, (x, y, width, height) -> height == 2 ? 2 - y : x % 4 == 1 ? 4 : 1 + x % 2);
        save(bags, "entity/equipment/saddlebags");
        BufferedImage flap = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
        box(flap, 0, 12, 8, 4, 3, (x, y, width, height) -> height == 4 && y == 3 ? -1
            : height == 4 && y == 2 ? 7 : (x * 5 + y * 3) % 7 == 0 ? 10 : (x + y) % 3 == 0 ? 8 : 9);
        save(flap, "entity/equipment/saddlebags_cloth");
    }

    private static int getLeather(int x, int y, int width, int height) {
        if (y == height - 1) return 0;
        if (x == 0 || y == 0 || x == width - 1) return 1;
        if (y == height - 2 && x % 2 == 0) return 4;
        return (x * 7 + y * 5) % 6 == 0 ? 3 : 2;
    }

    /** All six faces of a box, in the places where the models of the game look for them. */
    private static void box(BufferedImage sheet, int u, int v, int width, int height, int depth, Painter painter) {
        face(sheet, u + depth, v, width, depth, painter);
        face(sheet, u + depth + width, v, width, depth, painter);
        face(sheet, u, v + depth, depth, height, painter);
        face(sheet, u + depth, v + depth, width, height, painter);
        face(sheet, u + depth + width, v + depth, depth, height, painter);
        face(sheet, u + 2 * depth + width, v + depth, width, height, painter);
    }

    private static void face(BufferedImage sheet, int u, int v, int width, int height, Painter painter) {
        for (int x = 0; x < width; x++) for (int y = 0; y < height; y++) {
            int color = painter.getColor(x, y, width, height);
            if (color >= 0) sheet.setRGB(u + x, v + y, 0xFF000000 | COLORS[color]);
        }
    }

    private static void save(BufferedImage image, String name) throws IOException {
        File file = new File(DIR + name + ".png");
        file.getParentFile()
            .mkdirs();
        ImageIO.write(image, "png", file);
    }
}
