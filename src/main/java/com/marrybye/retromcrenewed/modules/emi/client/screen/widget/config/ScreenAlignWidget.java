package com.marrybye.retromcrenewed.modules.emi.client.screen.widget.config;

import java.util.List;
import java.util.function.Supplier;

import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.widget.ButtonWidget;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.config.ScreenAlign;
import com.marrybye.retromcrenewed.modules.emi.client.screen.ConfigScreen.Mutator;

public class ScreenAlignWidget extends ConfigEntryWidget {

    private final Mutator<ScreenAlign> mutator;
    private ButtonWidget horizontal, vertical;

    public ScreenAlignWidget(Text name, List<TooltipComponent> tooltip, Supplier<String> search,
        Mutator<ScreenAlign> mutator) {
        super(name, tooltip, search, 20);
        this.mutator = mutator;

        horizontal = EmiPort.newButton(0, 0, 106, 20, getHorizontalText(), button -> {
            EnumWidget.page(mutator.get().horizontal, v -> true, c -> {
                mutator.get().horizontal = (ScreenAlign.Horizontal) c;
                mutator.set(mutator.get());
            });
        });
        vertical = EmiPort.newButton(0, 0, 106, 20, getVerticalText(), button -> {
            EnumWidget.page(mutator.get().vertical, v -> true, c -> {
                mutator.get().vertical = (ScreenAlign.Vertical) c;
                mutator.set(mutator.get());
            });
        });
        this.setChildren(Immutable.listOf(horizontal, vertical));
    }

    public Text getHorizontalText() {
        return mutator.get().horizontal.getText();
    }

    public Text getVerticalText() {
        return mutator.get().vertical.getText();
    }

    @Override
    public void update(int y, int x, int width, int height) {
        horizontal.x = x + width - horizontal.getWidth() - vertical.getWidth() - 7;
        horizontal.y = y;
        vertical.x = x + width - vertical.getWidth();
        vertical.y = y;
    }
}
