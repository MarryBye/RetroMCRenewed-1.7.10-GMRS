package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.config;

import java.io.File;

public abstract class DataDumper extends Option {

    public DataDumper(String name) {
        super(name);
    }

    public abstract String[] header();

    public abstract Iterable<String[]> dump(int mode);

    public abstract int modeCount();

    public int getMode() {
        return 0;
    }

    public String modeButtonText() {
        return "";
    }

    public void dumpFile() {}

    public void dumpTo(File file) throws java.io.IOException {}
}
