import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

/**
 * Pictures of the accessories, which 26.4 does not have: belt, quiver and satchel in the colours of its leather and
 * bundle, the sheet of their models, and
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

    private static final String[] SATCHEL = {
        "................",
        "......0110......",
        "....01....10....",
        "...01......10...",
        "..01........10..",
        ".0122222222221..",
        "012333333333210.",
        "01s2222222222s0.",
        "0132222222222310",
        "01s2222222222s10",
        "0012sscdss21s100",
        "0100111cb0111010",
        "01222220022221 .",
        ".0122222222210..",
        "..000000000000..",
        "................" };

    /** Feathers that look out of the quiver: white, grey, the shaft. */
    private static final String[] ARROW = { "w.g", "wrg", "wrg", "wrg", ".r.", ".r." };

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
        save(draw(SATCHEL, null), "items/satchel");
        save(drawModels(), "entity/accessories");
        save(drawWatch(), "entity/watch");
        save(draw(EYE, null), "gui/sprites/container/shown");
        save(draw(EYE_CLOSED, null), "gui/sprites/container/hidden");
    }

    /** The sheet of {@code WornModels}. Pouches are grey, as they get the colour of the bundle. */
    private static BufferedImage drawModels() {
        BufferedImage sheet = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        // The quiver with a seam along its edges, its rim and its bottom.
        leather(sheet, 0, 0, 4, 10, 3, true);
        leather(sheet, 0, 13, 4, 2, 3, false);
        leather(sheet, 0, 18, 3, 1, 2, false);
        for (int x = 0; x < 4; x++) for (int y = 0; y < 3; y++) sheet.setRGB(3 + x, y, 0xFF000000 | COLORS[0]);
        for (int x = 0; x < 4; x++) for (int y = 0; y < 3; y++) sheet.setRGB(3 + x, 13 + y, 0xFF000000 | COLORS[0]);
        for (int side = 0; side < 2; side++) for (int y = 0; y < ARROW.length; y++) for (int x = 0; x < 3; x++) {
            int key = "wgr".indexOf(ARROW[y].charAt(x));
            if (key >= 0) sheet.setRGB(14 + side * 3 + x, y, new int[] { 0xFFF2F2F2, 0xFFB9B9B9, 0xFF6B4A24 }[key]);
        }
        // Straps over a shoulder, as a second skin of the body: front, back, and the pieces over the shoulder.
        for (int number = 0; number < 2; number++) {
            int left = number * 24;
            for (int y = 0; y < 12; y++) for (int width = 0; width < 2; width++) {
                int x = Math.min(7, y * 7 / 11 + width);
                int color = 0xFF000000 | COLORS[width == 0 ? 1 : 2];
                // On the front the right side of the body is on the left.
                sheet.setRGB(left + 4 + (number == 0 ? x : 7 - x), 24 + 4 + y, color);
                sheet.setRGB(left + 16 + (number == 0 ? 7 - x : x), 24 + 4 + y, color);
            }
            for (int z = 0; z < 4; z++) for (int width = 0; width < 2; width++)
                sheet.setRGB(left + 4 + (number == 0 ? width : 7 - width), 24 + z, 0xFF000000 | COLORS[width == 0 ? 1 : 2]);
        }
        leather(sheet, 0, 40, 8, 2, 4, false);
        box(sheet, 24, 40, 3, 3, 1, (x, y, width, height) -> x > 0 && y > 0 && x < width - 1 && y < height - 1 ? COLORS[1]
            : COLORS[y == 0 ? 7 : 6]);
        // The bundle: body, neck, the cloth above it, and the string around the neck.
        Painter cloth = (x, y, width, height) -> {
            int shade = 235 - (y == height - 1 ? 70 : 0) - (x == width - 1 ? 35 : 0) - (x * 5 + y * 3) % 4 * 9;
            return shade * 0x010101;
        };
        box(sheet, 32, 0, 4, 5, 3, cloth);
        box(sheet, 32, 8, 3, 1, 2, (x, y, width, height) -> 0x8C8C8C);
        box(sheet, 32, 11, 4, 1, 3, cloth);
        box(sheet, 32, 15, 3, 1, 2, (x, y, width, height) -> x % 2 == 0 ? COLORS[4] : 0xA98F52);
        leather(sheet, 0, 46, 7, 6, 3, true);
        leather(sheet, 0, 55, 7, 4, 3, true);
        box(sheet, 24, 46, 2, 2, 1, (x, y, width, height) -> COLORS[y == 0 ? 7 : 6]);
        return sheet;
    }

    /** The sheet of {@code WatchModel}: a golden case with an ivory dial on a strap. */
    private static BufferedImage drawWatch() {
        BufferedImage sheet = new BufferedImage(128, 64, BufferedImage.TYPE_INT_ARGB);
        for (int width : new int[] { 16, 12 }) {
            int v = width == 16 ? 0 : 23;
            box(sheet, 0, v, width, 7, 16, (x, y, w, h) -> {
                if (h != 7) return COLORS[0];
                boolean isSeam = (y == 1 || y == 5) && x % 2 == 0;
                return isSeam ? COLORS[4] : COLORS[y == 0 || y == 6 ? 0 : (x * 7 + y * 5) % 6 == 0 ? 2 : 1];
            });
            // The buckle is on the inner side, which is the right one of the box.
            face(sheet, 5, v + 16, 6, 7, (x, y, w, h) -> {
                if (y == 3 && x > 0) return GOLD[3];
                return x == 0 || x == 5 || y == 0 || y == 6 ? GOLD[y == 0 ? 2 : 1] : COLORS[0];
            });
        }
        watchCase(sheet, 0, 9, 13);
        watchCase(sheet, 24, 13, 9);
        watchCase(sheet, 56, 11, 11);
        box(sheet, 64, 0, 9, 1, 1, (x, y, w, h) -> GOLD[x == 2 || x == 3 ? 3 : 2]);
        box(sheet, 64, 2, 1, 9, 1, (x, y, w, h) -> GOLD[y == 2 || y == 3 ? 3 : 2]);
        box(sheet, 84, 0, 1, 1, 1, (x, y, w, h) -> GOLD[2]);
        box(sheet, 68, 2, 2, 1, 2, (x, y, w, h) -> GOLD[x % 2 == 0 ? 1 : 2]);
        box(sheet, 76, 2, 4, 1, 1, (x, y, w, h) -> 0x1B2540);
        box(sheet, 76, 4, 6, 1, 1, (x, y, w, h) -> 0x2B3B66);
        return sheet;
    }

    private static final int[] GOLD = { 0x7A4A10, 0xB97A1C, 0xE8B93A, 0xFFF0A0 };

    /** One of the boxes of the case, with its part of the dial. */
    private static void watchCase(BufferedImage sheet, int u, int width, int height) {
        box(sheet, u, 46, width, height, 3, (x, y, w, h) -> GOLD[(x + y) % 5 == 0 ? 2 : 1]);
        face(sheet, u + 6 + width, 49, width, height, (x, y, w, h) -> {
            int dx = x - w / 2;
            int dy = y - h / 2;
            int far = Math.max(Math.abs(dx), Math.abs(dy));
            int near = Math.min(Math.abs(dx), Math.abs(dy));
            if (far == 6 || far == 5 && near == 5) return GOLD[1];
            // Twelve marks, those of the quarters longer.
            if (near == 0 && far >= 4) return 0x4A2C1A;
            if (far == 4 && near == 2) return 0xB08A5A;
            if (far == 5 || far == 4 && near == 4) return 0xD9C9A0;
            return dx * dx + dy * dy <= 4 ? 0xE6D8B4 : 0xF6EED6;
        });
    }

    private interface Painter {

        int getColor(int x, int y, int width, int height);
    }

    private static void leather(BufferedImage sheet, int u, int v, int width, int height, int depth, boolean hasSeam) {
        box(sheet, u, v, width, height, depth, (x, y, w, h) -> {
            if (h <= 2) return y == 0 ? COLORS[2] : COLORS[1];
            boolean isEdge = x == 0 || y == 0 || x == w - 1 || y == h - 1;
            if (hasSeam && !isEdge && (x == 1 || x == w - 2 || y == h - 2) && (x + y) % 2 == 0 && w > 3 && h > 3)
                return COLORS[4];
            if (y == h - 1) return COLORS[0];
            return isEdge ? COLORS[1] : COLORS[(x * 7 + y * 5) % 6 == 0 ? 3 : 2];
        });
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
        for (int x = 0; x < width; x++) for (int y = 0; y < height; y++)
            sheet.setRGB(u + x, v + y, 0xFF000000 | painter.getColor(x, y, width, height));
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
