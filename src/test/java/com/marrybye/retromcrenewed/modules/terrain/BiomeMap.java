package com.marrybye.retromcrenewed.modules.terrain;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeMap;
import java.util.function.IntPredicate;

import javax.imageio.ImageIO;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

/** A square map of biomes and what can be measured on it. */
final class BiomeMap {

    /** Blocks between two points of the map. */
    static final int STEP = 8;
    private static final int TILE = 64;

    final int size;
    final int[] ids;

    /**
     * @param blocks length of a side; the origin of the world is in the middle
     * @param clears whether nothing else uses layers at the same time
     */
    BiomeMap(GenLayer layer, int blocks, boolean clears) {
        this.size = blocks / STEP;
        this.ids = new int[size * size];
        int quarts = STEP / 4;
        for (int tileZ = 0; tileZ < size; tileZ += TILE) for (int tileX = 0; tileX < size; tileX += TILE) {
            int side = TILE * quarts;
            // The vanilla layers only give their memory back when they are told to.
            if (clears) IntCache.resetIntCache();
            int[] biomes = layer.getInts((tileX - size / 2) * quarts, (tileZ - size / 2) * quarts, side, side);
            for (int z = 0; z < TILE; z++) for (int x = 0; x < TILE; x++) {
                if (tileX + x < size && tileZ + z < size)
                    ids[tileX + x + (tileZ + z) * size] = biomes[x * quarts + z * quarts * side];
            }
        }
    }

    BiomeMap(int size, int[] ids) {
        this.size = size;
        this.ids = ids;
    }

    /** Narrow things like rivers and shores become a part of what is next to them. */
    BiomeMap without(IntPredicate narrow) {
        int[] filled = ids.clone();
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        for (int i = 0; i < filled.length; i++) {
            if (narrow.test(filled[i])) filled[i] = -1;
            else queue.add(i);
        }
        while (!queue.isEmpty()) {
            int cell = queue.poll();
            for (int next : neighbours(cell)) {
                if (next < 0 || filled[next] >= 0) continue;
                filled[next] = filled[cell];
                queue.add(next);
            }
        }
        return new BiomeMap(size, filled);
    }

    private int[] neighbours(int cell) {
        int x = cell % size;
        return new int[] { x > 0 ? cell - 1 : -1, x < size - 1 ? cell + 1 : -1, cell - size,
            cell + size < ids.length ? cell + size : -1 };
    }

    /** Connected areas of one biome as {id, points, 1 at the border of the map, 1 beside other land}. */
    List<int[]> patches(IntPredicate sea) {
        List<int[]> patches = new ArrayList<>();
        boolean[] seen = new boolean[ids.length];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        for (int start = 0; start < ids.length; start++) {
            if (seen[start]) continue;
            int[] patch = { ids[start], 0, 0, 0 };
            seen[start] = true;
            queue.add(start);
            while (!queue.isEmpty()) {
                int cell = queue.poll();
                patch[1]++;
                for (int next : neighbours(cell)) {
                    if (next < 0) patch[2] = 1;
                    else if (ids[next] != ids[start] && !sea.test(ids[next])) patch[3] = 1;
                    if (next >= 0 && !seen[next] && ids[next] == ids[start]) {
                        seen[next] = true;
                        queue.add(next);
                    }
                }
            }
            patches.add(patch);
        }
        return patches;
    }

    /** Share of the borders on land where snow lies beside warm land, or a desert beside a cold forest. */
    double harshBorders(IntPredicate sea) {
        int borders = 0;
        int harsh = 0;
        for (int i = 0; i < ids.length - size; i++) {
            for (int next : new int[] { i + 1, i + size }) {
                if (ids[next] == ids[i] || sea.test(ids[i]) || sea.test(ids[next])) continue;
                float a = BiomeGenBase.getBiome(ids[i]).temperature;
                float b = BiomeGenBase.getBiome(ids[next]).temperature;
                borders++;
                if (Math.min(a, b) < 0.15F && Math.max(a, b) >= 0.9F || Math.min(a, b) < 0.5F && Math.max(a, b) >= 1.2F)
                    harsh++;
            }
        }
        return (double) harsh / borders;
    }

