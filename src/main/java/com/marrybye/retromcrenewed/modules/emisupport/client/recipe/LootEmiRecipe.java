package com.marrybye.retromcrenewed.modules.emisupport.client.recipe;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.api.info.LootSource;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.LootTally;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.Numbers;

/** Everything that a chest may hold, the most frequent things first. */
public final class LootEmiRecipe extends InfoEmiRecipe {

    private static final int COLUMNS = 8;
    private static final int COLUMN = WIDTH / COLUMNS;
    private static final int TOP = 20;

    private final LootSource source;
    private final LootTally tally;
    private final List<LootTally.Line> lines;

    public LootEmiRecipe(EmiRecipeCategory category, ResourceLocation id, LootSource source, LootTally tally) {
        super(
            category,
            id,
            TOP + (tally.getLines()
                .size() + COLUMNS
                - 1) / COLUMNS * SLOT);
        this.source = source;
        this.tally = tally;
        this.lines = new ArrayList<>(tally.getLines());
        this.lines.sort(
            Comparator.comparingDouble(tally::getChance)
                .reversed());
        ItemStack price = source.getPrice();
        if (price != null) this.inputs.add(EmiStack.of(price));
        for (LootTally.Line line : this.lines) this.outputs.add(EmiStack.of(line.getItem()));
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addSlot(this.inputs.isEmpty() ? EmiStack.of(this.source.getIcon()) : this.inputs.get(0), 0, 0)
            .drawBack(!this.inputs.isEmpty());
        addLine(widgets, StatCollector.translateToLocal("loot." + this.source.getId()), SLOT + 4, 5, COLOR);
        for (int i = 0; i < this.lines.size(); i++) {
            LootTally.Line line = this.lines.get(i);
            widgets.addSlot(this.outputs.get(i), i % COLUMNS * COLUMN, TOP + i / COLUMNS * SLOT)
                .appendTooltip(
                    Text.translatable(
                        "emi.retromcrenewed.drop",
                        Numbers.range(line.getMin(), line.getMax()),
                        Numbers.percent(this.tally.getChance(line))))
                .recipeContext(this);
        }
    }
}
