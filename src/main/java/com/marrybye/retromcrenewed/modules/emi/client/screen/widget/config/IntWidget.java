package com.marrybye.retromcrenewed.modules.emi.client.screen.widget.config;

import java.util.List;
import java.util.function.Supplier;

import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.modules.emi.client.screen.ConfigScreen.Mutator;

public class IntWidget extends ConfigEntryWidget {

    public final IntEdit edit;

    public IntWidget(Text name, List<TooltipComponent> tooltip, Supplier<String> search, Mutator<Integer> mutator) {
        super(name, tooltip, search, 20);
        this.edit = new IntEdit(150, () -> mutator.get(), i -> mutator.set(i));
        this.setChildren(Immutable.listOf(edit.text, edit.up, edit.down));
    }

    @Override
    public void update(int y, int x, int width, int height) {
        int right = x + width;
        edit.setPosition(right - 150, y);
    }
}
