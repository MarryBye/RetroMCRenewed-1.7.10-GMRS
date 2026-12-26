import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.zip.ZipFile;

import javax.imageio.ImageIO;

/**
 * Makes the colourless patterns for the blocks of raw ore from those of 26.4: three for metals, and that of amethyst for
 * crystals. Run it from the project folder: java tools/RawBlockPatterns.java &lt;26.4 client.jar&gt;
 */
public class RawBlockPatterns {

    private static final String[] SOURCES = { "raw_iron_block", "raw_gold_block", "raw_copper_block", "amethyst_block" };
    private static final String TARGET = "src/main/resources/assets/retromcrenewed/textures/blocks/raw_block_";
    /** The brightness that the game shows as the colour of the ore itself. */
    private static final double MIDDLE = 118;
    /** The spread of brightness, so that all patterns are equally rough. */
    private static final double SPREAD = 38;

    public static void main(String[] args) throws IOException {
        try (ZipFile jar = new ZipFile(args[0])) {
            for (int i = 0; i < SOURCES.length; i++) {
                BufferedImage source = ImageIO.read(
                    jar.getInputStream(jar.getEntry("assets/minecraft/textures/block/" + SOURCES[i] + ".png")));
                ImageIO.write(makePattern(source), "png", new File(TARGET + (i + 1) + ".png"));
            }
        }
    }

    private static BufferedImage makePattern(BufferedImage source) {
        int size = source.getWidth();
        double[] light = new double[size * size];
        double sum = 0;
        double squares = 0;
        for (int i = 0; i < light.length; i++) {
            int color = source.getRGB(i % size, i / size);
            light[i] = 0.299 * (color >> 16 & 255) + 0.587 * (color >> 8 & 255) + 0.114 * (color & 255);
            sum += light[i];
            squares += light[i] * light[i];
        }
        double mean = sum / light.length;
        double deviation = Math.sqrt(squares / light.length - mean * mean);
        BufferedImage pattern = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        for (int i = 0; i < light.length; i++) {
            int gray = (int) Math.round(Math.max(20, Math.min(255, MIDDLE + (light[i] - mean) / deviation * SPREAD)));
            pattern.setRGB(i % size, i / size, 0xFF000000 | gray * 0x010101);
        }
        return pattern;
    }
}
