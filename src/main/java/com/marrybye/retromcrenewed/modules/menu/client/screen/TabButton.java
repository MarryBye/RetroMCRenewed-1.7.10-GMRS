package com.marrybye.retromcrenewed.modules.menu.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.common.client.gui.GuiSprite;
import com.marrybye.retromcrenewed.common.client.gui.MenuTextures;
import com.marrybye.retromcrenewed.common.client.gui.ModernGui;

/** MenuTabBar.MenuTabButton of 26.4. */
class TabButton extends GuiButton {

    static final int HEIGHT = 24;

    private static final ResourceLocation MENU_BACKGROUND = new ResourceLocation("textures/gui/menu_background.png");
    private static final GuiSprite TAB = sprite("tab");
    private static final GuiSprite HIGHLIGHTED = sprite("tab_highlighted");
    private static final GuiSprite SELECTED = sprite("tab_selected");
    private static final GuiSprite SELECTED_HIGHLIGHTED = sprite("tab_selected_highlighted");

    boolean selected;

    TabButton(int id, int x, int width, String text) {
        super(id, x, 0, width, HEIGHT, text);
    }

    private static GuiSprite sprite(String name) {
        return GuiSprite.own("widget/" + name, 130, HEIGHT, 2, 0);
    }

    @Override
    public void drawButton(Minecraft minecraft, int mouseX, int mouseY) {
        this.field_146123_n = mouseX >= this.xPosition && mouseY >= this.yPosition
            && mouseX < this.xPosition + this.width
            && mouseY < this.yPosition + this.height;
        GuiSprite sprite = this.selected ? this.field_146123_n ? SELECTED_HIGHLIGHTED : SELECTED
            : this.field_146123_n ? HIGHLIGHTED : TAB;
        sprite.draw(this.xPosition, this.yPosition, this.width, this.height);
        String text = minecraft.fontRenderer.trimStringToWidth(this.displayString, this.width - 2);
        int textWidth = Math.min(minecraft.fontRenderer.getStringWidth(text), this.width - 4);
        int left = this.xPosition + (this.width - textWidth) / 2;
        if (this.selected) {
            if (ModernGui.hasWidgets()) {
                MenuTextures.tile(
                    MENU_BACKGROUND,
                    this.xPosition + 2,
                    this.yPosition + 2,
                    this.width - 4,
                    this.height - 2,
                    0,
                    32);
            }
            drawRect(left, this.yPosition + 22, left + textWidth, this.yPosition + 23, 0xFFFFFFFF);
        }
        minecraft.fontRenderer.drawStringWithShadow(text, left, this.yPosition + (this.selected ? 8 : 10), 0xFFFFFF);
    }
}
