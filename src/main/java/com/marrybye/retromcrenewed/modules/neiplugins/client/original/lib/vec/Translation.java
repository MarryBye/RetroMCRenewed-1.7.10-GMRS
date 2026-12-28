package com.marrybye.retromcrenewed.modules.neiplugins.client.original.lib.vec;

public class Translation extends Transformation {

    private final Matrix4 matrix;

    public Translation(double x, double y, double z) {
        this.matrix = new Matrix4(1, 0, 0, x, 0, 1, 0, y, 0, 0, 1, z, 0, 0, 0, 1);
    }

    @Override
    public void apply(Matrix4 other) {
        other.multiply(this.matrix);
    }
}
