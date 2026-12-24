package com.marrybye.retromcrenewed.modules.menu.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Items;

import org.lwjgl.opengl.GL11;

/** Small button of the main menu that shows the next background. */
final class BackgroundButton extends GuiButton {

    private static final int ID = 0x524D4342;
    private static final int SIZE = 20;
    private static final int STEP = 24;

    BackgroundButton(int x, int y) {
        super(ID, x, y, SIZE, SIZE, "");
    }

    /** To the right of the other buttons, like the one for accessibility in 26.4. */
    static BackgroundButton create(List<GuiButton> buttons, int width, int height) {
        int x = width / 2 + 104;
        int y = height / 4 + 48 + 72 + 12;
        while (x + SIZE < width && isTaken(buttons, x, y)) x += STEP;
        return new BackgroundButton(x, y);
    }

    private static boolean isTaken(List<GuiButton> buttons, int x, int y) {
        for (GuiButton button : buttons) {
            if (button.xPosition < x + SIZE && button.xPosition + button.width > x
                && button.yPosition < y + SIZE
                && button.yPosition + button.height > y) return true;
        }
        return false;
    }

    void press() {
        MenuConfig.background = MenuConfig.background.next();
        MenuConfig.FILE.save();
    }

    @Override
    public void drawButton(Minecraft minecraft, int mouseX, int mouseY) {
        super.drawButton(minecraft, mouseX, mouseY);
        if (!this.visible) return;
        minecraft.getTextureManager()
            .bindTexture(TextureMap.locationItemsTexture);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        drawTexturedModelRectFromIcon(
            this.xPosition + 2,
            this.yPosition + 2,
            Items.painting.getIconFromDamage(0),
            16,
            16);
        // field_146123_n: the mouse is over the button.
        if (this.field_146123_n) {
            drawCenteredString(
                minecraft.fontRenderer,
                I18n.format("menu.retromcrenewed.background", MenuConfig.background),
                this.xPosition + SIZE / 2,
                this.yPosition + SIZE + 4,
                0xFFFFFF);
        }
    }
}
