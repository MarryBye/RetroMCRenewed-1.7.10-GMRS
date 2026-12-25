package com.marrybye.retromcrenewed.common.client.text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;

import org.lwjgl.input.Keyboard;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.client.gui.CursorType;
import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.common.text.TextStyle;
import com.marrybye.retromcrenewed.common.ui.widget.UiSounds;
import com.marrybye.retromcrenewed.common.ui.widget.UiSprites;

/**
 * Buttons for the styles and colours of a {@link TextEditor}, for the selected letters or those that are written next.
 * 26.4 has nothing like it; it consists of the buttons and fields of the game.
 */
public final class FormatBar {

    private static final int SIZE = 16;
    private static final int GAP = 2;
    private static final int SWATCH = 8;
    private static final int SWATCHES = 8;
    private static final int FIELD_WIDTH = 58;
    private static final int GROUP_GAP = 4;
    private static final int PRESSED = 0x60FFFFFF;
    private static final int BORDER = 0xFF000000;
    private static final int CHOSEN = 0xFFFFFFFF;
    private static final int WHITE = 0xFFFFFF;
    private static final int OPAQUE = 0xFF000000;

    private static final class Button {

        final String key;
        final String label;
        final Runnable action;
        final BooleanSupplier pressed;
        int x;
        int y;

        Button(String key, String label, Runnable action, BooleanSupplier pressed) {
            this.key = key;
            this.label = label;
            this.action = action;
            this.pressed = pressed;
        }

        boolean isOver(int mouseX, int mouseY) {
            return mouseX >= this.x && mouseX < this.x + SIZE && mouseY >= this.y && mouseY < this.y + SIZE;
        }
    }

    private final Supplier<TextEditor> editor;
    private final List<Button> buttons = new ArrayList<>();
    private final GuiTextField hex;
    /** The next colour is the end of a gradient. */
    private boolean gradient;
    private int paletteX;
    private int paletteY;
    private int bottom;

    public FormatBar(FontRenderer font, Supplier<TextEditor> editor) {
        this.editor = editor;
        this.hex = new GuiTextField(font, 0, 0, FIELD_WIDTH - 2, SIZE - 2);
        this.hex.setMaxStringLength(7);
        this.addFlag("bold", "\u00a7lB", TextStyle.BOLD);
        this.addFlag("italic", "\u00a7oI", TextStyle.ITALIC);
        this.addFlag("underlined", "\u00a7nU", TextStyle.UNDERLINED);
        this.addFlag("strikethrough", "\u00a7mS", TextStyle.STRIKETHROUGH);
        this.addFlag("obfuscated", "\u00a7kA", TextStyle.OBFUSCATED);
        this.add(
            "reset",
            "X",
            () -> editor.get()
                .clearStyles(),
            () -> false);
        this.add("gradient", "", () -> this.gradient = !this.gradient, () -> this.gradient);
    }

    private void addFlag(String key, String label, int flag) {
        this.add(
            key,
            label,
            () -> this.editor.get()
                .toggle(flag),
            () -> this.editor.get()
                .has(flag));
    }

    /** Also for buttons that belong to one screen. */
    public FormatBar add(String key, String label, Runnable action, BooleanSupplier pressed) {
        this.buttons.add(new Button(key, label, action, pressed));
        return this;
    }

    /** Puts everything into as many rows as needed, each in the middle. */
    public FormatBar arrange(int left, int top, int width) {
        List<Integer> widths = new ArrayList<>();
        this.buttons.forEach(button -> widths.add(SIZE));
        widths.add(GROUP_GAP + SWATCHES * SWATCH);
        widths.add(GROUP_GAP + FIELD_WIDTH);
        int y = top;
        for (int i = 0; i < widths.size();) {
            int end = i;
            int row = 0;
            while (end < widths.size() && (end == i || row + GAP + widths.get(end) <= width)) {
                row += (end == i ? 0 : GAP) + widths.get(end++);
            }
            int x = left + (width - row) / 2;
            for (; i < end; i++) {
                this.place(i, x, y);
                x += widths.get(i) + GAP;
            }
            y += SIZE + GAP;
        }
        this.bottom = y;
        return this;
    }

    private void place(int index, int x, int y) {
        if (index < this.buttons.size()) {
            this.buttons.get(index).x = x;
            this.buttons.get(index).y = y;
        } else if (index == this.buttons.size()) {
            this.paletteX = x + GROUP_GAP;
            this.paletteY = y;
        } else {
            this.hex.xPosition = x + GROUP_GAP + 1;
            this.hex.yPosition = y + 1;
        }
    }

    public int getBottom() {
        return this.bottom;
    }

