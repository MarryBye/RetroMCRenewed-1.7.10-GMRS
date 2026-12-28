package com.marrybye.retromcrenewed.bridges.mods.client.thaumcraft;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.recipe.BasicEmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.render.EmiTexture;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.TextWidget;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;

/** A recipe of any station of Thaumcraft: things at some places, aspects in rows and the research that it needs. */
final class MagicEmiRecipe extends BasicEmiRecipe {

    static final int SLOT = 18;
    private static final int LARGE = 26;
    private static final int ARROW_WIDTH = 24;
    private static final int LINE = 11;
    private static final int QUIET = 0x404040;

    private final List<Consumer<WidgetHolder>> parts = new ArrayList<>();
    private boolean isInformation;

    MagicEmiRecipe(EmiRecipeCategory category, ResourceLocation id, int width) {
        super(category, id, width, 0);
    }

    MagicEmiRecipe input(EmiIngredient stack, int x, int y) {
        this.inputs.add(stack);
        return this.show(stack, x, y);
    }

    /** A place that belongs to the picture, but asks for nothing. */
    MagicEmiRecipe show(EmiIngredient stack, int x, int y) {
        this.parts.add(widgets -> widgets.addSlot(stack, x, y));
        this.height = Math.max(this.height, y + SLOT);
        return this;
    }

    MagicEmiRecipe output(EmiStack stack, int x, int y) {
        this.outputs.add(stack);
        this.parts.add(
            widgets -> widgets.addSlot(stack, x, y)
                .large(true)
                .recipeContext(this));
        this.height = Math.max(this.height, y + LARGE);
        return this;
    }

    /** Further things for which this page is found, without a place in the picture. */
    MagicEmiRecipe about(EmiStack stack) {
        this.outputs.add(stack);
        return this;
    }

    MagicEmiRecipe arrow(int x, int y) {
        this.parts.add(widgets -> widgets.addTexture(EmiTexture.EMPTY_ARROW, x, y));
        this.height = Math.max(this.height, y + ARROW_WIDTH - 7);
        return this;
    }

    /**
     * Below everything that is there already.
     *
     * @param isUsedUp false for the vis of a wand, which chains of recipes do not count
     */
    MagicEmiRecipe aspects(List<AspectStack> aspects, boolean isUsedUp) {
        return this.aspectsAt(aspects, isUsedUp, 0, this.height + 2, this.width);
    }

    MagicEmiRecipe aspectsAt(List<AspectStack> aspects, boolean isUsedUp, int left, int top, int room) {
        int columns = room / SLOT;
        for (int i = 0; i < aspects.size(); i++) {
            int inRow = Math.min(columns, aspects.size() - i / columns * columns);
            int x = left + (room - inRow * SLOT) / 2 + i % columns * SLOT;
            if (isUsedUp) this.inputs.add(aspects.get(i));
            else this.catalysts.add(aspects.get(i));
            AspectStack aspect = aspects.get(i);
            int y = top + i / columns * SLOT;
            this.parts.add(
                widgets -> widgets.addSlot(aspect, x, y)
                    .drawBack(false));
            this.height = Math.max(this.height, y + SLOT);
        }
        return this;
    }

    MagicEmiRecipe line(Text text) {
        int y = this.height + 2;
        this.parts.add(
            widgets -> widgets.addText(text, this.width / 2, y, QUIET, false)
                .horizontalAlign(TextWidget.Alignment.CENTER));
        this.height = y + LINE - 2;
        return this;
    }

    MagicEmiRecipe research(String key) {
        if (key == null || key.isEmpty() || !Research.exists(key)) return this;
        int y = this.height + 2;
        this.parts.add(widgets -> widgets.add(new ResearchLink(key, 0, y, this.width, true)));
        this.height = y + LINE - 1;
        return this;
    }

    /** Tells something and makes nothing. */
    MagicEmiRecipe information() {
        this.isInformation = true;
        return this;
    }

    @Override
    public boolean supportsRecipeTree() {
        return !this.isInformation && super.supportsRecipeTree();
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        for (Consumer<WidgetHolder> part : this.parts) part.accept(widgets);
    }
}
