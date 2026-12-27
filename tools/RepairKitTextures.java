import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

/**
 * Repair kits, which 26.4 does not have: a tool box of every material, as an icon and as the sheet of
 * {@code models/block/repair_kit.json}. Run it from the project folder: {@code java tools/RepairKitTextures.java}.
 */
public class RepairKitTextures {

    private static final String DIR = "src/main/resources/assets/retromcrenewed/textures/items/";

    /** Outline, four shades of the material, the clasp and the leather of the corners. */
    private static final String KEYS = "O1234lLbB";
    private static final int[][] MATERIALS = { { 0x3B2712, 0x6B4A26, 0x8F6A3C, 0xB08A52, 0xCDAA6E },
        { 0x2E2E2E, 0x585858, 0x7A7A7A, 0x9A9A9A, 0xB8B8B8 }, { 0x3A3A40, 0x8A8A90, 0xB4B4BA, 0xD8D8DC, 0xFFFFFF },
        { 0x5C3A08, 0xB2761A, 0xE0AC2E, 0xF8D84A, 0xFFF6A0 }, { 0x0C3B3A, 0x1B8F88, 0x2FC4B8, 0x5FE6DC, 0xB5FFF5 },
        { 0x171417, 0x352F33, 0x4A4246, 0x5F565A, 0x7B7075 } };
    private static final String[] NAMES = { "wooden", "stone", "iron", "golden", "diamond", "netherite" };
    private static final int[] IRON = { 0xE6E6EA, 0x93939B };
    private static final int[] GOLD = { 0xFFE66B, 0xC08A20 };
    private static final int[][] CLASPS = { IRON, IRON, GOLD, IRON, GOLD, GOLD };
    private static final int[] LEATHER = { 0x7A4C28, 0x53321A };

    private static final String[] ICON = {
        "................",
        "................",
        ".....OOOOOO.....",
        "....O344332O....",
        "....O3OOOO2O....",
        "....O3O..O2O....",
        ".OOOOOOOOOOOOOO.",
        "O44444333333322O",
        "O43333322222221O",
        "OOOOOOOllOOOOOOO",
        "O433332LL222221O",
        "O43332222222221O",
        "Ob322222222221BO",
        "Obb2222222211BBO",
        ".OOOOOOOOOOOOOO.",
        "................" };

    /** Front and side of the box, of its lid, the lid from above, the handle and the clasp. */
    private static final String[] SHEET = {
        "1111111111111111111lL...........",
        "2333332222211233321lL...........",
        "2333322222211233221.............",
        "2333222222211232221.............",
        "bb32222222BBbb222BB.............",
        "bbb211111BBBbb111BB.............",
        "4444443333334444333.............",
        "2222222222212222221.............",
        "444444444443....................",
        "433333333332....................",
        "433333333322....................",
        "433333333222....................",
        "433333332222....................",
        "433333322222....................",
        "322222222221....................",
        "................................",
        "43333332........................",
        "2222211O........................" };

    public static void main(String[] args) throws IOException {
        for (int material = 0; material < NAMES.length; material++) {
            ImageIO.write(paint(ICON, 16, material), "png", new File(DIR + NAMES[material] + "_repair_kit.png"));
            ImageIO.write(paint(SHEET, 32, material), "png", new File(DIR + NAMES[material] + "_repair_kit_model.png"));
        }
    }

    private static BufferedImage paint(String[] rows, int size, int material) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < rows.length; y++) for (int x = 0; x < size; x++) {
            int key = KEYS.indexOf(rows[y].charAt(x));
            if (key < 0) continue;
            int color = key < 5 ? MATERIALS[material][key]
                : key < 7 ? CLASPS[material][key - 5] : LEATHER[key - 7];
            image.setRGB(x, y, 0xFF000000 | color);
        }
        return image;
    }
}
