package com.marrybye.retromcrenewed.common.client.gui.tooltip;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.gui.FontRenderer;

/** A line of text. */
public final class TextPart implements ITooltipPart {

    public static final int HEIGHT = 10;

    private final String text;
    private final FontRenderer font;

    public TextPart(String text, FontRenderer font) {
        this.text = text;
        this.font = font;
    }

    /** As many lines as the text needs. */
    @SuppressWarnings("unchecked")
    public static List<ITooltipPart> wrap(String text, FontRenderer font, int width) {
        if (IconText.getWidth(text, font) <= width) return Collections.singletonList(new TextPart(text, font));
        List<ITooltipPart> lines = new ArrayList<>();
        for (String line : IconText.hasIcons(text) ? IconText.wrap(text, width, font)
            : (List<String>) font.listFormattedStringToWidth(text, width)) lines.add(new TextPart(line, font));
        return lines;
    }

    String getText() {
        return this.text;
    }

    FontRenderer getFont() {
        return this.font;
    }

    @Override
    public int getWidth() {
        return IconText.getWidth(this.text, this.font);
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public void draw(int x, int y) {
        IconText.draw(this.text, x, y, -1, true, this.font);
    }
}
