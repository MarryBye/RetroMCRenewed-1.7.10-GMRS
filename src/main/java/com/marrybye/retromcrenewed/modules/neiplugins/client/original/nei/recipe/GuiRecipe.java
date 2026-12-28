package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe;

import java.awt.Point;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.lib.gui.GuiDraw;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.PositionedStack;

/**
 * Stands for the screen that recipes look for when they ask where the mouse is. Its size is the one at which nothing is
 * left beside it, so that only {@link #getRecipePosition} says where the recipe is.
 */
public class GuiRecipe extends GuiContainer {

    private final Point position;
    public GuiContainer firstGui;

    public GuiRecipe(Point position) {
        super(new Container() {

            @Override
            public boolean canInteractWith(EntityPlayer player) {
                return true;
            }
        });
        this.position = position;
        this.width = this.xSize = 176;
        this.height = this.ySize = 166;
        this.mc = Minecraft.getMinecraft();
        this.fontRendererObj = this.mc.fontRenderer;
        this.firstGui = com.marrybye.retromcrenewed.api.emi.EmiApi.getHandledScreen();
    }

    public Point getRecipePosition(int recipe) {
        return this.position;
    }

    public Point getRecipeMousePosition(int recipe) {
        Point mouse = GuiDraw.getMousePosition();
        return new Point(mouse.x - this.position.x, mouse.y - this.position.y);
    }

    public boolean isMouseOver(PositionedStack stack, int recipe) {
        Point mouse = this.getRecipeMousePosition(recipe);
        int x = mouse.x - stack.relx;
        int y = mouse.y - stack.rely;
        return x >= -1 && y >= -1 && x < 17 && y < 17;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partial, int mouseX, int mouseY) {}
}
