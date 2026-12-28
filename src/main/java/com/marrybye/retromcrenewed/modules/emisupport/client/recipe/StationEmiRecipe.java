package com.marrybye.retromcrenewed.modules.emisupport.client.recipe;

import java.util.Arrays;
import java.util.List;

import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.recipe.BasicEmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.render.EmiTexture;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.SlotWidget;
import com.marrybye.retromcrenewed.api.emi.widget.TextWidget;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;

/** The ingredients in a row, an arrow and the result, with a line of text below if there is something to say. */
public class StationEmiRecipe extends BasicEmiRecipe {

    protected static final int SLOT = 18;
    private static final int GAP = 4;
    private static final int ARROW = 24;
    private static final int NOTE_HEIGHT = 12;
    private static final int LEAST_WIDTH = 76;

    private Text note;

    public StationEmiRecipe(EmiRecipeCategory category, ResourceLocation id, EmiStack output, EmiIngredient... inputs) {
        this(category, id, Arrays.asList(inputs), Arrays.asList(output));
    }

    public StationEmiRecipe(EmiRecipeCategory category, ResourceLocation id, List<EmiIngredient> inputs,
        List<EmiStack> outputs) {
        super(category, id, 0, SLOT);
        this.inputs.addAll(inputs);
        this.outputs.addAll(outputs);
        this.width = Math.max(LEAST_WIDTH, (inputs.size() + 1) * SLOT + ARROW + 2 * GAP);
    }

    public StationEmiRecipe withNote(Text note) {
        this.note = note;
        this.height = SLOT + NOTE_HEIGHT;
        return this;
    }

    protected SlotWidget addInput(WidgetHolder widgets, int index, int x, int y) {
        return widgets.addSlot(this.inputs.get(index), x, y);
    }

    protected SlotWidget addOutput(WidgetHolder widgets, int x, int y) {
        return widgets.addSlot(this.outputs.get(0), x, y);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        int used = (this.inputs.size() + 1) * SLOT + ARROW + 2 * GAP;
        int x = (this.width - used) / 2;
        for (int i = 0; i < this.inputs.size(); i++, x += SLOT) addInput(widgets, i, x, 0);
        widgets.addTexture(EmiTexture.EMPTY_ARROW, x + GAP, 1);
        addOutput(widgets, x + ARROW + 2 * GAP, 0).recipeContext(this);
        if (this.note != null) widgets.addText(this.note, this.width / 2, SLOT + 3, -1, true)
            .horizontalAlign(TextWidget.Alignment.CENTER);
    }
}
