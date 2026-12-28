package com.marrybye.retromcrenewed.modules.emisupport.client.recipe;

import java.util.Collections;
import java.util.List;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.widget.ButtonWidget;

/** Shows one layer of a structure more or less. */
final class LayerButton extends ButtonWidget {

    static final int WIDTH = 12;
    static final int HEIGHT = 10;
    private static final int UP = 232;
    private static final int DOWN = 244;
    private static final int V = 48;

    private final StructurePicture picture;

    LayerButton(int x, int y, StructurePicture picture, int step) {
        super(
            x,
            y,
            WIDTH,
            HEIGHT,
            step > 0 ? UP : DOWN,
            V,
            () -> step > 0 ? picture.getLayer() < picture.getLayers() : picture.getLayer() > 1,
            (mouseX, mouseY, button) -> picture.moveLayer(step));
        this.picture = picture;
    }

    @Override
    public List<TooltipComponent> getTooltip(int mouseX, int mouseY) {
        return Collections
            .singletonList(TooltipComponent.of(Text.literal(MultiblockEmiRecipe.describeLayer(this.picture))));
    }
}
