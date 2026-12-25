package com.marrybye.retromcrenewed.common.client.text;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.util.ResourceLocation;

import com.google.common.base.Charsets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.util.ModuleLogger;

/**
 * The font of 26.4 for the font renderers of 1.7.10. Letters of full size come from the pictures that
 * {@code font/default.json} lists, all other characters from {@link UnicodeGlyphs}. The renderers keep their own loop
 * over the text and only ask here for the width of a character and for its picture.
 * <p>
 * Books of mods ask for the Unicode font, because their pages need narrow letters. They get the same letters, but
 * smaller.
 */
public final class ModernFont implements IResourceManagerReloadListener {

    public static final ModernFont INSTANCE = new ModernFont();

    private static final ModuleLogger LOG = new ModuleLogger("text", () -> false);
    private static final ResourceLocation VANILLA_FONT = new ResourceLocation("textures/font/ascii.png");
    private static final ResourceLocation ASCII = new ResourceLocation(RetroMCRenewed.MODID, "textures/font/ascii.png");
    private static final ResourceLocation DEFINITION = new ResourceLocation(RetroMCRenewed.MODID, "font/default.json");
    private static final ResourceLocation UNICODE_DEFINITION = new ResourceLocation(
        RetroMCRenewed.MODID,
        "font/unifont.json");
    /** Distance of the line that letters stand on from the top of a text. */
    private static final int BASELINE = 7;
    private static final Glyph SPACE = new Glyph(4, 0.0F);

    private final Random random = new Random();
    private final Map<Character, Glyph> letters = new HashMap<>();
    /** For scrambled text, which must not change its width. */
    private final Map<Integer, List<Glyph>> lettersByAdvance = new HashMap<>();
    /** Every character that was needed so far; one table for the option that wants only Unifont. */
    private final Glyph[] glyphs = new Glyph[0x10000];
    private final Glyph[] unicodeOnly = new Glyph[0x10000];
    private UnicodeGlyphs unicode;
    private boolean loaded;
    /** The option of the text module. */
    private static boolean enabled;

    private ModernFont() {}

