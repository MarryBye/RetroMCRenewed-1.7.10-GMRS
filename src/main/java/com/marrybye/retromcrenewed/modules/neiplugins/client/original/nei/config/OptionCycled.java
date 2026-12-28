package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.config;

public class OptionCycled extends Option {

    public final int count;
    public final boolean prefixed;

    public OptionCycled(String name, int count, boolean prefixed) {
        super(name);
        this.count = count;
        this.prefixed = prefixed;
    }

    public OptionCycled(String name, int count) {
        this(name, count, false);
    }

    public int value() {
        return 0;
    }

    public boolean onClick(int button) {
        return false;
    }

    public String getButtonText() {
        return this.translateN(this.name + "." + this.value());
    }
}
