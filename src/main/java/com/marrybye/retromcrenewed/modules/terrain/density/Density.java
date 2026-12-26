package com.marrybye.retromcrenewed.modules.terrain.density;

/** One immutable node of a density function graph. */
public abstract class Density {

    public abstract double compute(Point p);

    /** Whether the value is the same for every height of a column. */
    protected boolean isFlat() {
        return false;
    }
}
