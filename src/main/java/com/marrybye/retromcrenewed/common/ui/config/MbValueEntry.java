package com.marrybye.retromcrenewed.common.ui.config;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** An entry with a value of any kind that is shown as text. */
abstract class MbValueEntry<T> extends MbConfigEntry {

    private final Consumer<T> setter;
    private final T defaultValue;
    private final Function<T, String> label;
    private T original;
    T staged;

    MbValueEntry(String labelKey, String commentKey, Supplier<T> getter, Consumer<T> setter, T defaultValue,
        Function<T, String> label) {
        super(labelKey, commentKey);
        this.setter = setter;
        this.defaultValue = defaultValue;
        this.label = label;
        this.original = getter.get();
        this.staged = this.original;
    }

    @Override
    public String valueText() {
        return this.label.apply(this.staged);
    }

    @Override
    public boolean isDirty() {
        return !Objects.equals(this.staged, this.original);
    }

    @Override
    public void resetToDefault() {
        this.staged = this.defaultValue;
    }

    @Override
    public void revert() {
        this.staged = this.original;
    }

    @Override
    public void apply() {
        this.setter.accept(this.staged);
        this.original = this.staged;
    }
}
