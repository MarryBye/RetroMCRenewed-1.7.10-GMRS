package com.marrybye.retromcrenewed.common.shape;

/** A tile entity that knows what its block is made of. */
public interface IShapeTile {

    ShapeMaterial getShapeMaterial();

    void setShapeMaterial(ShapeMaterial material);
}
