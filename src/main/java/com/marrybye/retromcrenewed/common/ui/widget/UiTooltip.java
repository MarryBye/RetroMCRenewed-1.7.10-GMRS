package com.marrybye.retromcrenewed.common.ui.widget;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.marrybye.retromcrenewed.common.client.gui.tooltip.Tooltips;

/**
 * Ready-to-use stylized tooltip. Lines are wrapped automatically and the box is
 * clamped to the current screen bounds so it never runs off the top, bottom,
 * left or right edge.
 */
public final class UiTooltip {

    private List<String> lines = Collections.emptyList();
    private int maxWidth = 220;

    public UiTooltip setLines(List<String> lines) {
        this.lines = lines == null ? Collections.<String>emptyList() : new ArrayList<String>(lines);
        return this;
    }

    public UiTooltip setText(String text) {
        List<String> result = new ArrayList<String>();
        if (text != null) {
            for (String line : text.split("\n")) {
                if (!line.isEmpty()) {
                    result.add(line);
                }
            }
        }
        this.lines = result;
        return this;
    }

    public UiTooltip setMaxWidth(int maxWidth) {
        this.maxWidth = Math.max(40, maxWidth);
        return this;
    }

    public List<String> getLines() {
        return Collections.unmodifiableList(lines);
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    public void render(int mouseX, int mouseY) {
        draw(lines, mouseX, mouseY, maxWidth);
    }

    public static void draw(List<String> rawLines, int mouseX, int mouseY) {
        draw(rawLines, mouseX, mouseY, 220);
    }

    /** @param maxWidth no longer used: the screen decides about the width */
    public static void draw(List<String> rawLines, int mouseX, int mouseY, int maxWidth) {
        if (rawLines != null) Tooltips.draw(rawLines, mouseX, mouseY);
    }
}
