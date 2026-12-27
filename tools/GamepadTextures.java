import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Generates a razor-sharp 192x36 RGBA sprite sheet of 12x12 native 1:1 pixel-art controller button icons (3 rows:
 * 0 = Xbox, 1 = PlayStation, 2 = Steam Deck; 16 columns matching {@code GamepadButton.ordinal()}). Drawn 1:1 at 12x12
 * in GUI space with zero fractional scaling distortion.
 * Run from the project root: {@code java tools/GamepadTextures.java}.
 */
public final class GamepadTextures {

    private static final int CELL = 12;
    private static final int COLS = 16;
    private static final int ROWS = 3;

    private static final String[] FONT_A = { "010", "101", "111", "101", "101" };
    private static final String[] FONT_B = { "110", "101", "110", "101", "110" };
    private static final String[] FONT_X = { "101", "101", "010", "101", "101" };
    private static final String[] FONT_Y = { "101", "101", "010", "010", "010" };
    private static final String[] FONT_L = { "100", "100", "100", "100", "111" };
    private static final String[] FONT_R = { "110", "101", "110", "101", "101" };
    private static final String[] FONT_T = { "111", "010", "010", "010", "010" };
    private static final String[] FONT_1 = { "010", "110", "010", "010", "111" };
    private static final String[] FONT_2 = { "110", "001", "010", "100", "111" };

    public static void main(String[] args) throws Exception {
        BufferedImage img = new BufferedImage(COLS * CELL, ROWS * CELL, BufferedImage.TYPE_INT_ARGB);

        // Row 0: Xbox
        drawRoundButton(img, 0, 0, 0xFF2B6E2B, 0xFF47B847, 0xFF7BE87B, FONT_A, 0xFFFFFFFF);
        drawRoundButton(img, 1, 0, 0xFF7A2222, 0xFFC93838, 0xFFFF7A7A, FONT_B, 0xFFFFFFFF);
        drawRoundButton(img, 2, 0, 0xFF1F4B8A, 0xFF3574D4, 0xFF7AAEFF, FONT_X, 0xFFFFFFFF);
        drawRoundButton(img, 3, 0, 0xFF8A6B16, 0xFFD9AA26, 0xFFFFDE6B, FONT_Y, 0xFFFFFFFF);
        drawBumper(img, 4, 0, FONT_L, FONT_B, 0xFF3A3F47, 0xFFFFFFFF);
        drawBumper(img, 5, 0, FONT_R, FONT_B, 0xFF3A3F47, 0xFFFFFFFF);
        drawTrigger(img, 6, 0, FONT_L, FONT_T, 0xFF323740, 0xFFFFFFFF);
        drawTrigger(img, 7, 0, FONT_R, FONT_T, 0xFF323740, 0xFFFFFFFF);
        drawViewIcon(img, 8, 0, 0xFF3A3F47, 0xFFFFFFFF);
        drawMenuIcon(img, 9, 0, 0xFF3A3F47, 0xFFFFFFFF);
        drawStick(img, 10, 0, FONT_L, 0xFF3A3F47, 0xFFFFFFFF);
        drawStick(img, 11, 0, FONT_R, 0xFF3A3F47, 0xFFFFFFFF);
        for (int d = 0; d < 4; d++) drawDpad(img, 12 + d, 0, d, 0xFF6BD96B);

        // Row 1: PlayStation
        drawPsFaceButton(img, 0, 1, 0, 0xFF7AA7FF); // Cross
        drawPsFaceButton(img, 1, 1, 1, 0xFFFF7A7A); // Circle
        drawPsFaceButton(img, 2, 1, 2, 0xFFE88CE8); // Square
        drawPsFaceButton(img, 3, 1, 3, 0xFF6CE6B2); // Triangle
        drawBumper(img, 4, 1, FONT_L, FONT_1, 0xFF282C36, 0xFFFFFFFF);
        drawBumper(img, 5, 1, FONT_R, FONT_1, 0xFF282C36, 0xFFFFFFFF);
        drawTrigger(img, 6, 1, FONT_L, FONT_2, 0xFF232730, 0xFFFFFFFF);
        drawTrigger(img, 7, 1, FONT_R, FONT_2, 0xFF232730, 0xFFFFFFFF);
        drawViewIcon(img, 8, 1, 0xFF282C36, 0xFF7AA7FF);
        drawMenuIcon(img, 9, 1, 0xFF282C36, 0xFFFFFFFF);
        drawStick(img, 10, 1, FONT_L, 0xFF282C36, 0xFFFFFFFF);
        drawStick(img, 11, 1, FONT_R, 0xFF282C36, 0xFFFFFFFF);
        for (int d = 0; d < 4; d++) drawDpad(img, 12 + d, 1, d, 0xFF7AA7FF);

        // Row 2: Steam Deck
        drawRoundButton(img, 0, 2, 0xFF1D222B, 0xFF2E3645, 0xFF4B5C78, FONT_A, 0xFFFFFFFF);
        drawRoundButton(img, 1, 2, 0xFF1D222B, 0xFF2E3645, 0xFF4B5C78, FONT_B, 0xFFFFFFFF);
        drawRoundButton(img, 2, 2, 0xFF1D222B, 0xFF2E3645, 0xFF4B5C78, FONT_X, 0xFFFFFFFF);
        drawRoundButton(img, 3, 2, 0xFF1D222B, 0xFF2E3645, 0xFF4B5C78, FONT_Y, 0xFFFFFFFF);
        drawBumper(img, 4, 2, FONT_L, FONT_1, 0xFF232934, 0xFF66C0F4);
        drawBumper(img, 5, 2, FONT_R, FONT_1, 0xFF232934, 0xFF66C0F4);
        drawTrigger(img, 6, 2, FONT_L, FONT_2, 0xFF1E242E, 0xFF66C0F4);
        drawTrigger(img, 7, 2, FONT_R, FONT_2, 0xFF1E242E, 0xFF66C0F4);
        drawViewIcon(img, 8, 2, 0xFF232934, 0xFF66C0F4);
        drawMenuIcon(img, 9, 2, 0xFF232934, 0xFF66C0F4);
        drawStick(img, 10, 2, FONT_L, 0xFF232934, 0xFF66C0F4);
        drawStick(img, 11, 2, FONT_R, 0xFF232934, 0xFF66C0F4);
        for (int d = 0; d < 4; d++) drawDpad(img, 12 + d, 2, d, 0xFF66C0F4);

        File out = new File("src/main/resources/assets/retromcrenewed/textures/gui/gamepad_icons.png");
        out.getParentFile()
            .mkdirs();
        ImageIO.write(img, "PNG", out);
        System.out.println("Wrote 12x12 native 1:1 sprite sheet: " + out.getPath());
    }

