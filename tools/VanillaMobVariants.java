import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;

import javax.imageio.ImageIO;

/**
 * Copies the 18 default 26.4 player skins as clean RGBA PNGs and draws three Jappa-style skin variations each for
 * vanilla zombies (adult and baby), spiders, creepers and endermen from the 26.4 base textures in
 * {@code tools/texture_input/mob/}. Run from the project root: {@code java tools/VanillaMobVariants.java}.
 */
public class VanillaMobVariants {

    private static final String MOB_IN = "tools/texture_input/mob/";
    private static final String PLAYER_IN = "ref/assets/minecraft/textures/entity/player/";
    private static final String OUT = "src/main/resources/assets/retromcrenewed/textures/entity/";

    private static final String[] PLAYER_MODELS = { "slim", "wide" };
    private static final String[] PLAYER_NAMES = { "alex", "ari", "efe", "kai", "makena", "noor", "steve", "sunny",
        "zuri" };

    // Jappa-style hue-shifted palettes (dark cool shadow -> warm highlight)
    private static final int[] SKIN_WARM_OLIVE = { 0x2F4423, 0x415D2E, 0x56773B, 0x6E8E4A, 0x8AA65E };
    private static final int[] SKIN_COOL_TEAL = { 0x233E37, 0x31564A, 0x43705E, 0x5B8B75, 0x77A48C };
    private static final int[] SKIN_PALE_LICHEN = { 0x354734, 0x496145, 0x607B59, 0x7B9670, 0x99B08B };

    // Zombie outfits inspired by the 26.4 player skins (Noor terracotta, Sunny ochre, Efe/Kai plum)
    private static final int[] TUNIC_TERRACOTTA = { 0x4F241B, 0x733625, 0x984C32, 0xB86746, 0xD28460 };
    private static final int[] PANTS_SLATE_BROWN = { 0x231E1D, 0x332B28, 0x463B36, 0x5A4C45, 0x706057 };
    private static final int[] TUNIC_OCHRE = { 0x4B3918, 0x6D5320, 0x91712C, 0xB38F3D, 0xCFAF59 };
    private static final int[] PANTS_DENIM = { 0x1D2535, 0x2A3850, 0x394D6B, 0x4D6586, 0x6680A1 };
    private static final int[] TUNIC_PLUM = { 0x321B30, 0x4B2848, 0x683862, 0x844C7C, 0x9E6695 };
    private static final int[] PANTS_MOSS_GREY = { 0x222624, 0x313834, 0x444D47, 0x59645C, 0x717D74 };

    // Spider chitin palettes
    private static final int[] SPIDER_RUSSET = { 0x1D110E, 0x301B15, 0x47281E, 0x623A2A, 0x80503B };
    private static final int[] SPIDER_RUSSET_MARK = { 0x5D3322, 0x7D4830, 0x9F6344, 0xBC805E };
    private static final int[] SPIDER_SLATE = { 0x14171D, 0x212731, 0x323B48, 0x475363, 0x637183 };
    private static final int[] SPIDER_SLATE_MARK = { 0x525F70, 0x708094, 0x91A2B5, 0xB2C2D3 };
    private static final int[] SPIDER_UMBER = { 0x1A1812, 0x2B271C, 0x403A27, 0x585035, 0x736947 };
    private static final int[] SPIDER_UMBER_MARK = { 0x5A562B, 0x78733A, 0x98924C, 0xB6B064 };

    // Creeper foliage palettes
    private static final int[] CREEPER_MEADOW = { 0x173F1A, 0x245D23, 0x377D2D, 0x52A03C, 0x79C255, 0xA4DE7A };
    private static final int[] CREEPER_LICHEN = { 0x234232, 0x355F48, 0x4E8062, 0x6FA381, 0x96C4A4, 0xBEDFC7 };
    private static final int[] CREEPER_FERN = { 0x1C3315, 0x2C4E1D, 0x416C26, 0x5B8B32, 0x7BA944, 0x9EC462 };

    // Enderman void palettes
    private static final int[] ENDER_INDIGO = { 0x0A0812, 0x120E1F, 0x1D1631, 0x2C2248, 0x423368 };
    private static final int[] ENDER_STARLIGHT = { 0x090A0D, 0x12141B, 0x1E222D, 0x2E3444, 0x495266 };
    private static final int[] ENDER_DUSK = { 0x0E0810, 0x1A0F1D, 0x2A182F, 0x3E2445, 0x593662 };

    public static void main(String[] args) throws Exception {
        copyPlayerSkins();
        generateZombies(false);
        generateZombies(true);
        generateSpiders();
        generateCreepers();
        generateEndermen();
        System.out.println("Generated 18 default player skins + 15 Jappa-style vanilla mob skin variants.");
    }

