package com.marrybye.retromcrenewed.modules.emi.client.screen.widget.config;

import java.util.List;
import java.util.function.Supplier;

import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.widget.ButtonWidget;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.shim.util.Formatting;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.screen.ConfigScreen.Mutator;

public class BooleanWidget extends ConfigEntryWidget {

    private final Mutator<Boolean> mutator;
    private ButtonWidget button;

    public BooleanWidget(Text name, List<TooltipComponent> tooltip, Supplier<String> search, Mutator<Boolean> mutator) {
        super(name, tooltip, search, 20);
        this.mutator = mutator;

        button = EmiPort.newButton(0, 0, 150, 20, getText(), button -> {
            mutator.set(!mutator.get());
            button.setMessage(getText());
        });
        this.setChildren(Immutable.listOf(button));
    }

    public Text getText() {
        if (mutator.get()) {
            return EmiPort.literal("true", Formatting.GREEN);
        } else {
            return EmiPort.literal("false", Formatting.RED);
        }
    }

    @Override
    public void update(int y, int x, int width, int height) {
        button.x = x + width - button.getWidth();
        button.y = y;
    }
}
