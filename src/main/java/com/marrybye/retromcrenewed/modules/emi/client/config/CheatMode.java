package com.marrybye.retromcrenewed.modules.emi.client.config;

import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;

public enum CheatMode implements ConfigEnum {

    TRUE("true"),
    FALSE("false"),
    CREATIVE("creative");

    private final String name;

    CheatMode(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Text getText() {
        return EmiPort.translatable("emi.cheat_mode." + name.replace("-", "_"));
    }
}
