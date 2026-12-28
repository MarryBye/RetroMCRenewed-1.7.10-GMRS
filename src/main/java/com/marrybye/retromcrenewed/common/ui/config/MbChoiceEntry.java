package com.marrybye.retromcrenewed.common.ui.config;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** One of several things, which are gone through with a button. */
public final class MbChoiceEntry<T> extends MbValueEntry<T> {

    private final List<T> values;

    MbChoiceEntry(String labelKey, String commentKey, Supplier<T> getter, Consumer<T> setter, T defaultValue,
        List<T> values, Function<T, String> label) {
        super(labelKey, commentKey, getter, setter, defaultValue, label);
        this.values = new ArrayList<>(values);
    }

    @Override
    public Kind kind() {
        return Kind.ENUM;
    }

    @Override
    public void toggle() {
        if (!this.values.isEmpty())
            this.staged = this.values.get((this.values.indexOf(this.staged) + 1) % this.values.size());
    }
}
