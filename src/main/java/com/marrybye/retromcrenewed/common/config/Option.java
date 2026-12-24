package com.marrybye.retromcrenewed.common.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * An option of a module: a public static field whose initial value is the default. {@link OptionFile} reads and writes
 * it, and the config screen lists it under {@code config.retromcrenewed.<module>.<field>}.
 * Supported types: boolean, int, double, String, String[] and enums.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Option {

    String category() default "general";

    String comment();

    double min() default 0.0D;

    /** Has to be above {@link #min()} for numbers. */
    double max() default 0.0D;

    /** Step of the slider of a double. */
    double step() default 0.01D;

    /** The world has to be drawn again after a change. */
    boolean redraw() default false;

    /** {@code category.name} in the file of the mod this option comes from, when it is not the same as here. */
    String legacy() default "";
}
