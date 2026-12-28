package com.marrybye.retromcrenewed.modules.emi.client.config;

import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;

public enum HelpLevel implements ConfigEnum {

    VERBOSE("verbose"),
    NORMAL("normal"),
    NONE("none"),;

    public final String name;

    private HelpLevel(String name) {
        this.name = name;
    }

    public boolean has(HelpLevel other) {
        return other.ordinal() >= this.ordinal();
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Text getText() {
        return EmiPort.translatable("emi.help_level." + name.replace("-", "_"));
    }
}
