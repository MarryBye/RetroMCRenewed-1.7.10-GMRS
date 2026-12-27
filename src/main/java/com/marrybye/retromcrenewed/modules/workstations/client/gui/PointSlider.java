package com.marrybye.retromcrenewed.modules.workstations.client.gui;

import java.util.function.IntConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.input.gamepad.IGamepadSlider;

/** How many points of the repair kit are used, from one to all that are useful. */
final class PointSlider extends GuiButton implements IGamepadSlider {

    private static final int HANDLE = 8;
    private static final int BIG_STEP = 10;

    private final IntConsumer listener;
    private int value;
    private int most;
    private boolean isDragged;

    PointSlider(int id, int x, int y, int width, IntConsumer listener) {
        super(id, x, y, width, 20, "");
        this.listener = listener;
    }

    void show(int points, int mostPoints) {
        this.value = points;
        this.most = mostPoints;
        this.displayString = I18n.format("container.retromcrenewed.anvil.points", points, mostPoints);
    }

    /** All of them are 0, so that it stays that way with another item. */
    private void set(int points) {
        int chosen = MathHelper.clamp_int(points, 1, this.most);
        this.listener.accept(chosen == this.most ? 0 : chosen);
        show(chosen, this.most);
    }

    void move(int steps, boolean isFast) {
        set(this.value + steps * (isFast ? BIG_STEP : 1));
    }

    void stop() {
        this.isDragged = false;
    }

    private void moveTo(int mouseX) {
        float place = (mouseX - this.xPosition - HANDLE / 2) / (float) (this.width - HANDLE);
        set(1 + Math.round(MathHelper.clamp_float(place, 0.0F, 1.0F) * (this.most - 1)));
    }

    /** Holding the direction gets faster, so that thousands of points take a few seconds. */
    @Override
    public void gamepadStep(int direction, int repeats) {
        set(this.value + direction * (repeats == 0 ? 1 : Math.max(1, this.most * Math.min(repeats, 10) / 200)));
    }

    @Override
    public void gamepadPress() {
        set(this.value == this.most ? 1 : this.most);
    }

    @Override
    public int getHoverState(boolean mouseOver) {
        return 0;
    }

    @Override
    protected void mouseDragged(Minecraft minecraft, int mouseX, int mouseY) {
        if (!this.visible) return;
        if (this.isDragged) moveTo(mouseX);
        float place = this.most <= 1 ? 1.0F : (this.value - 1) / (float) (this.most - 1);
        int x = this.xPosition + Math.round(place * (this.width - HANDLE));
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        drawTexturedModalRect(x, this.yPosition, 0, 66, 4, 20);
        drawTexturedModalRect(x + 4, this.yPosition, 196, 66, 4, 20);
    }

    @Override
    public boolean mousePressed(Minecraft minecraft, int mouseX, int mouseY) {
        this.isDragged = super.mousePressed(minecraft, mouseX, mouseY);
        if (this.isDragged) moveTo(mouseX);
        return this.isDragged;
    }
}