    public static void setEnabled(boolean modern) {
        enabled = modern;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    /**
     * Mods have fonts of their own, and the enchanting table has the galactic one. The loading screen of Forge draws
     * in another thread, which cannot use the textures of the game.
     */
    public static boolean replaces(ResourceLocation texture) {
        return enabled && INSTANCE.loaded
            && VANILLA_FONT.equals(texture)
            && Minecraft.getMinecraft()
                .func_152345_ab();
    }

    @Override
    public void onResourceManagerReload(IResourceManager resources) {
        this.letters.clear();
        this.lettersByAdvance.clear();
        Arrays.fill(this.glyphs, null);
        try {
            for (JsonElement provider : readProviders(resources, DEFINITION)) {
                addLetters(resources, provider.getAsJsonObject());
            }
            if (this.unicode == null) this.unicode = readUnicode(resources);
            this.loaded = true;
        } catch (IOException | RuntimeException e) {
            this.loaded = false;
            LOG.error("Cannot read the font of 26.4, the one of 1.7.10 stays", e);
        }
    }

    private static JsonArray readProviders(IResourceManager resources, ResourceLocation file) throws IOException {
        try (Reader reader = new InputStreamReader(
            resources.getResource(file)
                .getInputStream(),
            Charsets.UTF_8)) {
            return new JsonParser().parse(reader)
                .getAsJsonObject()
                .getAsJsonArray("providers");
        }
    }

    private static UnicodeGlyphs readUnicode(IResourceManager resources) throws IOException {
        JsonObject provider = readProviders(resources, UNICODE_DEFINITION).get(0)
            .getAsJsonObject();
        ResourceLocation archive = new ResourceLocation(
            provider.get("hex_file")
                .getAsString());
        try (InputStream stream = resources.getResource(archive)
            .getInputStream()) {
            return new UnicodeGlyphs(stream, provider.getAsJsonArray("size_overrides"));
        }
    }

    /** The {@code bitmap} provider of 26.4. The first picture that has a character wins. */
    private void addLetters(IResourceManager resources, JsonObject provider) throws IOException {
        ResourceLocation file = new ResourceLocation(
            provider.get("file")
                .getAsString());
        ResourceLocation texture = new ResourceLocation(file.getResourceDomain(), "textures/" + file.getResourcePath());
        // The one picture that 1.7.10 has too: a resource pack with its own letters wins.
        if (texture.equals(ASCII) && resources.getAllResources(VANILLA_FONT)
            .size() > 1) texture = VANILLA_FONT;
        BufferedImage image;
        try (InputStream stream = resources.getResource(texture)
            .getInputStream()) {
            image = ImageIO.read(stream);
        }
        JsonArray lines = provider.getAsJsonArray("chars");
        int height = provider.has("height") ? provider.get("height")
            .getAsInt() : 8;
        int ascent = provider.get("ascent")
            .getAsInt();
        int cellHeight = image.getHeight() / lines.size();
        // A resource pack may have a larger picture.
        float scale = (float) height / cellHeight;
        for (int line = 0; line < lines.size(); line++) {
            String characters = lines.get(line)
                .getAsString();
            int cellWidth = image.getWidth() / characters.length();
            for (int column = 0; column < characters.length(); column++) {
                char c = characters.charAt(column);
                if (c == 0 || c == ' ' || this.letters.containsKey(c)) continue;
                int x = column * cellWidth;
                int y = line * cellHeight;
                int width = getWidth(image, x, y, cellWidth, cellHeight);
                Glyph glyph = new Glyph((int) (0.5F + width * scale) + 1, 1.0F);
                glyph.texture = texture;
                glyph.minU = (float) x / image.getWidth();
                glyph.maxU = (float) (x + width) / image.getWidth();
                glyph.minV = (float) y / image.getHeight();
                glyph.maxV = (float) (y + cellHeight) / image.getHeight();
                glyph.top = BASELINE - ascent;
                glyph.width = width * scale;
                glyph.height = height;
                this.letters.put(c, glyph);
                this.lettersByAdvance.computeIfAbsent(glyph.advance, advance -> new ArrayList<>())
                    .add(glyph);
            }
        }
    }

    /** Up to the last column with a visible pixel. */
    private static int getWidth(BufferedImage image, int x, int y, int cellWidth, int cellHeight) {
        for (int width = cellWidth; width > 0; width--) {
            for (int row = 0; row < cellHeight; row++) {
                if (image.getRGB(x + width - 1, y + row) >>> 24 != 0) return width;
            }
        }
        return 0;
    }

    private Glyph get(char c) {
        if (c == ' ') return SPACE;
        // The option of the player for the small font works as in 26.4.
        boolean small = Minecraft.getMinecraft().gameSettings.forceUnicodeFont;
        Glyph[] known = small ? this.unicodeOnly : this.glyphs;
        Glyph glyph = known[c];
        if (glyph == null) {
            glyph = small ? null : this.letters.get(c);
            if (glyph == null) glyph = this.unicode.get(c);
            known[c] = glyph;
        }
        return glyph;
    }

    /** @param small whether the renderer wants the Unicode font */
    public static int getAdvance(char c, boolean small) {
        return INSTANCE.get(c)
            .getAdvance(small);
    }

    /**
     * What {@code FontRenderer.getStringWidth} counts, in one go. A colour also ends bold letters here, as it does when
     * the text is drawn.
     */
    public static int getWidth(String text, boolean small) {
        int width = 0;
        boolean bold = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\u00a7') {
                if (++i >= text.length()) break;
                char code = Character.toLowerCase(text.charAt(i));
                if (code == 'l') bold = true;
                else if (code < 'k' || code > 'o') bold = false;
                continue;
            }
            int advance = getAdvance(c, small);
            width += bold && advance > 0 ? advance + 1 : advance;
        }
        return width;
    }

    /**
     * Draws one character, twice if it is bold, and returns the distance to the next one.
     *
     * @param x     where the renderer of 1.7.10 would draw its own character
     * @param index in the font of 1.7.10, -1 for a character that only its Unicode font has
     * @param small whether the renderer wants the Unicode font
     */
    public static float draw(char c, float x, float y, int index, boolean small, boolean italic, boolean bold,
        boolean scrambled, boolean shadow) {
        Glyph glyph = INSTANCE.get(c);
        if (glyph.texture == null) return glyph.getAdvance(small);
        if (shadow) {
            // The shadow of the Unicode font has been moved back already, although not all of these characters are
            // from Unifont here.
            float moved = c == 0 || index == -1 || small ? small ? 0.5F : 1.0F : 0.0F;
            float offset = glyph.offset * glyph.getScale(small);
            x += moved - 1.0F + offset;
            y += moved - 1.0F + offset;
        }
        if (scrambled) glyph = INSTANCE.scramble(glyph);
        float scale = glyph.getScale(small);
        draw(glyph, x, y, scale, italic);
        if (bold) draw(glyph, x + glyph.offset * scale, y, scale, italic);
        return glyph.getAdvance(small);
    }

    private Glyph scramble(Glyph glyph) {
        List<Glyph> others = this.lettersByAdvance.get(glyph.advance);
        return others == null ? glyph : others.get(this.random.nextInt(others.size()));
    }

    private static void draw(Glyph glyph, float x, float y, float scale, boolean italic) {
        // Smaller letters stand on the same line.
        float top = y + BASELINE + (glyph.top - BASELINE) * scale;
        float bottom = top + glyph.height * scale;
        float right = x + glyph.width * scale;
        // Letters lean around the middle of the line.
        float topShift = italic ? (1.0F - 0.25F * glyph.top) * scale : 0.0F;
        float bottomShift = italic ? (1.0F - 0.25F * (glyph.top + glyph.height)) * scale : 0.0F;
        GlyphBatch.add(glyph, x, top, right, bottom, topShift, bottomShift);
    }
}
