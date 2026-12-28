package com.marrybye.retromcrenewed.modules.emisupport.client.recipe;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.render.EmiTexture;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.LootTally;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.Numbers;

/** What a block drops instead of itself. */
public final class BlockDropsEmiRecipe extends InfoEmiRecipe {

    private static final int LEFT = SLOT + 32;
    private static final int COLUMN = 27;
    private static final int COLUMNS = 4;
    private static final int ROW = SLOT + LINE;

    private final LootTally tally;
    private final List<LootTally.Line> lines;

    public BlockDropsEmiRecipe(EmiRecipeCategory category, ResourceLocation id, ItemStack block, LootTally tally) {
        super(
            category,
            id,
            (tally.getLines()
                .size() + COLUMNS
                - 1) / COLUMNS * ROW);
        this.tally = tally;
        this.lines = new ArrayList<>(tally.getLines());
        this.lines.sort(
            Comparator.comparingDouble(tally::getChance)
                .reversed());
        this.inputs.add(EmiStack.of(block));
        for (LootTally.Line line : this.lines) this.outputs.add(EmiStack.of(line.getItem()));
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addSlot(this.inputs.get(0), 0, 0);
        widgets.addTexture(EmiTexture.EMPTY_ARROW, SLOT + 4, 1);
        for (int i = 0; i < this.lines.size(); i++) {
            LootTally.Line line = this.lines.get(i);
            String count = Numbers.range(line.getMin(), line.getMax());
            String chance = Numbers.percent(this.tally.getChance(line));
            int x = LEFT + i % COLUMNS * COLUMN;
            int y = i / COLUMNS * ROW;
            widgets.addSlot(this.outputs.get(i), x, y)
                .appendTooltip(Text.translatable("emi.retromcrenewed.drop", count, chance))
                .recipeContext(this);
            addLine(widgets, this.tally.getChance(line) < 1 ? chance : count, x, y + SLOT + 1, QUIET);
        }
    }
}
