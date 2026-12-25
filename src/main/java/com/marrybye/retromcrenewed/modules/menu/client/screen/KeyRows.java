package com.marrybye.retromcrenewed.modules.menu.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.EnumChatFormatting;

import org.lwjgl.opengl.GL11;

/** The rows of KeyBindsList of 26.4. */
public final class KeyRows {

    public static final int WIDTH = 340;

    private KeyRows() {}

    public static int drawCategory(FontRenderer font, String title, int y) {
        String text = EnumChatFormatting.BOLD.toString() + EnumChatFormatting.UNDERLINE + title;
        int x = (Minecraft.getMinecraft().currentScreen.width - font.getStringWidth(text)) / 2;
        return font.drawStringWithShadow(text, x, y, 0xFFFFFF);
    }

    public static void draw(KeyBinding key, String name, GuiButton change, GuiButton reset, int x, int y, int mouseX,
        int mouseY) {
        Minecraft minecraft = Minecraft.getMinecraft();
        place(reset, x - 2 + WIDTH + 8 - 10 - 50, y - 2);
        reset.enabled = key.getKeyCode() != key.getKeyCodeDefault();
        reset.drawButton(minecraft, mouseX, mouseY);

        boolean collision = collides(key, minecraft.gameSettings.keyBindings);
        boolean chosen = minecraft.currentScreen instanceof GuiControls controls && controls.buttonId == key;
        String text = GameSettings.getKeyDisplayString(key.getKeyCode());
        if (chosen) {
            text = EnumChatFormatting.YELLOW + "> "
                + EnumChatFormatting.WHITE
                + EnumChatFormatting.UNDERLINE
                + text
                + EnumChatFormatting.RESET
                + EnumChatFormatting.YELLOW
                + " <";
        } else if (collision) {
            text = EnumChatFormatting.YELLOW + "[ "
                + EnumChatFormatting.WHITE
                + text
                + EnumChatFormatting.YELLOW
                + " ]";
        }
        place(change, reset.xPosition - 5 - change.width, y - 2);
        change.displayString = text;
        change.drawButton(minecraft, mouseX, mouseY);

        FontRenderer font = minecraft.fontRenderer;
        int space = change.xPosition - 8 - x;
        if (font.getStringWidth(name) > space) {
            name = font.trimStringToWidth(name, space - font.getStringWidth("...")) + "...";
        }
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        font.drawStringWithShadow(name, x, y + 4, 0xFFFFFF);
        if (collision) Gui.drawRect(change.xPosition - 6, y - 1, change.xPosition - 3, y + 16, 0xFFFFFF00);
    }

    private static void place(GuiButton button, int x, int y) {
        button.xPosition = x;
        button.yPosition = y;
        button.height = 20;
    }

    /** Two keys that are the same without any change by the player do not count. */
    private static boolean collides(KeyBinding key, KeyBinding[] others) {
        if (key.getKeyCode() == 0) return false;
        boolean changed = key.getKeyCode() != key.getKeyCodeDefault();
        for (KeyBinding other : others) {
            if (other != key && other.getKeyCode() == key.getKeyCode()
                && (changed || other.getKeyCode() != other.getKeyCodeDefault())) return true;
        }
        return false;
    }
}
