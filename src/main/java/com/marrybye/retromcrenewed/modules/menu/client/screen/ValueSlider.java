package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.function.IntFunction;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;

/** A slider for whole numbers. */
final class ValueSlider extends GuiButton {

    private final int min;
    private final int max;
    private final int step;
    private final IntFunction<String> text;
    private int value;
    private boolean dragged;

    ValueSlider(int min, int max, int step, int value, IntFunction<String> text) {
        super(0, 0, 0, 150, 20, "");
        this.min = min;
        this.max = max;
        this.step = Math.max(1, step);
        this.text = text;
        setValue(value);
    }

    int getValue() {
        return this.value;
    }

    private void setValue(int value) {
        this.value = value;
        this.displayString = this.text.apply(value);
    }

    private void moveTo(int mouseX) {
        float place = MathHelper.clamp_float((mouseX - this.xPosition - 4) / (float) (this.width - 8), 0.0F, 1.0F);
        int steps = Math.round(place * (this.max - this.min) / this.step);
        setValue(Math.min(this.max, this.min + steps * this.step));
    }

    @Override
    public int getHoverState(boolean mouseOver) {
        return 0;
    }

    @Override
    protected void mouseDragged(Minecraft minecraft, int mouseX, int mouseY) {
        if (this.dragged) moveTo(mouseX);
        float place = this.max == this.min ? 0.0F : (this.value - this.min) / (float) (this.max - this.min);
        int x = this.xPosition + (int) (place * (this.width - 8));
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        drawTexturedModalRect(x, this.yPosition, 0, 66, 4, 20);
        drawTexturedModalRect(x + 4, this.yPosition, 196, 66, 4, 20);
    }

    @Override
    public boolean mousePressed(Minecraft minecraft, int mouseX, int mouseY) {
        this.dragged = super.mousePressed(minecraft, mouseX, mouseY);
        if (this.dragged) moveTo(mouseX);
        return this.dragged;
    }

    /** Returns true if it was dragged until now. */
    boolean stop() {
        boolean stopped = this.dragged;
        this.dragged = false;
        return stopped;
    }
}
