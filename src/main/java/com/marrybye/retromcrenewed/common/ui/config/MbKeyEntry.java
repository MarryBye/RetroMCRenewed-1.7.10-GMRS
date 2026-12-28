package com.marrybye.retromcrenewed.common.ui.config;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** A key or mouse button, alone or together with Ctrl, Alt and Shift. */
public final class MbKeyEntry<T> extends MbValueEntry<T> {

    private final IKeyReader<T> reader;

    MbKeyEntry(String labelKey, String commentKey, Supplier<T> getter, Consumer<T> setter, T defaultValue,
        IKeyReader<T> reader, Function<T, String> label) {
        super(labelKey, commentKey, getter, setter, defaultValue, label);
        this.reader = reader;
    }

    @Override
    public Kind kind() {
        return Kind.KEY;
    }

    public void setKey(int keyCode, int held) {
        this.staged = this.reader.readKey(keyCode, held);
    }

    public void setMouse(int button, int held) {
        this.staged = this.reader.readMouse(button, held);
    }

    public void clear() {
        this.staged = this.reader.readNothing();
    }
}
