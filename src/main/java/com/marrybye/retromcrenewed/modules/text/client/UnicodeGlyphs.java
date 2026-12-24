package com.marrybye.retromcrenewed.modules.text.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

import com.google.common.base.Charsets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** The {@code unihex} provider of 26.4: GNU Unifont, which is 16 pixels high and drawn at half that size. */
final class UnicodeGlyphs {

    private static final int CHARACTERS = 0x10000;
    private static final int ROWS = 16;
    /** A texture has the 256 characters with the same upper byte. */
    private static final int PAGE = 256;

    /** The rows of every character, with the leftmost pixel in the highest bit. */
    private final short[] rows = new short[CHARACTERS * ROWS];
    /** 8 or 16, and 0 for a character that the font does not have. */
    private final byte[] widths = new byte[CHARACTERS];
    /** First column in the upper and last one in the lower half; 0 when they follow from the pixels. */
    private final byte[] overrides = new byte[CHARACTERS];
    private final ResourceLocation[] pages = new ResourceLocation[CHARACTERS / PAGE];

    /** @param overrides {@code size_overrides} of the font definition */
    UnicodeGlyphs(InputStream archive, JsonArray overrides) throws IOException {
        try (ZipInputStream zip = new ZipInputStream(archive)) {
            for (ZipEntry entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry()) {
                if (entry.getName()
                    .endsWith(".hex")) read(new BufferedReader(new InputStreamReader(zip, Charsets.US_ASCII)));
            }
        }
        for (JsonElement element : overrides) {
            JsonObject range = element.getAsJsonObject();
            byte columns = (byte) (range.get("left")
                .getAsInt() << 4 | range.get("right")
                    .getAsInt());
            int last = range.get("to")
                .getAsString()
                .charAt(0);
            for (int c = range.get("from")
                .getAsString()
                .charAt(0); c <= last; c++) this.overrides[c] = columns;
        }
    }

    /** Lines like {@code 0041:0000000018242442427E424242420000}. The game has no characters above FFFF. */
    private void read(BufferedReader lines) throws IOException {
        for (String line = lines.readLine(); line != null; line = lines.readLine()) {
            int colon = line.indexOf(':');
            int c = colon < 0 ? CHARACTERS : Integer.parseInt(line.substring(0, colon), 16);
            if (c >= CHARACTERS) continue;
            int digits = (line.length() - colon - 1) / ROWS;
            // Wider ones do not exist below 10000.
            if (digits != 2 && digits != 4) continue;
            for (int row = 0; row < ROWS; row++) {
                int start = colon + 1 + row * digits;
                int pixels = Integer.parseInt(line.substring(start, start + digits), 16);
                this.rows[c * ROWS + row] = (short) (digits == 2 ? pixels << 8 : pixels);
            }
            this.widths[c] = (byte) (digits * 4);
        }
    }

    Glyph get(char c) {
        // Unifont shows invisible characters as boxes with their name, which 1.7.10 leaves out.
        if (this.widths[c] == 0 || Character.isISOControl(c) || Character.getType(c) == Character.FORMAT) {
            return Glyph.NONE;
        }
        int left;
        int right;
        if (this.overrides[c] != 0) {
            left = this.overrides[c] >> 4 & 15;
            right = this.overrides[c] & 15;
        } else {
            int mask = 0;
            for (int row = 0; row < ROWS; row++) mask |= this.rows[c * ROWS + row] & 0xFFFF;
            left = mask == 0 ? 0 : Integer.numberOfLeadingZeros(mask) - 16;
            right = mask == 0 ? this.widths[c] : 15 - Integer.numberOfTrailingZeros(mask);
        }
        int width = right - left + 1;
        Glyph glyph = new Glyph(width / 2 + 1, 0.5F);
        glyph.texture = getPage(c / PAGE);
        float x = c % 16 * 16 + left;
        float y = c % PAGE / 16 * 16;
        glyph.minU = x / PAGE;
        glyph.maxU = (x + Math.min(width, 16 - left)) / PAGE;
        glyph.minV = y / PAGE;
        glyph.maxV = (y + ROWS) / PAGE;
        glyph.width = Math.min(width, 16 - left) / 2.0F;
        glyph.height = ROWS / 2.0F;
        return glyph;
    }

    private ResourceLocation getPage(int page) {
        if (this.pages[page] == null) {
            DynamicTexture texture = new DynamicTexture(PAGE, PAGE);
            int[] pixels = texture.getTextureData();
            for (int i = 0; i < PAGE; i++) {
                for (int row = 0; row < ROWS; row++) {
                    int bits = this.rows[(page * PAGE + i) * ROWS + row];
                    int start = (i / 16 * ROWS + row) * PAGE + i % 16 * 16;
                    for (int column = 0; column < 16; column++) {
                        if ((bits >> 15 - column & 1) != 0) pixels[start + column] = 0xFFFFFFFF;
                    }
                }
            }
            texture.updateDynamicTexture();
            this.pages[page] = Minecraft.getMinecraft()
                .getTextureManager()
                .getDynamicTextureLocation("unifont_" + page, texture);
        }
        return this.pages[page];
    }
}
