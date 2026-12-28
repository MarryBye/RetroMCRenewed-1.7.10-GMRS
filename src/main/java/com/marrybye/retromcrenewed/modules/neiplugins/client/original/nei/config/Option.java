package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.config;

/** A line in the options of Not Enough Items, which are not there. */
public abstract class Option {

    public final String name;

    public Option(String name) {
        this.name = name;
    }

    public String translateN(String key, Object... values) {
        return net.minecraft.util.StatCollector.translateToLocalFormatted("nei.options." + key, values);
    }

    public boolean isEnabled() {
        return true;
    }
}