    private static void copyPlayerSkins() throws IOException {
        File root = new File(PLAYER_IN);
        if (!root.isDirectory()) return;
        for (String model : PLAYER_MODELS) {
            for (String name : PLAYER_NAMES) {
                File src = new File(root, model + "/" + name + ".png");
                if (!src.isFile()) continue;
                BufferedImage raw = ImageIO.read(src);
                BufferedImage rgba = toRgba(raw);
                write(rgba, "player/" + model + "/" + name + ".png");
            }
        }
    }

    private static void generateZombies(boolean baby) throws IOException {
        BufferedImage base = toRgba(ImageIO.read(new File(MOB_IN + (baby ? "zombie_baby.png" : "zombie.png"))));
        String prefix = baby ? "zombie/zombie_baby_variant_" : "zombie/zombie_variant_";
        int[][][] sets = { { SKIN_WARM_OLIVE, TUNIC_TERRACOTTA, PANTS_SLATE_BROWN },
            { SKIN_COOL_TEAL, TUNIC_OCHRE, PANTS_DENIM }, { SKIN_PALE_LICHEN, TUNIC_PLUM, PANTS_MOSS_GREY } };
        int[] beltColors = { 0x3D2618, 0x2F2924, 0x2B1E28 };
        int[] buckleColors = { 0xD6A84B, 0xA8B0B8, 0xC88A52 };

        for (int v = 0; v < 3; v++) {
            BufferedImage img = copy(base);
            Random rng = new Random(1000L + v * 97L + (baby ? 7 : 0));
            int[] skin = sets[v][0];
            int[] shirt = sets[v][1];
            int[] pants = sets[v][2];

            for (int y = 0; y < img.getHeight(); y++) {
                for (int x = 0; x < img.getWidth(); x++) {
                    int argb = img.getRGB(x, y);
                    int a = argb >>> 24;
                    if (a == 0) continue;
                    int r = argb >> 16 & 255;
                    int g = argb >> 8 & 255;
                    int b = argb & 255;
                    float[] hsb = Color.RGBtoHSB(r, g, b, null);
                    float lum = (0.299F * r + 0.587F * g + 0.114F * b) / 255.0F;

                    // Classify pixel by color & UV region of the 26.4 zombie texture
                    boolean isEyeOrDark = lum < 0.14F;
                    boolean isGreenSkin = g > r + 8 && g > b + 6 && hsb[0] > 0.18F && hsb[0] < 0.45F;
                    boolean isTealShirt = b >= r + 10 && g >= r + 8 && (y >= 16);
                    boolean isBluePants = b > r + 12 && b > g + 6 && (y >= 16 && x < 16);

                    int mapped;
                    if (isEyeOrDark) {
                        // Slightly soften pure black eyes/creases with cool Jappa tint
                        mapped = mix(argb, skin[0], 0.25F);
                    } else if (isGreenSkin) {
                        mapped = mapPalette(skin, clamp01(lum * 1.35F - 0.12F));
                    } else if (isBluePants) {
                        mapped = mapPalette(pants, clamp01(lum * 1.45F - 0.10F));
                    } else if (isTealShirt) {
                        mapped = mapPalette(shirt, clamp01(lum * 1.35F - 0.12F));
                    } else {
                        // Boots, hair, or neutral shading
                        if (y < 16) {
                            // Hair / top of head
                            mapped = mapPalette(skin, clamp01(lum * 1.15F - 0.18F));
                        } else if (x < 16) {
                            mapped = mapPalette(pants, clamp01(lum * 1.25F - 0.12F));
                        } else {
                            mapped = mapPalette(shirt, clamp01(lum * 1.25F - 0.12F));
                        }
                    }

                    // Subtle Jappa fabric / weathered grain
                    if (!isEyeOrDark && rng.nextInt(9) == 0) {
                        mapped = shiftBrightness(mapped, rng.nextBoolean() ? 1.07F : 0.93F);
                    }
                    img.setRGB(x, y, (a << 24) | (mapped & 0xFFFFFF));
                }
            }

            // Crisp Jappa outfit details on adult torso (front torso: x=20..27, y=20..31; back: x=32..39, y=20..31)
            if (!baby) {
                int beltY = 29;
                for (int x = 16; x < 40; x++) {
                    if ((img.getRGB(x, beltY) >>> 24) != 0) {
                        img.setRGB(x, beltY, 0xFF000000 | beltColors[v]);
                    }
                }
                // Belt buckle on front center (x=23..24, y=29)
                img.setRGB(23, beltY, 0xFF000000 | buckleColors[v]);
                img.setRGB(24, beltY, 0xFF000000 | shiftBrightness(buckleColors[v], 0.85F));
                // Subtle collar / neckline accent on front torso top (y=20)
                for (int x = 22; x <= 25; x++) {
                    img.setRGB(x, 20, 0xFF000000 | skin[1]);
                }
                if (v == 0) {
                    // Variant 1: rolled sleeve cuff accent
                    for (int x = 40; x < 56; x++) {
                        if ((img.getRGB(x, 24) >>> 24) != 0) {
                            img.setRGB(x, 24, 0xFF000000 | shirt[0]);
                        }
                    }
                } else if (v == 1) {
                    // Variant 2: vest opening stripe down front torso
                    for (int y = 21; y < 29; y++) {
                        img.setRGB(23, y, 0xFF000000 | PANTS_SLATE_BROWN[1]);
                        img.setRGB(24, y, 0xFF000000 | PANTS_SLATE_BROWN[2]);
                    }
                } else {
                    // Variant 3: coat lapels & stitched hem
                    img.setRGB(21, 21, 0xFF000000 | shirt[4]);
                    img.setRGB(26, 21, 0xFF000000 | shirt[4]);
                    img.setRGB(22, 22, 0xFF000000 | shirt[3]);
                    img.setRGB(25, 22, 0xFF000000 | shirt[3]);
                }
            }
            write(img, prefix + (v + 1) + ".png");
        }
    }

