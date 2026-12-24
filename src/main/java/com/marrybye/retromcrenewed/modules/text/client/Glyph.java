package com.marrybye.retromcrenewed.modules.text.client;

import net.minecraft.util.ResourceLocation;

/** One character of the font. Sizes are in pixels of the text, positions in the texture go from 0 to 1. */
final class Glyph {

    /**
     * Size of the letters where a mod asks for the small Unicode font of 1.7.10. They are about as wide as its letters,
     * so that everything stays in its place, but not as thin.
     */
    private static final float SMALL = 2.0F / 3.0F;

    /** Draws nothing and takes no place. */
    static final Glyph NONE = new Glyph(0, 0.0F);

    /** Distance to the next character. */
    final int advance;
    /** Of the shadow and of the second copy that makes a letter bold. */
    final float offset;

    ResourceLocation texture;
    float minU;
    float minV;
    float maxU;
    float maxV;
    float top;
    float width;
    float height;

    Glyph(int advance, float offset) {
        this.advance = advance;
        this.offset = offset;
    }

    /** Characters of Unifont are small already. */
    float getScale(boolean small) {
        return small && this.offset == 1.0F ? SMALL : 1.0F;
    }

    int getAdvance(boolean small) {
        return small ? Math.round(this.advance * getScale(true)) : this.advance;
    }
}
