package com.marrybye.retromcrenewed.modules.neiplugins.client.original.lib.vec;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TransformationList extends Transformation {

    private final List<Transformation> transformations;

    public TransformationList(Transformation... transformations) {
        this.transformations = new ArrayList<>(Arrays.asList(transformations));
    }

    @Override
    public TransformationList with(Transformation next) {
        this.transformations.add(next);
        return this;
    }

    public Matrix4 compile() {
        Matrix4 matrix = new Matrix4();
        this.apply(matrix);
        return matrix;
    }

    /** What a matrix gets last, it does first. */
    @Override
    public void apply(Matrix4 matrix) {
        for (int i = this.transformations.size() - 1; i >= 0; i--) this.transformations.get(i)
            .apply(matrix);
    }
}