    private static void generateSpiders() throws IOException {
        BufferedImage base = toRgba(ImageIO.read(new File(MOB_IN + "spider.png")));
        int[][][] sets = { { SPIDER_RUSSET, SPIDER_RUSSET_MARK }, { SPIDER_SLATE, SPIDER_SLATE_MARK },
            { SPIDER_UMBER, SPIDER_UMBER_MARK } };

        for (int v = 0; v < 3; v++) {
            BufferedImage img = copy(base);
            int[] body = sets[v][0];
            int[] mark = sets[v][1];

            for (int y = 0; y < img.getHeight(); y++) {
                for (int x = 0; x < img.getWidth(); x++) {
                    int argb = img.getRGB(x, y);
                    int a = argb >>> 24;
                    if (a == 0) continue;
                    int r = argb >> 16 & 255;
                    int g = argb >> 8 & 255;
                    int b = argb & 255;
                    // Keep red spider eyes intact!
                    if (r > g + 25 && r > b + 25) continue;
                    float lum = (0.299F * r + 0.587F * g + 0.114F * b) / 255.0F;
                    int mapped = mapPalette(body, clamp01(lum * 2.2F));
                    img.setRGB(x, y, (a << 24) | (mapped & 0xFFFFFF));
                }
            }

            // Add Jappa-style dorsal abdomen markings (top of abdomen: x=12..21, y=0..11) and banded leg joints
            for (int y = 2; y <= 10; y++) {
                for (int x = 13; x <= 20; x++) {
                    if ((img.getRGB(x, y) >>> 24) == 0) continue;
                    int dx = Math.abs((x * 2 - 33)); // symmetry around x=16.5
                    boolean chevron = (v == 0 && ((y + dx / 2) % 3 == 0) && dx <= 5)
                        || (v == 1 && dx <= (y >= 4 && y <= 8 ? 3 : 1))
                        || (v == 2 && (dx == 3 || dx == 5) && y >= 3 && y <= 9);
                    if (chevron) {
                        int shade = Math.min(mark.length - 1, Math.max(0, (y - 2) / 3));
                        img.setRGB(x, y, 0xFF000000 | mark[shade]);
                    }
                }
            }
            // Subtle banded leg joints (legs UV: x=18..53, y=0..5)
            for (int x = 22; x <= 48; x += 4) {
                for (int y = 0; y < 6; y++) {
                    if ((img.getRGB(x, y) >>> 24) != 0) {
                        img.setRGB(x, y, 0xFF000000 | mark[1]);
                    }
                }
            }
            write(img, "spider/spider_variant_" + (v + 1) + ".png");
        }
    }

