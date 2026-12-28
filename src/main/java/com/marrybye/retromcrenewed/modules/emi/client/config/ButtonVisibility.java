package com.marrybye.retromcrenewed.modules.emi.client.config;

import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;

public enum ButtonVisibility implements ConfigEnum {

    AUTO("auto"),
    SHOWN("shown"),
    HIDDEN("hidden"),;

    private final String name;

    private ButtonVisibility(String name) {
        this.name = name;
    }

    public boolean resolve(boolean fallback) {
        return switch (this) {
            case AUTO -> fallback;
            case SHOWN -> true;
            case HIDDEN -> false;
        };
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Text getText() {
        return EmiPort.translatable("emi.button_visibility." + name);
    }
}
