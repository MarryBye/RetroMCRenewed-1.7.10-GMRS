package com.marrybye.retromcrenewed.common.client.gui.tooltip;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.settings.KeyBinding;

import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;
import com.marrybye.retromcrenewed.common.client.input.KeyModifier;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadAction;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadBinding;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadButton;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadConfig;
import com.marrybye.retromcrenewed.common.client.input.gamepad.InputModeManager;

/** What the keys do with something below the mouse, for the device that the player uses. Drawn beside its tooltip. */
public final class ControlHints {

    private static final class Hint {

        final List<ControlIcon> icons;
        final String action;

        Hint(List<ControlIcon> icons, String action) {
            this.icons = icons;
            this.action = action;
        }

        int getWidth() {
            int width = 2 * PADDING + TEXT_GAP
                + ControlIcon.getFont()
                    .getStringWidth(this.action);
            for (ControlIcon icon : this.icons) width += icon.getWidth();
            return width + (this.icons.size() - 1) * PLUS;
        }
    }

    private static final int ROW = 16;
    private static final int ROW_GAP = 1;
    private static final int PADDING = 2;
    private static final int TEXT_GAP = 4;
    /** Between two keys. */
    private static final int PLUS = 8;
    private static final int MOST_TEXT = 130;
    private static final int BACKGROUND = 0xD8101218;
    private static final int EDGE = 0x44FFFFFF;
    private static final int TEXT = 0xFFEAEAEA;
    private static final int DIM = 0xFFA0A0A8;

    private final List<Hint> hints = new ArrayList<>();

    /** @param icons pressed together */
    public void add(String action, ControlIcon... icons) {
        FontRenderer font = ControlIcon.getFont();
        String shown = font.getStringWidth(action) <= MOST_TEXT ? action
            : font.trimStringToWidth(action, MOST_TEXT) + "…";
        this.hints.add(new Hint(Arrays.asList(icons), shown));
    }

    /** A click with Shift, which the game itself does not let change. */
    public void shiftClick(String action) {
        if (!InputModeManager.isGamepadMode())
            add(action, ControlIcon.key(KeyModifier.SHIFT.prefix()), ControlIcon.mouse(0));
    }

    /** A click while the key is held; nothing if it has none. */
    public void click(KeyBinding key, String action) {
        if (!InputModeManager.isGamepadMode() && key.getKeyCode() != 0)
            add(action, ControlIcon.key(key.getKeyCode()), ControlIcon.mouse(0));
    }

    /** As the player has set it; nothing if it has no button. */
    public void gamepad(GamepadAction button, String action) {
        GamepadBinding binding = GamepadConfig.binding(button);
        if (!InputModeManager.isGamepadMode() || binding.isUnbound()) return;
        List<ControlIcon> icons = new ArrayList<>();
        for (GamepadButton part : binding.buttons()) icons.add(ControlIcon.gamepad(part));
        add(action, icons.toArray(new ControlIcon[0]));
    }

    /** As the player has set it; nothing if it has no key. */
    public void key(KeyBinding key, String action) {
        if (InputModeManager.isGamepadMode() || key.getKeyCode() == 0) return;
        KeyModifier modifier = KeyBindingExt.getModifier(key);
        ControlIcon icon = ControlIcon.key(key.getKeyCode());
        if (modifier == KeyModifier.NONE) add(action, icon);
        else add(action, ControlIcon.key(modifier.prefix()), icon);
    }

    public boolean isEmpty() {
        return this.hints.isEmpty();
    }

    int getWidth() {
        return this.hints.stream()
            .mapToInt(Hint::getWidth)
            .max()
            .orElse(0);
    }

    int getHeight() {
        return this.hints.size() * (ROW + ROW_GAP) - ROW_GAP;
    }

    /** @param isLeft whether the tooltip is on the right */
    void draw(int x, int y, boolean isLeft) {
        int right = x + getWidth();
        for (Hint hint : this.hints) {
            draw(hint, isLeft ? right - hint.getWidth() : x, y);
            y += ROW + ROW_GAP;
        }
    }

    private static void draw(Hint hint, int x, int y) {
        int right = x + hint.getWidth();
        Gui.drawRect(x + 1, y, right - 1, y + ROW, BACKGROUND);
        Gui.drawRect(x, y + 1, x + 1, y + ROW - 1, BACKGROUND);
        Gui.drawRect(right - 1, y + 1, right, y + ROW - 1, BACKGROUND);
        Gui.drawRect(x + 1, y, right - 1, y + 1, EDGE);
        int left = x + PADDING;
        for (int i = 0; i < hint.icons.size(); i++) {
            ControlIcon icon = hint.icons.get(i);
            if (i > 0) {
                ControlIcon.getFont()
                    .drawString("+", left + 1, y + 4, DIM);
                left += PLUS;
            }
            icon.draw(left, y + (ROW - ControlIcon.HEIGHT) / 2);
            left += icon.getWidth();
        }
        ControlIcon.getFont()
            .drawStringWithShadow(hint.action, left + TEXT_GAP - 1, y + 4, TEXT);
    }
}
