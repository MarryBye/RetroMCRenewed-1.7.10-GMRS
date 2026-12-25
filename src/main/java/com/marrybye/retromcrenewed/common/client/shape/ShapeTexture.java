package com.marrybye.retromcrenewed.common.client.shape;

import java.awt.image.BufferedImage;
import java.util.Arrays;

/** Gives a texture of 26.4 the colours of another block, so that every material can have every pattern. */
final class ShapeTexture {

    /** Smooth materials get at least this part of the contrast of the pattern. */
    private static final double MIN_CONTRAST = 0.6D;
    private static final int OPAQUE = 255;

    private ShapeTexture() {}

    /**
     * The darkest pixels of the pattern get the darkest colours of the material and so on. Animated materials give
     * their first frame. The holes of the pattern stay.
     */
    static BufferedImage paint(BufferedImage material, BufferedImage pattern) {
        int[] colors = getSortedColors(material);
        int width = pattern.getWidth();
        int height = Math.min(width, pattern.getHeight());
        int[] pixels = pattern.getRGB(0, 0, width, height, null, 0, width);
        double[] lights = new double[pixels.length];
        int count = 0;
        for (int pixel : pixels) {
            if (pixel >>> 24 != 0) lights[count++] = getLight(pixel);
        }
        lights = Arrays.copyOf(lights, count);
        Arrays.sort(lights);
        double patternMean = getMean(lights);
        double patternSpread = getSpread(lights, patternMean);
        double[] materialLights = Arrays.stream(colors)
            .mapToDouble(ShapeTexture::getLight)
            .toArray();
        double mean = getMean(materialLights);
        double contrast = patternSpread == 0 ? 0
            : Math.max(getSpread(materialLights, mean), MIN_CONTRAST * patternSpread) / patternSpread;

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int i = 0; i < pixels.length; i++) {
            int alpha = pixels[i] >>> 24;
            if (alpha == 0) continue;
            double light = getLight(pixels[i]);
            int color = colors[getRank(lights, light) * (colors.length - 1) / Math.max(1, count - 1)];
            double wanted = mean + (light - patternMean) * contrast;
            result.setRGB(i % width, i / width, alpha << 24 | scale(color, wanted / Math.max(1, getLight(color))));
        }
        return result;
    }

    private static int[] getSortedColors(BufferedImage image) {
        int size = image.getWidth();
        int height = Math.min(size, image.getHeight());
        int[] pixels = Arrays.stream(image.getRGB(0, 0, size, height, null, 0, size))
            .filter(pixel -> pixel >>> 24 == OPAQUE)
            .toArray();
        if (pixels.length == 0) return new int[] { 0x808080 };
        return Arrays.stream(pixels)
            .boxed()
            .sorted((a, b) -> Double.compare(getLight(a), getLight(b)))
            .mapToInt(Integer::intValue)
            .toArray();
    }

    /** The middle of the pixels with this light. */
    private static int getRank(double[] sorted, double light) {
        int from = Arrays.binarySearch(sorted, light);
        int to = from;
        while (from > 0 && sorted[from - 1] == light) from--;
        while (to < sorted.length - 1 && sorted[to + 1] == light) to++;
        return (from + to) / 2;
    }

    private static double getLight(int color) {
        return 0.299D * (color >> 16 & 255) + 0.587D * (color >> 8 & 255) + 0.114D * (color & 255);
    }

    private static double getMean(double[] values) {
        return Arrays.stream(values)
            .average()
            .orElse(0);
    }

    private static double getSpread(double[] values, double mean) {
        return Math.sqrt(
            Arrays.stream(values)
                .map(value -> (value - mean) * (value - mean))
                .average()
                .orElse(0));
    }

    private static int scale(int color, double factor) {
        int r = Math.min(255, (int) Math.round((color >> 16 & 255) * Math.max(0, factor)));
        int g = Math.min(255, (int) Math.round((color >> 8 & 255) * Math.max(0, factor)));
        int b = Math.min(255, (int) Math.round((color & 255) * Math.max(0, factor)));
        return r << 16 | g << 8 | b;
    }
}
