package com.marrybye.retromcrenewed.common.ui.widget;

import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

import com.marrybye.retromcrenewed.common.client.gui.tooltip.IconText;

public final class UiText extends UiComponent {

    private String text = "";
    private int color = UiTheme.TEXT;
    private boolean shadow = false;
    private boolean centered = false;
    private int wrapWidth = 0;
    private int trimWidth = 0;

    public UiText(String text) {
        this.text = text == null ? "" : text;
    }

    public UiText setText(String text) {
        this.text = text == null ? "" : text;
        return this;
    }

    public String getText() {
        return text;
    }

    public UiText setColor(int color) {
        this.color = color;
        return this;
    }

    public UiText setShadow(boolean shadow) {
        this.shadow = shadow;
        return this;
    }

    public UiText setCentered(boolean centered) {
        this.centered = centered;
        return this;
    }

    public UiText setWrapWidth(int wrapWidth) {
        this.wrapWidth = wrapWidth;
        return this;
    }

    public UiText setTrimWidth(int trimWidth) {
        this.trimWidth = trimWidth;
        return this;
    }

    /** Whether there is no room for all of it. */
    public boolean isTrimmed() {
        return trimWidth > 0 && IconText.getWidth(text, Minecraft.getMinecraft().fontRenderer) > trimWidth;
    }

    public int wrappedHeight() {
        if (wrapWidth <= 0) {
            return 10;
        }
        return lines().size() * 10;
    }

    private List<String> lines() {
        if (wrapWidth <= 0) {
            return Collections.singletonList(text);
        }
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        return IconText.hasIcons(text) ? IconText.wrap(text, wrapWidth, font)
            : font.listFormattedStringToWidth(text, wrapWidth);
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible || text.isEmpty()) {
            return;
        }
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        List<String> lines = lines();
        UiSprites.enableBlend();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (trimWidth > 0 && IconText.getWidth(line, font) > trimWidth) {
                line = IconText.trim(line, Math.max(0, trimWidth - 6), font) + "...";
            }
            int lineY = y + i * 10;
            if (centered) {
                int lineX = x + (width - IconText.getWidth(line, font)) / 2;
                IconText.draw(line, lineX, lineY, color, shadow, font);
            } else {
                IconText.draw(line, x, lineY, color, shadow, font);
            }
        }
    }
}
