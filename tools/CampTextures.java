import java.awt.image.BufferedImage;
import java.awt.image.IndexColorModel;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipFile;

import javax.imageio.ImageIO;

/**
 * The textures of the module camps, of cushions and of straw beds.
 *
 * java tools/CampTextures.java &lt;26.4 client.jar&gt;
 *
 * Copies what 26.4 has. The marks of the targets go into one sheet with the layout of map_icons.png of 1.7.10, at the
 * places that are free there. 26.4 has no maps to end cities, bastions and fortresses, so their marks are drawn here.
 */
public class CampTextures {

    private static final String OUT = "src/main/resources/assets/retromcrenewed/textures/";
    private static final String COLORS = "white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue "
        + "brown green red black";
    private static final int MARK = 8;
    /** Where the marks are on the items. */
    private static final int MARK_ON_ITEM = 5;
    /** First free place in map_icons.png. */
    private static final int FIRST_PLACE = 7;
    /** In the order of ItemExplorerMap.Target: item and mark in 26.4, or only the item. */
    private static final String[][] MAPS = { { "abandoned_camp_map", "abandoned_camp" }, { "end_city_map" },
        { "bastion_map" }, { "fortress_map" }, { "buried_mineshaft_map", "mineshaft" },
        { "desert_pyramid_map", "desert_pyramid" }, { "jungle_pyramid_map", "jungle_temple" },
        { "warm_ocean_ruins_map", "warm_ocean_ruins" }, { "woodland_mansion_map", "woodland_mansion" } };
    private static final String PALETTE = "#000000 p#A97BA9 P#C79EC7 e#DDDFA5 m#D67FD9 b#2A2329 B#47414B g#FDD835 G#B8862B "
        + "n#2D171B N#4A242B r#6E3B40 l#FF7B1C";
    private static final String[][] DRAWN = {
        // End city: a tower of purpur with a wider house on it
        { "..####..", ".#PmmP#.", ".#pPPp#.", "..#ee#..", "..#Pp#..", ".##mp##.", ".#ePpe#.", ".######." },
        // Bastion: walls of blackstone with gold
        { "##.##.##", "#B#BB#B#", "#bBbbBb#", "#bg##gb#", "#Bb##bB#", "#bbGGbb#", "#Bb##bB#", "########" },
        // Fortress: a bridge of nether bricks above lava
        { "#.#..#.#", "########", "#rNrrNr#", "#NNNNNN#", "#n#nn#n#", "#n####n#", "#n#ll#n#", "########" } };

    private static ZipFile modern;

    public static void main(String[] args) throws IOException {
        modern = new ZipFile(args[0]);
        for (String color : COLORS.split(" ")) {
            write("entity/cushion/" + color + "_cushion", read("entity/cushion/" + color + "_cushion"));
            write("items/" + color + "_cushion", read("item/" + color + "_cushion"));
        }
        write("blocks/straw_bed", read("block/straw_bed"));
        write("blocks/straw_bed_particle", read("block/straw_bed_particle"));
        write("items/buried_treasure_map", read("item/buried_treasure_map"));
        BufferedImage sheet = new BufferedImage(MARK * 4, MARK * 4, BufferedImage.TYPE_INT_ARGB);
        BufferedImage paper = paper();
        int drawn = 0;
        for (int i = 0; i < MAPS.length; i++) {
            boolean known = MAPS[i].length > 1;
            BufferedImage mark = known ? read("map/decorations/" + MAPS[i][1]) : draw(DRAWN[drawn++]);
            int place = FIRST_PLACE + i;
            copy(flip(mark), sheet, place % 4 * MARK, place / 4 * MARK);
            BufferedImage item = known ? read("item/" + MAPS[i][0]) : paper();
            if (!known) copy(mark, item, MARK_ON_ITEM, MARK_ON_ITEM);
            write("items/" + MAPS[i][0], item);
        }
        write("misc/map_targets", sheet);
    }

    private static BufferedImage draw(String[] rows) {
        BufferedImage image = new BufferedImage(MARK, MARK, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < MARK; y++) for (int x = 0; x < MARK; x++) {
            char letter = rows[y].charAt(x);
            if (letter == '#') image.setRGB(x, y, 0xFF000000);
            else if (letter != '.') {
                int start = PALETTE.indexOf(letter + "#") + 2;
                image.setRGB(x, y, 0xFF000000 | Integer.parseInt(PALETTE.substring(start, start + 6), 16));
            }
        }
        return image;
    }

    /** The paper of the maps of 26.4: every pixel comes from one whose mark does not cover it. */
    private static BufferedImage paper() throws IOException {
        BufferedImage paper = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            // Below all marks is the light part of the paper.
            int color = 0xFFFFF0D5;
            for (String[] map : MAPS) {
                if (map.length < 2) continue;
                BufferedImage mark = read("map/decorations/" + map[1]);
                int markX = x - MARK_ON_ITEM;
                int markY = y - MARK_ON_ITEM;
                if (markX >= 0 && markX < MARK && markY >= 0 && markY < MARK && mark.getRGB(markX, markY) >>> 24 != 0) continue;
                color = read("item/" + map[0]).getRGB(x, y);
                break;
            }
            paper.setRGB(x, y, color);
        }
        return paper;
    }

    /** 1.7.10 draws its marks upside down. */
    private static BufferedImage flip(BufferedImage image) {
        BufferedImage flipped = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < image.getHeight(); y++) for (int x = 0; x < image.getWidth(); x++)
            flipped.setRGB(x, image.getHeight() - 1 - y, image.getRGB(x, y));
        return flipped;
    }

    private static void copy(BufferedImage from, BufferedImage to, int left, int top) {
        for (int y = 0; y < from.getHeight(); y++) for (int x = 0; x < from.getWidth(); x++)
            if (from.getRGB(x, y) >>> 24 != 0) to.setRGB(left + x, top + y, from.getRGB(x, y));
    }

    private static BufferedImage read(String name) throws IOException {
        try (InputStream in = modern.getInputStream(modern.getEntry("assets/minecraft/textures/" + name + ".png"))) {
            BufferedImage image = ImageIO.read(in);
            BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            boolean grey = image.getRaster().getNumBands() < 3 && !(image.getColorModel() instanceof IndexColorModel);
            int max = (1 << image.getSampleModel().getSampleSize(0)) - 1;
            for (int y = 0; y < image.getHeight(); y++) for (int x = 0; x < image.getWidth(); x++) {
                int color = image.getRGB(x, y);
                // Not getRGB, which would convert the grey ones to another brightness.
                if (grey) color = color & 0xFF000000 | image.getRaster().getSample(x, y, 0) * 255 / max * 0x010101;
                result.setRGB(x, y, color);
            }
            return result;
        }
    }

    private static void write(String name, BufferedImage image) throws IOException {
        File file = new File(OUT + name + ".png");
        file.getParentFile().mkdirs();
        ImageIO.write(image, "png", file);
    }
}
