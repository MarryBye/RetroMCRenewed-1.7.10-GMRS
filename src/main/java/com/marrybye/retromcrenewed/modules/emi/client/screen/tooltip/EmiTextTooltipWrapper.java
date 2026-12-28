package com.marrybye.retromcrenewed.modules.emi.client.screen.tooltip;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.OrderedTextTooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.text.OrderedText;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;

public class EmiTextTooltipWrapper extends OrderedTextTooltipComponent {

    public EmiIngredient stack;

    public EmiTextTooltipWrapper(EmiIngredient stack, OrderedText text) {
        super(text);
        this.stack = stack;
    }

    public EmiTextTooltipWrapper(EmiIngredient stack, OrderedTextTooltipComponent original) {
        super(original.getText());
        this.stack = stack;
    }
}
