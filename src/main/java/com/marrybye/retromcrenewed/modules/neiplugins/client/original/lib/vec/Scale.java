package com.marrybye.retromcrenewed.modules.neiplugins.client.original.lib.vec;

public class Scale extends Transformation {

    private final Matrix4 matrix;

    public Scale(double x, double y, double z) {
        this.matrix = new Matrix4(x, 0, 0, 0, 0, y, 0, 0, 0, 0, z, 0, 0, 0, 0, 1);
    }

    public Scale(double factor) {
        this(factor, factor, factor);
    }

    @Override
    public void apply(Matrix4 other) {
        other.multiply(this.matrix);
    }
}
