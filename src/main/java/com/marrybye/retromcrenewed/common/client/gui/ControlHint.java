package com.marrybye.retromcrenewed.common.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.settings.KeyBinding;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.gui.tooltip.ControlIcon;
import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;
import com.marrybye.retromcrenewed.common.client.input.KeyModifier;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadAction;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadButton;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadConfig;
import com.marrybye.retromcrenewed.common.client.input.gamepad.InputModeManager;

/** What a key does, shown in the world: with the name of the key, or with the button of the gamepad. */
public final class ControlHint {

    private static final int HEIGHT = 16;
    private static final int GAP = 3;
    private static final int PADDING = 4;
    private static final int BACKGROUND = 0x90101218;
    private static final int TEXT = 0xFFEAEAEA;

    private ControlHint() {}

    /** @param action whose key it is as well */
    public static void draw(GamepadAction action, String text, int centerX, int y) {
        draw(getIcons(action), text, centerX, y);
    }

    /** For what turns with the wheel or with these two buttons. */
    public static void drawWheel(GamepadAction back, GamepadAction forward, String text, int centerX, int y) {
        List<ControlIcon> icons = new ArrayList<>();
        if (InputModeManager.isGamepadMode()) {
            icons.addAll(getIcons(back));
            icons.addAll(getIcons(forward));
        } else icons.add(ControlIcon.wheel());
        draw(icons, text, centerX, y);
    }

    private static List<ControlIcon> getIcons(GamepadAction action) {
        List<ControlIcon> icons = new ArrayList<>();
        KeyBinding key = KeyBindingExt.find(action.translationKey());
        if (InputModeManager.isGamepadMode() || key == null) {
            for (GamepadButton button : GamepadConfig.binding(action)
                .buttons()) icons.add(ControlIcon.gamepad(button));
        } else if (key.getKeyCode() != 0) {
            KeyModifier modifier = KeyBindingExt.getModifier(key);
            if (modifier != KeyModifier.NONE) icons.add(ControlIcon.key(modifier.prefix()));
            icons.add(ControlIcon.key(key.getKeyCode()));
        }
        return icons;
    }

    private static void draw(List<ControlIcon> icons, String text, int centerX, int y) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int width = PADDING * 2 + font.getStringWidth(text);
        for (ControlIcon icon : icons) width += icon.getWidth() + GAP;
        int left = centerX - width / 2;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
        Gui.drawRect(left, y, left + width, y + HEIGHT, BACKGROUND);
        int x = left + PADDING;
        for (ControlIcon icon : icons) {
            icon.draw(x, y + (HEIGHT - ControlIcon.HEIGHT) / 2);
            x += icon.getWidth() + GAP;
        }
        font.drawStringWithShadow(text, x, y + 4, TEXT);
        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }
}
