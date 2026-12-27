package com.marrybye.retromcrenewed.common.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadAction;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadBinding;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadConfig;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadPrompts;
import com.marrybye.retromcrenewed.common.client.input.gamepad.InputModeManager;

/** What a key does, shown in the world: with the name of the key, or with the button of the gamepad. */
public final class ControlHint {

    private static final int HEIGHT = 14;
    private static final int ICON = 12;
    private static final int PADDING = 4;
    private static final int BACKGROUND = 0x90101218;
    private static final int TEXT = 0xFFEAEAEA;

    private ControlHint() {}

    /** @param action whose key it is as well */
    public static void draw(GamepadAction action, String text, int centerX, int y) {
        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer font = mc.fontRenderer;
        GamepadBinding binding = InputModeManager.isGamepadMode() ? GamepadConfig.binding(action) : null;
        boolean hasIcon = binding != null && !binding.isUnbound();
        String label = hasIcon ? text
            : KeyBindingExt.displayName(KeyBindingExt.find(action.translationKey())) + " → " + text;
        int width = PADDING * 2 + font.getStringWidth(label) + (hasIcon ? ICON + PADDING : 0);
        int left = centerX - width / 2;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
        Gui.drawRect(left, y, left + width, y + HEIGHT, BACKGROUND);
        int x = left + PADDING;
        if (hasIcon) {
            GamepadPrompts.drawIcon(InputModeManager.activeStyle(), binding.button(), x, y + 1, ICON);
            x += ICON + PADDING;
        }
        font.drawStringWithShadow(label, x, y + 3, TEXT);
        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }
}