    private static void drawCircleBase(BufferedImage img, int col, int row, int border, int fill, int hi) {
        int ox = col * CELL;
        int oy = row * CELL;
        for (int y = 0; y < CELL; y++) {
            for (int x = 0; x < CELL; x++) {
                double dx = x - 5.5;
                double dy = y - 5.5;
                double d = Math.sqrt(dx * dx + dy * dy);
                if (d <= 5.6) {
                    int color = d > 4.6 ? 0xFF0E1014 : (d > 3.9 ? border : fill);
                    if (d <= 3.9 && y <= 3 && x >= 3 && x <= 8) color = hi;
                    put(img, ox + x, oy + y, color);
                }
            }
        }
    }

    private static void drawRoundButton(BufferedImage img, int col, int row, int border, int fill, int hi,
        String[] glyph, int fg) {
        drawCircleBase(img, col, row, border, fill, hi);
        drawGlyph(img, col * CELL + 5, row * CELL + 4, glyph, fg);
    }

    /** shape: 0=Cross, 1=Circle, 2=Square, 3=Triangle */
    private static void drawPsFaceButton(BufferedImage img, int col, int row, int shape, int fg) {
        drawCircleBase(img, col, row, 0xFF1A1D24, 0xFF262B36, 0xFF333947);
        int ox = col * CELL;
        int oy = row * CELL;
        if (shape == 0) {
            for (int i = 0; i < 5; i++) {
                put(img, ox + 4 + i, oy + 4 + i, fg);
                put(img, ox + 8 - i, oy + 4 + i, fg);
            }
        } else if (shape == 1) {
            for (int x = 5; x <= 6; x++) {
                put(img, ox + x, oy + 3, fg);
                put(img, ox + x, oy + 8, fg);
            }
            for (int y = 5; y <= 6; y++) {
                put(img, ox + 3, oy + y, fg);
                put(img, ox + 8, oy + y, fg);
            }
            put(img, ox + 4, oy + 4, fg);
            put(img, ox + 7, oy + 4, fg);
            put(img, ox + 4, oy + 7, fg);
            put(img, ox + 7, oy + 7, fg);
        } else if (shape == 2) {
            for (int i = 4; i <= 7; i++) {
                put(img, ox + i, oy + 4, fg);
                put(img, ox + i, oy + 7, fg);
                put(img, ox + 4, oy + i, fg);
                put(img, ox + 7, oy + i, fg);
            }
        } else {
            put(img, ox + 6, oy + 3, fg);
            put(img, ox + 5, oy + 4, fg);
            put(img, ox + 7, oy + 4, fg);
            put(img, ox + 4, oy + 5, fg);
            put(img, ox + 8, oy + 5, fg);
            put(img, ox + 4, oy + 6, fg);
            put(img, ox + 8, oy + 6, fg);
            for (int x = 3; x <= 9; x++) put(img, ox + x, oy + 7, fg);
        }
    }

