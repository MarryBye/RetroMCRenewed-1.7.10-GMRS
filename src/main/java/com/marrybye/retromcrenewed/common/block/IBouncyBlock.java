package com.marrybye.retromcrenewed.common.block;

/** A block that throws back what falls on it: {@code bounceRestitution} of 26.4. */
public interface IBouncyBlock {

    /** Part of the speed that is left after the bounce. */
    double getRestitution();

    /** Part of the damage of a fall that the block takes away. */
    float getFallReduction();
}