    private void choose(int rgb) {
        if (this.gradient) this.editor.get()
            .setGradient(rgb);
        else this.editor.get()
            .setLetterColor(rgb);
        this.gradient = false;
    }

    /** The number of the colour under the mouse, or -1. */
    private int swatchAt(int mouseX, int mouseY) {
        int column = Math.floorDiv(mouseX - this.paletteX, SWATCH);
        int row = Math.floorDiv(mouseY - this.paletteY, SWATCH);
        return column < 0 || column >= SWATCHES || row < 0 || row > 1 ? -1 : row * SWATCHES + column;
    }

    /** @return whether something here was clicked */
    public boolean click(int mouseX, int mouseY, int mouseButton) {
        this.hex.mouseClicked(mouseX, mouseY, mouseButton);
        if (this.hex.isFocused()) return true;
        if (mouseButton != 0) return false;
        for (Button button : this.buttons) {
            if (!button.isOver(mouseX, mouseY)) continue;
            UiSounds.playClick();
            button.action.run();
            return true;
        }
        int swatch = this.swatchAt(mouseX, mouseY);
        if (swatch < 0) return false;
        UiSounds.playClick();
        this.choose(TextStyle.getPaletteColor(swatch));
        return true;
    }

    /** Six digits in the field are a colour. @return whether the field has the key */
    public boolean keyTyped(char typed, int key) {
        if (!this.hex.isFocused()) return false;
        if (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER || key == Keyboard.KEY_ESCAPE) {
            this.hex.setFocused(false);
            return true;
        }
        if (!this.hex.textboxKeyTyped(typed, key)) return true;
        String digits = this.hex.getText()
            .replace("#", "");
        if (!digits.matches("[0-9a-fA-F]{6}")) return true;
        this.choose(Integer.parseInt(digits, 16));
        this.hex.setFocused(false);
        return true;
    }

    public boolean isTyping() {
        return this.hex.isFocused();
    }

    public void draw(int mouseX, int mouseY) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        for (Button button : this.buttons) {
            boolean over = button.isOver(mouseX, mouseY);
            UiSprites.drawButton(button.x, button.y, SIZE, SIZE, over, true);
            if (button.pressed.getAsBoolean()) {
                Gui.drawRect(button.x + 1, button.y + 1, button.x + SIZE - 1, button.y + SIZE - 1, PRESSED);
            }
            int labelX = button.x + (SIZE - font.getStringWidth(button.label) + 1) / 2;
            if (button.label.isEmpty()) drawGradient(button.x + 4, button.y + 4);
            else font.drawStringWithShadow(button.label, labelX, button.y + 4, WHITE);
            if (over) Cursors.request(CursorType.POINTING_HAND);
        }
        int current = this.editor.get()
            .getLetterColor();
        Gui.drawRect(
            this.paletteX - 1,
            this.paletteY - 1,
            this.paletteX + SWATCHES * SWATCH + 1,
            this.paletteY + 2 * SWATCH + 1,
            BORDER);
        for (int i = 0; i < 2 * SWATCHES; i++) {
            int x = this.paletteX + i % SWATCHES * SWATCH;
            int y = this.paletteY + i / SWATCHES * SWATCH;
            int color = TextStyle.getPaletteColor(i);
            if (color == current) Gui.drawRect(x, y, x + SWATCH, y + SWATCH, CHOSEN);
            Gui.drawRect(x + 1, y + 1, x + SWATCH - 1, y + SWATCH - 1, OPAQUE | color);
        }
        if (this.swatchAt(mouseX, mouseY) >= 0) Cursors.request(CursorType.POINTING_HAND);
        if (!this.hex.isFocused()) {
            this.hex.setText(current < 0 ? "#" : String.format("#%06X", current));
        }
        this.hex.drawTextBox();
    }

    private static void drawGradient(int x, int y) {
        for (int i = 0; i < 8; i++)
            Gui.drawRect(x + i, y, x + i + 1, y + 8, OPAQUE | (255 - i * 32) << 16 | i * 32 + 31);
    }

    /** What the thing under the mouse does, or null. */
    public String getTooltip(int mouseX, int mouseY) {
        for (Button button : this.buttons) if (button.isOver(mouseX, mouseY)) return translate(button.key);
        if (mouseX >= this.hex.xPosition && mouseX < this.hex.xPosition + FIELD_WIDTH
            && mouseY >= this.hex.yPosition
            && mouseY < this.hex.yPosition + SIZE) return translate("hex");
        return null;
    }

    private static String translate(String key) {
        return I18n.format(RetroMCRenewed.MODID + ".format." + key);
    }

    public void update() {
        this.hex.updateCursorCounter();
    }
}
