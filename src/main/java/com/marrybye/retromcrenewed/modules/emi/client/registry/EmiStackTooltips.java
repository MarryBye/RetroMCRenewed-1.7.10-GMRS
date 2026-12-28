package com.marrybye.retromcrenewed.modules.emi.client.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;

/** What plugins add to the tooltips of all items in EMI. */
public final class EmiStackTooltips {

    private static final List<Function<EmiStack, List<TooltipComponent>>> SOURCES = new ArrayList<>();

    private EmiStackTooltips() {}

    public static void clear() {
        SOURCES.clear();
    }

    public static void add(Function<EmiStack, List<TooltipComponent>> source) {
        SOURCES.add(source);
    }

    public static List<TooltipComponent> get(EmiStack stack) {
        List<TooltipComponent> lines = new ArrayList<>();
        for (Function<EmiStack, List<TooltipComponent>> source : SOURCES) lines.addAll(source.apply(stack));
        return lines;
    }
}
