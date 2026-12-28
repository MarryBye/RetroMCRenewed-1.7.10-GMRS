package com.marrybye.retromcrenewed.modules.emi.client.config;

import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;

public enum RecipeBookAction implements ConfigEnum {

    DEFAULT("default"),
    TOGGLE_CRAFTABLES("toggle-craftables"),
    TOGGLE_VISIBILITY("toggle-visibility"),;

    public final String name;

    private RecipeBookAction(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Text getText() {
        return EmiPort.translatable("emi.recipe_book_action." + name.replace("-", "_"));
    }
}
