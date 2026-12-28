package com.marrybye.retromcrenewed.api.emi.shim.text;

import com.marrybye.retromcrenewed.api.emi.shim.util.Formatting;

public interface MutableText extends Text {

    MutableText setStyle(Style s);

    MutableText formatted(Formatting fmt);

    MutableText formatted(Formatting... fmt);

    MutableText append(Text text);

}
