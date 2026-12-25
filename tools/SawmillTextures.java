import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;

import javax.imageio.ImageIO;

/**
 * Makes the textures of the sawmill out of those of the stonecutter: its grey pixels get the colours of oak, the darkest
 * ones the darkest. Run from the repository root: {@code java tools/SawmillTextures.java}
 */
public class SawmillTextures {

    private static final String BLOCKS = "src/main/resources/assets/retromcrenewed/textures/blocks/";

    public static void main(String[] args) throws Exception {
        int[] wood = pixels(read("stripped_oak_log"));
        Integer[] colors = Arrays.stream(wood).boxed().toArray(Integer[]::new);
        Arrays.sort(colors, (a, b) -> Integer.compare(light(a), light(b)));
        for (String part : new String[] { "side", "top", "bottom" }) {
            BufferedImage image = read("stonecutter_" + part);
            int[] lights = Arrays.stream(pixels(image)).filter(SawmillTextures::isStone).map(SawmillTextures::light)
                .sorted().toArray();
            for (int x = 0; x < 16; x++) {
                for (int y = 0; y < 16; y++) {
                    int pixel = image.getRGB(x, y);
                    if (!isStone(pixel)) continue;
                    int light = light(pixel);
                    long darker = Arrays.stream(lights).filter(other -> other < light).count();
                    long equal = Arrays.stream(lights).filter(other -> other == light).count();
                    int rank = (int) ((darker + equal / 2) * (colors.length - 1) / lights.length);
                    image.setRGB(x, y, colors[rank]);
                }
            }
            ImageIO.write(image, "png", new File(BLOCKS + "sawmill_" + part + ".png"));
        }
    }

    private static BufferedImage read(String name) throws Exception {
        BufferedImage source = ImageIO.read(new File(BLOCKS + name + ".png"));
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        image.createGraphics().drawImage(source, 0, 0, null);
        return image;
    }

    private static int[] pixels(BufferedImage image) {
        return image.getRGB(0, 0, 16, 16, null, 0, 16);
    }

    private static boolean isStone(int color) {
        int r = color >> 16 & 255;
        int b = color & 255;
        return color >>> 24 != 0 && Math.abs(r - b) < 12;
    }

    private static int light(int color) {
        return (color >> 16 & 255) + (color >> 8 & 255) + (color & 255);
    }
}
