package com.marrybye.retromcrenewed.modules.neiplugins.client.original.lib.vec;

import java.nio.DoubleBuffer;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public class Matrix4 extends Transformation {

    private static final int SIZE = 4;

    /** Row after row. */
    private double[] values = { 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1 };

    public Matrix4() {}

    public Matrix4(double... values) {
        this.values = values.clone();
    }

    public Matrix4 multiply(Matrix4 other) {
        double[] product = new double[SIZE * SIZE];
        for (int row = 0; row < SIZE; row++)
            for (int column = 0; column < SIZE; column++) for (int i = 0; i < SIZE; i++)
                product[row * SIZE + column] += this.values[row * SIZE + i] * other.values[i * SIZE + column];
        this.values = product;
        return this;
    }

    @Override
    public void apply(Matrix4 matrix) {
        matrix.multiply(this);
    }

    /** Where a point goes. */
    public double[] move(double x, double y, double z) {
        double[] moved = new double[SIZE - 1];
        for (int row = 0; row < moved.length; row++)
            moved[row] = this.values[row * SIZE] * x + this.values[row * SIZE + 1] * y
                + this.values[row * SIZE + 2] * z
                + this.values[row * SIZE + 3];
        return moved;
    }

    void multiplyGl() {
        DoubleBuffer buffer = BufferUtils.createDoubleBuffer(SIZE * SIZE);
        for (int column = 0; column < SIZE; column++)
            for (int row = 0; row < SIZE; row++) buffer.put(this.values[row * SIZE + column]);
        buffer.flip();
        GL11.glMultMatrix(buffer);
    }
}