    private static void drawBumper(BufferedImage img, int col, int row, String[] g1, String[] g2, int bg, int fg) {
        int ox = col * CELL;
        int oy = row * CELL;
        for (int y = 2; y <= 9; y++) {
            for (int x = 0; x <= 11; x++) {
                if ((y == 2 || y == 9) && (x == 0 || x == 11)) continue;
                boolean edge = y == 2 || y == 9 || x == 0 || x == 11;
                put(img, ox + x, oy + y, edge ? 0xFF0E1014 : (y == 3 ? 0xFF565E6B : bg));
            }
        }
        drawGlyph(img, ox + 2, oy + 4, g1, fg);
        drawGlyph(img, ox + 7, oy + 4, g2, fg);
    }

    private static void drawTrigger(BufferedImage img, int col, int row, String[] g1, String[] g2, int bg, int fg) {
        int ox = col * CELL;
        int oy = row * CELL;
        for (int y = 1; y <= 10; y++) {
            int inset = y < 3 ? 3 - y : (y > 9 ? y - 9 : 0);
            for (int x = inset; x <= 11 - inset; x++) {
                boolean edge = y == 1 || y == 10 || x == inset || x == 11 - inset;
                put(img, ox + x, oy + y, edge ? 0xFF0E1014 : (y == 2 ? 0xFF565E6B : bg));
            }
        }
        drawGlyph(img, ox + 2, oy + 4, g1, fg);
        drawGlyph(img, ox + 7, oy + 4, g2, fg);
    }

    private static void drawViewIcon(BufferedImage img, int col, int row, int bg, int fg) {
        drawCircleBase(img, col, row, 0xFF1A1D24, bg, 0xFF4D5460);
        int ox = col * CELL;
        int oy = row * CELL;
        for (int i = 0; i < 3; i++) {
            put(img, ox + 3 + i, oy + 3, fg);
            put(img, ox + 3, oy + 3 + i, fg);
            put(img, ox + 5 + i, oy + 5, fg);
            put(img, ox + 5 + i, oy + 7, fg);
            put(img, ox + 5, oy + 5 + i, fg);
            put(img, ox + 7, oy + 5 + i, fg);
        }
    }

    private static void drawMenuIcon(BufferedImage img, int col, int row, int bg, int fg) {
        drawCircleBase(img, col, row, 0xFF1A1D24, bg, 0xFF4D5460);
        int ox = col * CELL;
        int oy = row * CELL;
        for (int x = 3; x <= 8; x++) {
            put(img, ox + x, oy + 4, fg);
            put(img, ox + x, oy + 6, fg);
            put(img, ox + x, oy + 8, fg);
        }
    }

    private static void drawStick(BufferedImage img, int col, int row, String[] g, int bg, int fg) {
        drawCircleBase(img, col, row, 0xFF1A1D24, bg, 0xFF555D6B);
        drawGlyph(img, col * CELL + 5, row * CELL + 4, g, fg);
    }

    /** dir: 0=UP, 1=DOWN, 2=LEFT, 3=RIGHT */
    private static void drawDpad(BufferedImage img, int col, int row, int dir, int hi) {
        int ox = col * CELL;
        int oy = row * CELL;
        int base = 0xFF323741;
        fillRect(img, ox + 4, oy + 1, 4, 10, 0xFF0E1014);
        fillRect(img, ox + 5, oy + 2, 2, 8, base);
        fillRect(img, ox + 1, oy + 4, 10, 4, 0xFF0E1014);
        fillRect(img, ox + 2, oy + 5, 8, 2, base);
        if (dir == 0) fillRect(img, ox + 5, oy + 2, 2, 3, hi);
        else if (dir == 1) fillRect(img, ox + 5, oy + 7, 2, 3, hi);
        else if (dir == 2) fillRect(img, ox + 2, oy + 5, 3, 2, hi);
        else if (dir == 3) fillRect(img, ox + 7, oy + 5, 3, 2, hi);
    }

    private static void fillRect(BufferedImage img, int x, int y, int w, int h, int argb) {
        for (int dy = 0; dy < h; dy++) {
            for (int dx = 0; dx < w; dx++) put(img, x + dx, y + dy, argb);
        }
    }

    private static void drawGlyph(BufferedImage img, int x, int y, String[] glyph, int argb) {
        for (int gy = 0; gy < glyph.length; gy++) {
            String line = glyph[gy];
            for (int gx = 0; gx < line.length(); gx++) {
                if (line.charAt(gx) == '1') put(img, x + gx, y + gy, argb);
            }
        }
    }

    private static void put(BufferedImage img, int x, int y, int argb) {
        if (x >= 0 && y >= 0 && x < img.getWidth() && y < img.getHeight()) img.setRGB(x, y, argb);
    }
}
