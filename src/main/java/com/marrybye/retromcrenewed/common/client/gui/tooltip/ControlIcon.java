package com.marrybye.retromcrenewed.common.client.gui.tooltip;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

import com.marrybye.retromcrenewed.common.client.input.KeyModifier;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadButton;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadPrompts;
import com.marrybye.retromcrenewed.common.client.input.gamepad.InputModeManager;

/** The picture of one thing to press: a key with its name, a button of the mouse or of the gamepad. */
public abstract class ControlIcon {

    public static final int HEIGHT = 12;

    private static final int DARK = 0xFF26262E;
    private static final int LIGHT = 0xFFF2F2F2;
    private static final int FACE = 0xFFD4D4DA;
    private static final int SIDE = 0xFF8C8C96;
    private static final int PRESSED = 0xFFF0A030;

    private static final class Key extends ControlIcon {

        private static final int PADDING = 3;
        private final String name;

        Key(String name) {
            this.name = name;
        }

        @Override
        public int getWidth() {
            return Math.max(11, getFont().getStringWidth(this.name) - 1 + 2 * PADDING);
        }

        @Override
        public void draw(int x, int y) {
            int right = x + getWidth();
            Gui.drawRect(x + 1, y, right - 1, y + HEIGHT, DARK);
            Gui.drawRect(x, y + 1, right, y + HEIGHT - 1, DARK);
            Gui.drawRect(x + 1, y + 1, right - 1, y + HEIGHT - 1, SIDE);
            Gui.drawRect(x + 1, y + 1, right - 1, y + HEIGHT - 2, FACE);
            Gui.drawRect(x + 1, y + 1, right - 1, y + 2, LIGHT);
            int textWidth = getFont().getStringWidth(this.name) - 1;
            getFont().drawString(this.name, x + (right - x - textWidth + 1) / 2, y + 2, DARK);
        }
    }

    private static final class Mouse extends ControlIcon {

        private static final int WIDTH = 11;
        private final int button;

        Mouse(int button) {
            this.button = button;
        }

        @Override
        public int getWidth() {
            return WIDTH;
        }

        @Override
        public void draw(int x, int y) {
            Gui.drawRect(x + 1, y, x + WIDTH - 1, y + HEIGHT, DARK);
            Gui.drawRect(x, y + 1, x + WIDTH, y + HEIGHT - 1, DARK);
            // The buttons are smaller where the wheel is shown.
            int side = this.button == 2 ? 2 : 4;
            Gui.drawRect(x + 1, y + 1, x + 1 + side, y + 5, this.button == 0 ? PRESSED : LIGHT);
            Gui.drawRect(x + WIDTH - 1 - side, y + 1, x + WIDTH - 1, y + 5, this.button == 1 ? PRESSED : LIGHT);
            if (this.button == 2) Gui.drawRect(x + 4, y + 1, x + 7, y + 5, PRESSED);
            Gui.drawRect(x + 1, y + 6, x + WIDTH - 1, y + HEIGHT - 1, FACE);
        }
    }

    /** The wheel, which is turned and not pressed. */
    private static final class Wheel extends ControlIcon {

        private static final int ARROWS = 5;
        private final ControlIcon mouse = new Mouse(2);

        @Override
        public int getWidth() {
            return this.mouse.getWidth() + 1 + ARROWS;
        }

        @Override
        public void draw(int x, int y) {
            this.mouse.draw(x, y);
            int left = x + this.mouse.getWidth() + 1;
            for (int i = 0; i < 3; i++) {
                Gui.drawRect(left + 2 - i, y + 2 + i, left + 3 + i, y + 3 + i, PRESSED);
                Gui.drawRect(left + 2 - i, y + 9 - i, left + 3 + i, y + 10 - i, PRESSED);
            }
        }
    }

    private static final class Gamepad extends ControlIcon {

        private final GamepadButton button;

        Gamepad(GamepadButton button) {
            this.button = button;
        }

        @Override
        public int getWidth() {
            return HEIGHT;
        }

        @Override
        public void draw(int x, int y) {
            GamepadPrompts.drawIcon(InputModeManager.activeStyle(), this.button, x, y, HEIGHT);
        }
    }

    public abstract int getWidth();

    public abstract void draw(int x, int y);

    static FontRenderer getFont() {
        return Minecraft.getMinecraft().fontRenderer;
    }

    /** @param code as in the options of the game, where buttons of the mouse are below 0 */
    public static ControlIcon key(int code) {
        return code < 0 ? mouse(code + 100) : key(KeyModifier.getKeyName(code));
    }

    public static ControlIcon key(String name) {
        return new Key(name);
    }

    /** @param button 0 for the left, 1 for the right and 2 for the middle one */
    public static ControlIcon mouse(int button) {
        return button <= 2 ? new Mouse(button) : new Key(KeyModifier.getKeyName(button - 100));
    }

    public static ControlIcon wheel() {
        return new Wheel();
    }

    public static ControlIcon gamepad(GamepadButton button) {
        return new Gamepad(button);
    }
}