    void write(File file) throws IOException {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        for (int i = 0; i < ids.length; i++) image.setRGB(i % size, i / size, color(ids[i]));
        file.getParentFile()
            .mkdirs();
        ImageIO.write(image, "png", file);
    }

    private static int color(int id) {
        BiomeGenBase biome = BiomeGenBase.getBiome(id);
        int hash = id * 0x9E3779B1;
        // Neighbouring kinds of one colour stay distinguishable.
        int color = biome.color;
        for (int shift = 0; shift < 24; shift += 8) {
            int channel = (color >> shift & 255) + (hash >>> 26 + shift / 8 & 31) - 16;
            color = color & ~(255 << shift) | Math.max(0, Math.min(255, channel)) << shift;
        }
        return color;
    }

    /** Shares, sizes and the number of scraps, as text. */
    static String describe(List<BiomeMap> maps, IntPredicate sea, IntPredicate narrow) {
        List<Integer> sizes = new ArrayList<>();
        TreeMap<String, long[]> biomes = new TreeMap<>();
        long land = 0;
        long scraps = 0;
        long scrapArea = 0;
        long area = 0;
        for (BiomeMap map : maps) {
            area += map.ids.length;
            for (int id : map.ids) biomes.computeIfAbsent(name(id), key -> new long[3])[0]++;
            for (int[] patch : map.without(narrow)
                .patches(sea)) {
                if (sea.test(patch[0])) continue;
                land += patch[1];
                sizes.add(patch[1]);
                if (patch[1] * STEP * STEP < 96 * 96 && patch[3] == 1 && patch[2] == 0) {
                    scraps++;
                    scrapArea += patch[1];
                }
                long[] biome = biomes.computeIfAbsent(name(patch[0]), key -> new long[3]);
                biome[1]++;
                biome[2] = Math.max(biome[2], patch[1]);
            }
        }
        Collections.sort(sizes);
        double point = STEP * STEP / 1.0E6;
        StringBuilder text = new StringBuilder();
        long giants = 0;
        for (int size : sizes) {
            if (size * point > 1.0) giants += size;
        }
        text.append(String.format("land %.1f km2 of %.1f, patches %d%n", land * point, area * point, sizes.size()));
        text.append(
            String.format(
                "scraps under 96x96: %d (%.1f per km2, %.2f%% of land); in patches over 1 km2: %.1f%% of land%n",
                scraps,
                scraps / (land * point),
                100.0 * scrapArea / land,
                100.0 * giants / land));
        text.append(
            String.format(
                "harsh borders: %.2f%%%n",
                100.0 * maps.stream()
                    .mapToDouble(
                        map -> map.without(narrow)
                            .harshBorders(sea))
                    .average()
                    .orElse(0.0)));
        text.append("size of the patch around a random point, km2:");
        for (double share : new double[] { 0.05, 0.25, 0.5, 0.75, 0.95, 1.0 }) {
            long limit = (long) (share * land);
            long sum = 0;
            for (int size : sizes) {
                sum += size;
                if (sum >= limit) {
                    text.append(String.format(" %d%%=%.3f", (int) (share * 100), size * point));
                    break;
                }
            }
        }
        text.append('\n');
        long total = area;
        biomes.entrySet()
            .stream()
            .sorted((a, b) -> Long.compare(b.getValue()[0], a.getValue()[0]))
            .forEach(
                entry -> text.append(
                    String.format(
                        "  %-24s %6.2f%%  patches %4d  largest %.2f%n",
                        entry.getKey(),
                        100.0 * entry.getValue()[0] / total,
                        entry.getValue()[1],
                        entry.getValue()[2] * point)));
        return text.toString();
    }

    static String name(int id) {
        BiomeGenBase biome = BiomeGenBase.getBiome(id);
        return biome == null ? "#" + id : biome.biomeName;
    }
}
