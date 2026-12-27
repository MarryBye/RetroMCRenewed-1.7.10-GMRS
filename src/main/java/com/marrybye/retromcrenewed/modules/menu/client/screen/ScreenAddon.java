package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

/**
 * Turns a screen of 1.7.10 into the one of 26.4. The screen itself stays, with its buttons and those of other mods, so
 * that everything that looks for it still finds it.
 */
public abstract class ScreenAddon {

    protected final Minecraft minecraft = Minecraft.getMinecraft();
    protected final FontRenderer font = this.minecraft.fontRenderer;
    protected final GuiScreen screen;
    protected final List<GuiButton> buttons;
    protected final int width;
    protected final int height;
    protected final int center;

    protected ScreenAddon(GuiScreen screen, List<GuiButton> buttons) {
        this.screen = screen;
        this.buttons = buttons;
        this.width = screen.width;
        this.height = screen.height;
        this.center = screen.width / 2;
    }

    public static String text(String key, Object... args) {
        return I18n.format("retromcrenewed." + key, args);
    }

    /** Returns true if the addon has drawn the whole screen. */
    public boolean draw(int mouseX, int mouseY) {
        return false;
    }

    /** Called after the screen has finished drawing itself (for search fields and tooltips on top). */
    public void drawAfter(int mouseX, int mouseY) {}

    /** Returns true if the screen must not know about it, as in the next two methods. */
    public boolean click(int mouseX, int mouseY, int button) {
        return false;
    }

    public boolean type(char character, int key) {
        return false;
    }

    public boolean press(GuiButton button) {
        return false;
    }

    public void tick() {}

    /** The button that does the same as Esc. */
    public int backButton() {
        return -1;
    }

    protected final GuiButton button(int id) {
        for (GuiButton button : this.buttons) {
            if (button.id == id) return button;
        }
        return null;
    }

    /** Buttons can be missing if another mod has removed them. */
    protected final GuiButton place(int id, int x, int y, int width, String text) {
        GuiButton button = button(id);
        if (button != null) {
            place(button, x, y, width);
            if (text != null) button.displayString = text;
        }
        return button;
    }

    protected static void place(GuiButton button, int x, int y, int width) {
        button.xPosition = x;
        button.yPosition = y;
        button.width = width;
    }

    protected final void hide(int id) {
        GuiButton button = button(id);
        if (button != null) button.visible = false;
    }

    protected final void drawTitle(String title, int y) {
        this.screen.drawCenteredString(this.font, title, this.center, y, 0xFFFFFF);
    }

    protected final void drawButtons(int mouseX, int mouseY) {
        for (GuiButton button : this.buttons) button.drawButton(this.minecraft, mouseX, mouseY);
    }

    protected static boolean isOver(GuiButton button, int mouseX, int mouseY) {
        return button != null && button.visible
            && mouseX >= button.xPosition
            && mouseY >= button.yPosition
            && mouseX < button.xPosition + button.width
            && mouseY < button.yPosition + button.height;
    }
}
