package com.marrybye.retromcrenewed.bridges.mods.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.recipe.BasicEmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.render.EmiTexture;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.SlotWidget;
import com.marrybye.retromcrenewed.api.emi.widget.TextWidget;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;

/** A rite of Witchery: what is thrown into the circle, the chalk for the circles, and what it needs besides. */
final class RiteEmiRecipe extends BasicEmiRecipe {

    private static final int SLOT = 18;
    private static final int LARGE = 26;
    private static final int LINE = 10;
    private static final int COLUMNS = 7;
    private static final int COLUMNS_WITH_RESULT = 4;
    private static final int WIDTH = 134;
    private static final int COLOR = 0x202020;
    private static final int QUIET = 0x606060;

    private final String name;
    private final String description;
    private List<String> wrapped;
    private final List<Boolean> areOptional = new ArrayList<>();
    private final List<EmiStack> circles = new ArrayList<>();
    private final List<Text> lines = new ArrayList<>();

    RiteEmiRecipe(EmiRecipeCategory category, ResourceLocation id, String name, String description) {
        super(category, id, WIDTH, 0);
        this.name = name;
        this.description = description;
    }

    void addItem(EmiStack item, boolean isOptional) {
        this.inputs.add(item);
        this.areOptional.add(isOptional);
    }

    void addCircle(EmiStack chalk) {
        this.circles.add(chalk);
        this.catalysts.add(chalk);
    }

    void addLine(Text line) {
        this.lines.add(line);
    }

    void setResult(EmiStack result) {
        this.outputs.add(result);
    }

    private int getColumns() {
        return this.outputs.isEmpty() ? COLUMNS : COLUMNS_WITH_RESULT;
    }

    private int getItemsHeight() {
        int rows = (this.inputs.size() + this.getColumns() - 1) / this.getColumns();
        return Math.max(rows * SLOT, this.outputs.isEmpty() ? 0 : LARGE);
    }

    @SuppressWarnings("unchecked")
    private List<String> getDescription() {
        if (this.wrapped == null) this.wrapped = this.description.isEmpty() ? Collections.emptyList()
            : Minecraft.getMinecraft().fontRenderer.listFormattedStringToWidth(this.description, WIDTH);
        return this.wrapped;
    }

    @Override
    public int getDisplayHeight() {
        return LINE + 2
            + this.getDescription()
                .size() * LINE
            + this.getItemsHeight()
            + 2
            + (this.circles.isEmpty() ? 0 : SLOT + 2)
            + this.lines.size() * LINE;
    }

    /** Most rites do something to the world and make nothing. */
    @Override
    public boolean supportsRecipeTree() {
        return !this.outputs.isEmpty() && super.supportsRecipeTree();
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        this.center(widgets, Text.literal(this.name), 0, COLOR);
        int top = LINE + 2;
        int columns = this.getColumns();
        for (int i = 0; i < this.inputs.size(); i++) {
            SlotWidget slot = widgets
                .addSlot(this.inputs.get(i), i % columns * SLOT + this.getLeft(i, columns), top + i / columns * SLOT);
            if (this.areOptional.get(i)) slot.appendTooltip(Text.translatable("emi.retromcrenewed.rite.optional"));
        }
        if (!this.outputs.isEmpty()) {
            widgets.addTexture(EmiTexture.EMPTY_ARROW, COLUMNS_WITH_RESULT * SLOT + 4, top + 4);
            widgets.addSlot(this.outputs.get(0), WIDTH - LARGE, top)
                .large(true)
                .recipeContext(this);
        }
        top += this.getItemsHeight() + 2;
        int left = (WIDTH - this.circles.size() * SLOT) / 2;
        for (int i = 0; i < this.circles.size(); i++) widgets.addSlot(this.circles.get(i), left + i * SLOT, top)
            .catalyst(true)
            .appendTooltip(
                Text.translatable(
                    "emi.retromcrenewed.rite.circle",
                    this.circles.get(i)
                        .getAmount()));
        if (!this.circles.isEmpty()) top += SLOT + 2;
        for (String line : this.getDescription()) {
            this.center(widgets, Text.literal(line), top, QUIET);
            top += LINE;
        }
        for (Text line : this.lines) {
            this.center(widgets, line, top, QUIET);
            top += LINE;
        }
    }

    private int getLeft(int index, int columns) {
        if (!this.outputs.isEmpty()) return 0;
        int inRow = Math.min(columns, this.inputs.size() - index / columns * columns);
        return (WIDTH - inRow * SLOT) / 2;
    }

    private void center(WidgetHolder widgets, Text text, int y, int color) {
        widgets.addText(text, WIDTH / 2, y, color, false)
            .horizontalAlign(TextWidget.Alignment.CENTER);
    }
}
