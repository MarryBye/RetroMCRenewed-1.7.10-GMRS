package com.marrybye.retromcrenewed.common.ui.widget;

import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.common.client.gui.Bevel;

/**
 * Minecraft-style switch. The track is a recessed slot and the raised knob
 * slides between two positions; the free half shows On or Off.
 */
public final class UiToggle extends UiComponent {

    private boolean value;
    private Consumer<Boolean> onChange;

    public UiToggle(boolean value) {
        this.value = value;
        this.width = UiTheme.TOGGLE_WIDTH;
        this.height = UiTheme.TOGGLE_HEIGHT;
    }

    public UiToggle setValue(boolean value) {
        this.value = value;
        return this;
    }

    public boolean getValue() {
        return value;
    }

    public UiToggle setOnChange(Consumer<Boolean> onChange) {
        this.onChange = onChange;
        return this;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        requestCursor(mouseX, mouseY);
        boolean hovered = enabled && inside(mouseX, mouseY, x, y, width, height);
        Bevel.drawBox(x, y, width, height, UiTheme.TRACK_BG, UiTheme.OUTLINE);
        Gui.drawRect(x + 1, y + 1, x + width - 1, y + 2, UiTheme.OUTLINE);
        Gui.drawRect(x + 1, y + 1, x + 2, y + height - 1, UiTheme.OUTLINE);

        int knobWidth = 20;
        int knobHeight = height - 4;
        int knobX = value ? x + width - knobWidth - 2 : x + 2;
        int knobY = y + 2;
        (hovered ? Bevel.KNOB_HOVERED : Bevel.KNOB).draw(knobX, knobY, knobWidth, knobHeight);

        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        UiSprites.enableBlend();
        String label = StatCollector.translateToLocal(value ? "gui.retromcrenewed.on" : "gui.retromcrenewed.off");
        int labelWidth = font.getStringWidth(label);
        int labelX = value ? x + 4 + (width - knobWidth - 8 - labelWidth) / 2
            : x + knobWidth + 4 + (width - knobWidth - 8 - labelWidth) / 2;
        int labelColor = value ? UiTheme.TEXT_ON : UiTheme.TEXT_MUTED;
        font.drawStringWithShadow(label, labelX, y + (height - 8) / 2, labelColor);
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible || !enabled || button != 0 || !inside(mouseX, mouseY, x, y, width, height)) {
            return false;
        }
        value = !value;
        UiSounds.playClick();
        if (onChange != null) {
            onChange.accept(value);
        }
        return true;
    }
}
