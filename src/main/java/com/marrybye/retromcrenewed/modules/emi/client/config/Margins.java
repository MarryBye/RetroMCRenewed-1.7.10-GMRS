package com.marrybye.retromcrenewed.modules.emi.client.config;

import com.marrybye.retromcrenewed.api.emi.shim.Immutable;

public class Margins extends IntGroup {

    public Margins(int top, int right, int bottom, int left) {
        super(
            "emi.sidebar.margins.",
            Immutable.listOf("top", "right", "bottom", "left"),
            Immutable.listOf(top, right, bottom, left));
    }

    public int top() {
        return values.get(0);
    }

    public int right() {
        return values.get(1);
    }

    public int bottom() {
        return values.get(2);
    }

    public int left() {
        return values.get(3);
    }
}
