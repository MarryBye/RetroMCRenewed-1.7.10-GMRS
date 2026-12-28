package com.marrybye.retromcrenewed.api.emi.shim.client.util.math;

import org.lwjgl.opengl.GL11;

public class MatrixStack {

    public static final MatrixStack INSTANCE = new MatrixStack();

    public MatrixStack() {}

    public void pushMatrix() {
        GL11.glPushMatrix();
    }

    public void popMatrix() {
        GL11.glPopMatrix();
    }

    public void translate(double x, double y, double z) {
        GL11.glTranslated(x, y, z);
    }

    public void scale(double x, double y, double z) {
        GL11.glScaled(x, y, z);
    }

    public void multiply(Runnable r) {
        r.run();
    }

    public void push() {
        GL11.glPushMatrix();
    }

    public void pop() {
        GL11.glPopMatrix();
    }

    public void identity() {
        GL11.glLoadIdentity();
    }
}
