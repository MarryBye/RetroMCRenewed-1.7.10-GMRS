package com.marrybye.retromcrenewed.modules.emi.client.screen.widget.config;

import java.util.List;
import java.util.function.Supplier;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.widget.ButtonWidget;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.widget.ClickableWidget;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.config.SidebarSubpanels;
import com.marrybye.retromcrenewed.modules.emi.client.config.SidebarType;
import com.marrybye.retromcrenewed.modules.emi.client.screen.ConfigScreen.Mutator;

public class SidebarSubpanelsWidget extends ConfigEntryWidget {

    private List<ButtonWidget> buttons = Lists.newArrayList();
    private List<ClickableWidget> raws = Lists.newArrayList();
    private List<IntEdit> rows = Lists.newArrayList();
    private Mutator<SidebarSubpanels> mutator;

    public SidebarSubpanelsWidget(Text name, List<TooltipComponent> tooltip, Supplier<String> search,
        Mutator<SidebarSubpanels> mutator) {
        super(name, tooltip, search, 0);
        this.mutator = mutator;
        setChildren(raws);
        updateButtons();
    }

    public void updateButtons() {
        raws.clear();
        buttons.clear();
        SidebarSubpanels pages = mutator.get();
        for (int i = 0; i < pages.subpanels.size(); i++) {
            final int j = i;
            SidebarSubpanels.Subpanel page = pages.subpanels.get(i);
            buttons.add(EmiPort.newButton(0, 0, 150, 20, page.type.getText(), b -> {
                EnumWidget.page(page.type, t -> true, t -> {
                    pages.subpanels.get(j).type = (SidebarType) t;
                    pages.unique();
                });
            }));
            IntEdit edit = new IntEdit(40, () -> page.rows(), (ni) -> page.rows = Math.max(1, ni));
            rows.add(edit);
            raws.add(edit.up);
            raws.add(edit.down);
            raws.add(edit.text);
        }
        buttons.add(EmiPort.newButton(0, 0, 20, 20, EmiPort.literal("+"), b -> {
            EnumWidget.page(SidebarType.INDEX, t -> true, t -> {
                pages.subpanels.add(new SidebarSubpanels.Subpanel((SidebarType) t, 1));
                pages.unique();
            });
        }));
        raws.addAll(buttons);
    }

    @Override
    public List<TooltipComponent> getTooltip(int mouseX, int mouseY) {
        for (IntEdit edit : rows) {
            if (edit.contains(mouseX, mouseY)) {
                return Immutable
                    .listOf(TooltipComponent.of(EmiPort.ordered(EmiPort.translatable("emi.sidebar.size.rows"))));
            }
        }
        return super.getTooltip(mouseX, mouseY);
    }

    @Override
    public void update(int y, int x, int width, int height) {
        int h = 0;
        for (int i = 0; i < buttons.size() - 1; i++) {
            ButtonWidget button = buttons.get(i);
            button.x = x + width - 174;
            button.y = y + h;
            h += 24;
        }
        h = 0;
        for (int i = 0; i < rows.size(); i++) {
            IntEdit edit = rows.get(i);
            edit.setPosition(x + width - 218, y + h);
            h += 24;
        }
        ButtonWidget button = buttons.get(buttons.size() - 1);
        button.x = x + width - 20;
        button.y = y;
    }

    @Override
    public int getHeight() {
        if (!isVisible() || !isParentVisible()) {
            return 0;
        }
        if (buttons.size() == 1) {
            return 20;
        }
        return buttons.size() * 24 - 28;
    }
}
