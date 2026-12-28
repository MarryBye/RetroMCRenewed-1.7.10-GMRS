package com.marrybye.retromcrenewed.modules.emisupport.client.recipe;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.render.EmiTexture;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.api.info.OreDeposit;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.Numbers;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.OrePlace;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.Places;

/** Where an ore lies: its heights as a chart, how much there is, dimensions and biomes. */
public final class OreEmiRecipe extends InfoEmiRecipe {

    private static final int CHART_TOP = 22;
    private static final int TEXT_TOP = CHART_TOP + OreChart.HEIGHT + 13;
    private static final int LINES = 4;
    private static final int MOST_DROPS = 5;

    private final OrePlace place;
    private final EmiIngredient ore;
    private final List<EmiStack> drops;
    private double[] charted;
    private OreChart chart;

    /** @param others the same ore in other rocks, which leads here as well */
    public OreEmiRecipe(EmiRecipeCategory category, ResourceLocation id, OrePlace place, EmiIngredient ore,
        List<EmiStack> drops, List<EmiStack> others) {
        super(category, id, TEXT_TOP + LINES * LINE);
        this.place = place;
        this.ore = ore;
        this.drops = drops;
        this.outputs.addAll(ore.getEmiStacks());
        for (EmiStack drop : drops) if (!this.outputs.contains(drop)) this.outputs.add(drop);
        for (EmiStack other : others) if (!this.outputs.contains(other)) this.outputs.add(other);
    }

    private static String tr(String key, Object... values) {
        return StatCollector.translateToLocalFormatted(key, values);
    }

    private OreChart getChart() {
        double[] density = this.place.getDensity();
        if (density != this.charted) {
            this.charted = density;
            this.chart = new OreChart(density, WIDTH);
        }
        return this.chart;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addSlot(this.ore, 0, 0)
            .recipeContext(this);
        if (!this.drops.isEmpty()) {
            widgets.addTexture(EmiTexture.EMPTY_ARROW, SLOT + 4, 1);
            for (int i = 0; i < Math.min(MOST_DROPS, this.drops.size()); i++)
                widgets.addSlot(this.drops.get(i), SLOT + 32 + i * SLOT, 0)
                    .recipeContext(this);
        }
        OreChart chart = this.getChart();
        widgets.addDrawable(0, CHART_TOP, WIDTH, OreChart.HEIGHT, (draw, mouseX, mouseY, delta) -> {
            boolean isOver = mouseY >= 0 && mouseY < OreChart.HEIGHT;
            this.getChart()
                .draw(draw, isOver ? mouseX : -1);
        })
            .tooltipText((mouseX, mouseY) -> this.describeHeight(mouseX));
        int bestX = addMark(widgets, chart, chart.best, 0, WIDTH, CONDITION);
        int bestEnd = bestX + widthOf(chart.best) + 3;
        // The numbers at the ends only where the best one leaves a place.
        if (chart.min != chart.best && chart.getX(chart.min) + widthOf(chart.min) / 2 + 3 < bestX)
            addMark(widgets, chart, chart.min, 0, bestX - 3, QUIET);
        if (chart.max != chart.best && chart.getX(chart.max) + widthOf(chart.max) / 2 > bestEnd)
            addMark(widgets, chart, chart.max, bestEnd, WIDTH, QUIET);

        int y = TEXT_TOP;
        String heights = tr("emi.retromcrenewed.heights.best", Numbers.range(chart.goodMin, chart.goodMax)) + ", "
            + tr("emi.retromcrenewed.heights", Numbers.range(chart.min, chart.max));
        addLine(widgets, heights, 0, y, COLOR);
        y += LINE;
        addLine(widgets, this.describeAmount(chart), 0, y, QUIET, this.describeSource());
        y += LINE;
        addLine(widgets, Places.getDimensions(this.place.dimensions), 0, y, QUIET);
        y += LINE;
        List<BiomeGenBase> biomes = this.place.getBiomes();
        if (biomes.isEmpty()) addLine(widgets, tr("emi.retromcrenewed.biomes.all"), 0, y, QUIET);
        else {
            int dimension = this.place.dimensions[0];
            addLine(widgets, Places.describe(biomes, dimension), 0, y, QUIET, Places.list(biomes, dimension));
        }
    }

    private String describeAmount(OreChart chart) {
        return tr("emi.retromcrenewed.ore.amount", Numbers.count(chart.getTotal()));
    }

    /** Where the numbers are from, and the veins if they are known. */
    private List<Text> describeSource() {
        List<Text> lines = new ArrayList<>();
        int chunks = this.place.getChunks();
        lines.add(
            chunks > 0 ? Text.translatable("emi.retromcrenewed.ore.counted", chunks)
                : Text.translatable("emi.retromcrenewed.ore.declared"));
        for (OreDeposit deposit : this.place.declared) {
            List<String> parts = new ArrayList<>();
            if (deposit.getNote() != null) parts.add(tr(deposit.getNote()));
            double veins = deposit.getVeins();
            if (veins >= 1) parts.add(tr("emi.retromcrenewed.veins", Numbers.count(veins)));
            else if (veins > 0) parts.add(tr("emi.retromcrenewed.veins.rare", Math.round(1 / veins)));
            if (deposit.getSize() > 0) parts.add(tr("emi.retromcrenewed.veins.size", deposit.getSize()));
            lines.add(Text.literal(String.join(", ", parts)));
        }
        return lines;
    }

    private static int widthOf(int number) {
        return net.minecraft.client.Minecraft.getMinecraft().fontRenderer.getStringWidth(String.valueOf(number));
    }

    /** The number of a height below the chart. Returns where it is. */
    private static int addMark(WidgetHolder widgets, OreChart chart, int height, int least, int most, int color) {
        int x = Math.min(most - widthOf(height), Math.max(least, chart.getX(height) - widthOf(height) / 2));
        widgets.addText(Text.literal(String.valueOf(height)), x, CHART_TOP + OreChart.HEIGHT + 2, color, false);
        return x;
    }

    private List<Text> describeHeight(int mouseX) {
        OreChart chart = this.getChart();
        int height = chart.getHeight(mouseX);
        List<Text> lines = new ArrayList<>();
        lines.add(Text.translatable("emi.retromcrenewed.height", height));
        lines.add(Text.translatable("emi.retromcrenewed.height.share", Numbers.percent(chart.getShare(height))));
        lines.add(Text.translatable("emi.retromcrenewed.height.blocks", Numbers.count(chart.getDensity(height))));
        return lines;
    }
}
