package com.marrybye.retromcrenewed.modules.neiplugins.client.original.lib.vec;

/** Moves points. What several do one after the other is a {@link TransformationList}. */
public abstract class Transformation {

    /** Lets the matrix do this before everything that it does already. */
    public abstract void apply(Matrix4 matrix);

    public void glApply() {
        Matrix4 matrix = new Matrix4();
        this.apply(matrix);
        matrix.multiplyGl();
    }

    /** This one first, then the other. */
    public TransformationList with(Transformation next) {
        return new TransformationList(this, next);
    }
}
