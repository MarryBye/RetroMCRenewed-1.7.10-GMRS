package com.marrybye.retromcrenewed.api.emi.widget;

import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;

public interface WidgetTooltipHolder<T> {

    T tooltip(BiFunction<Integer, Integer, List<TooltipComponent>> tooltipSupplier);

    default T tooltip(List<TooltipComponent> tooltip) {
        return tooltip((mx, my) -> tooltip);
    }

    default T tooltipText(BiFunction<Integer, Integer, List<Text>> tooltipSupplier) {
        return tooltip(
            (x, y) -> tooltipSupplier.apply(x, y)
                .stream()
                .map(Text::asOrderedText)
                .map(TooltipComponent::of)
                .collect(Collectors.toList()));
    }

    default T tooltipText(List<Text> tooltip) {
        return tooltip(
            tooltip.stream()
                .map(Text::asOrderedText)
                .map(TooltipComponent::of)
                .collect(Collectors.toList()));
    }
}
