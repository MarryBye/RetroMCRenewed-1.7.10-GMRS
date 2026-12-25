import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.ZipFile;

import javax.imageio.ImageIO;

/**
 * Horse armour of copper and netherite. The horses of 26.4 have another model, so its textures do not fit; the armour of
 * 1.7.10 gets their colours instead.
 *
 * java tools/HorseArmorTextures.java <1.7.10 client.jar> <26.4 client.jar>
 */
public class HorseArmorTextures {

    private static final String OLD = "assets/minecraft/textures/entity/horse/armor/horse_armor_";
    private static final String NEW = "assets/minecraft/textures/entity/equipment/horse_body/";
    private static final String OUT = "src/main/resources/assets/retromcrenewed/textures/entity/horse/armor/horse_armor_";

    public static void main(String[] args) throws IOException {
        try (ZipFile old = new ZipFile(args[0]); ZipFile modern = new ZipFile(args[1])) {
            paint(old, modern, "copper");
            paint(old, modern, "netherite");
        }
    }

    /** The armour of iron has the same greys in both versions, so every one of them has its colour in 26.4. */
    private static void paint(ZipFile old, ZipFile modern, String metal) throws IOException {
        BufferedImage iron = read(modern, NEW + "iron");
        BufferedImage wanted = read(modern, NEW + metal);
        Map<Integer, Map<Integer, Integer>> counts = new TreeMap<>();
        for (int y = 0; y < iron.getHeight(); y++) {
            for (int x = 0; x < iron.getWidth(); x++) {
                int from = iron.getRGB(x, y);
                int to = wanted.getRGB(x, y);
                if (from >>> 24 != 0 && to >>> 24 != 0) counts.computeIfAbsent(from, key -> new HashMap<>())
                    .merge(to, 1, Integer::sum);
            }
        }
        BufferedImage result = read(old, OLD + "iron");
        for (int y = 0; y < result.getHeight(); y++) {
            for (int x = 0; x < result.getWidth(); x++) {
                int color = result.getRGB(x, y);
                if (color >>> 24 == 0) continue;
                int nearest = counts.keySet()
                    .stream()
                    .min((a, b) -> Integer.compare(distance(a, color), distance(b, color)))
                    .get();
                result.setRGB(x, y, getMostFrequent(counts.get(nearest)));
            }
        }
        File file = new File(OUT + metal + ".png");
        file.getParentFile()
            .mkdirs();
        ImageIO.write(result, "png", file);
    }

    private static int distance(int a, int b) {
        int red = (a >> 16 & 255) - (b >> 16 & 255);
        int green = (a >> 8 & 255) - (b >> 8 & 255);
        int blue = (a & 255) - (b & 255);
        return red * red + green * green + blue * blue;
    }

    /** The most frequent colour. */
    private static int getMostFrequent(Map<Integer, Integer> colors) {
        return colors.entrySet()
            .stream()
            .max((a, b) -> !a.getValue().equals(b.getValue()) ? Integer.compare(a.getValue(), b.getValue()) : Integer.compare(a.getKey(), b.getKey()))
            .get()
            .getKey();
    }

    private static BufferedImage read(ZipFile jar, String name) throws IOException {
        try (InputStream stream = jar.getInputStream(jar.getEntry(name + ".png"))) {
            BufferedImage image = ImageIO.read(stream);
            BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            result.getGraphics()
                .drawImage(image, 0, 0, null);
            return result;
        }
    }
}
