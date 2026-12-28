package com.marrybye.retromcrenewed.modules.emi.client.runtime.dev;

import java.util.List;

import com.github.bsideup.jabel.Desugar;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;

@Desugar
public record RecipeError(Severity severity, List<TooltipComponent> tooltip) {

    public static enum Severity {
        ERROR,
        WARNING
    }
}