    private static void generateCreepers() throws IOException {
        BufferedImage base = toRgba(ImageIO.read(new File(MOB_IN + "creeper.png")));
        int[][] palettes = { CREEPER_MEADOW, CREEPER_LICHEN, CREEPER_FERN };

        for (int v = 0; v < 3; v++) {
            BufferedImage img = copy(base);
            int[] pal = palettes[v];
            Random rng = new Random(3000L + v * 131L);

            for (int y = 0; y < img.getHeight(); y++) {
                for (int x = 0; x < img.getWidth(); x++) {
                    int argb = img.getRGB(x, y);
                    int a = argb >>> 24;
                    if (a == 0) continue;
                    int r = argb >> 16 & 255;
                    int g = argb >> 8 & 255;
                    int b = argb & 255;
                    float lum = (0.299F * r + 0.587F * g + 0.114F * b) / 255.0F;
                    // Keep iconic dark creeper face crisp and unmistakable
                    if (lum < 0.18F) {
                        img.setRGB(x, y, (a << 24) | (mix(argb, pal[0], 0.20F) & 0xFFFFFF));
                        continue;
                    }
                    // Subtle vertical gradient (darker feet, brighter crown) + organic leaf dappled grain
                    float heightBias = y >= 22 ? -0.08F : (y <= 10 ? 0.06F : 0.0F);
                    float dapple = (rng.nextFloat() - 0.5F) * 0.10F;
                    int mapped = mapPalette(pal, clamp01(lum * 1.15F - 0.06F + heightBias + dapple));
                    img.setRGB(x, y, (a << 24) | (mapped & 0xFFFFFF));
                }
            }
            write(img, "creeper/creeper_variant_" + (v + 1) + ".png");
        }
    }

    private static void generateEndermen() throws IOException {
        BufferedImage base = toRgba(ImageIO.read(new File(MOB_IN + "enderman.png")));
        int[][] palettes = { ENDER_INDIGO, ENDER_STARLIGHT, ENDER_DUSK };
        int[] accents = { 0x8A56C9, 0xA8B8D8, 0xB85EA8 };

        for (int v = 0; v < 3; v++) {
            BufferedImage img = copy(base);
            int[] pal = palettes[v];
            int accent = accents[v];
            Random rng = new Random(5000L + v * 173L);

            for (int y = 0; y < img.getHeight(); y++) {
                for (int x = 0; x < img.getWidth(); x++) {
                    int argb = img.getRGB(x, y);
                    int a = argb >>> 24;
                    if (a == 0) continue;
                    int r = argb >> 16 & 255;
                    int g = argb >> 8 & 255;
                    int b = argb & 255;
                    float lum = (0.299F * r + 0.587F * g + 0.114F * b) / 255.0F;
                    int mapped = mapPalette(pal, clamp01(lum * 4.5F));
                    // Subtle void-speckle / rim shimmer on torso and limbs (avoid face eyes area)
                    boolean isFace = (x >= 8 && x < 16 && y >= 8 && y < 16);
                    if (!isFace && rng.nextInt(38) == 0) {
                        mapped = mix(mapped, accent, 0.45F);
                    }
                    img.setRGB(x, y, (a << 24) | (mapped & 0xFFFFFF));
                }
            }
            write(img, "enderman/enderman_variant_" + (v + 1) + ".png");
        }
    }

    private static BufferedImage toRgba(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                out.setRGB(x, y, src.getRGB(x, y));
            }
        }
        return out;
    }

    private static BufferedImage copy(BufferedImage src) {
        return toRgba(src);
    }

    private static int mapPalette(int[] palette, float t) {
        float scaled = clamp01(t) * (palette.length - 1);
        int i = Math.min(palette.length - 2, (int) scaled);
        float frac = scaled - i;
        return mix(palette[i], palette[i + 1], frac);
    }

    private static int mix(int c1, int c2, float t) {
        int r1 = c1 >> 16 & 255, g1 = c1 >> 8 & 255, b1 = c1 & 255;
        int r2 = c2 >> 16 & 255, g2 = c2 >> 8 & 255, b2 = c2 & 255;
        int r = Math.round(r1 + (r2 - r1) * t);
        int g = Math.round(g1 + (g2 - g1) * t);
        int b = Math.round(b1 + (b2 - b1) * t);
        return (r << 16) | (g << 8) | b;
    }

    private static int shiftBrightness(int rgb, float factor) {
        int r = Math.min(255, Math.max(0, Math.round((rgb >> 16 & 255) * factor)));
        int g = Math.min(255, Math.max(0, Math.round((rgb >> 8 & 255) * factor)));
        int b = Math.min(255, Math.max(0, Math.round((rgb & 255) * factor)));
        return (r << 16) | (g << 8) | b;
    }

    private static float clamp01(float v) {
        return Math.max(0.0F, Math.min(1.0F, v));
    }

    private static void write(BufferedImage img, String relative) throws IOException {
        File file = new File(OUT + relative);
        file.getParentFile()
            .mkdirs();
        ImageIO.write(img, "PNG", file);
    }
}
