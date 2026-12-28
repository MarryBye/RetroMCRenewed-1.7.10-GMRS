package com.marrybye.retromcrenewed.modules.emisupport.client.recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.render.EmiTexture;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.api.info.OreDeposit;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.Numbers;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.Places;

/** Where an ore lies: its heights as a chart, how much there is, dimensions and biomes. */
public final class OreEmiRecipe extends InfoEmiRecipe {

    private static final int CHART_TOP = 22;
    private static final int CHART_HEIGHT = 20;
    private static final int TEXT_TOP = CHART_TOP + CHART_HEIGHT + 12;
    private static final int LINES = 4;
    private static final int MOST_DROPS = 5;
    private static final int LOWEST_WORLD = 128;
    private static final int ROCK = 0xFF2B2B2B;
    private static final int ORE = 0xFF5FB8C8;
    private static final int AXIS = 0xFF8B8B8B;

    private final OreDeposit deposit;
    private final EmiIngredient ore;
    private final List<EmiStack> drops;
    private final List<BiomeGenBase> biomes;
    /** The height at the right end of the chart. */
    private final int top;

    /** @param others the same ore in other rocks, which leads here as well */
    public OreEmiRecipe(EmiRecipeCategory category, ResourceLocation id, OreDeposit deposit, EmiIngredient ore,
        List<EmiStack> drops, List<EmiStack> others) {
        super(category, id, TEXT_TOP + LINES * LINE);
        this.deposit = deposit;
        this.ore = ore;
        this.drops = drops;
        this.outputs.addAll(ore.getEmiStacks());
        for (EmiStack drop : drops) if (!this.outputs.contains(drop)) this.outputs.add(drop);
        for (EmiStack other : others) if (!this.outputs.contains(other)) this.outputs.add(other);
        this.biomes = deposit.getBiomes() == null ? Collections.emptyList()
            : Places.getBiomes(deposit.getDimensions()[0], deposit.getBiomes());
        this.top = deposit.getMaxY() < LOWEST_WORLD ? LOWEST_WORLD : 256;
    }

    private static String tr(String key, Object... values) {
        return StatCollector.translateToLocalFormatted(key, values);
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
        widgets.addDrawable(0, CHART_TOP, WIDTH, CHART_HEIGHT, (draw, mouseX, mouseY, delta) -> this.drawChart(draw))
            .tooltipText((mouseX, mouseY) -> this.describeHeight(mouseX));
        int min = this.deposit.getMinY();
        int max = this.deposit.getMaxY();
        this.addMark(widgets, min, 0);
        this.addMark(widgets, max, getX(min) + widthOf(min) + 4);

        int y = TEXT_TOP;
        String heights = tr("emi.retromcrenewed.heights", Numbers.range(min, max));
        if (this.deposit.getShape() == OreDeposit.Shape.PEAK)
            heights += ", " + tr("emi.retromcrenewed.heights.best", (min + max) / 2);
        addLine(widgets, heights, 0, y, COLOR);
        y += LINE;
        addLine(widgets, this.describeVeins(), 0, y, QUIET);
        y += LINE;
        addLine(widgets, Places.getDimensions(this.deposit.getDimensions()), 0, y, QUIET);
        y += LINE;
        if (this.biomes.isEmpty()) addLine(widgets, tr("emi.retromcrenewed.biomes.all"), 0, y, QUIET);
        else {
            int dimension = this.deposit.getDimensions()[0];
            addLine(widgets, Places.describe(this.biomes, dimension), 0, y, QUIET, Places.list(this.biomes, dimension));
        }
    }

    private String describeVeins() {
        List<String> parts = new ArrayList<>();
        if (this.deposit.getNote() != null) parts.add(tr(this.deposit.getNote()));
        double veins = this.deposit.getVeins();
        if (veins >= 1) parts.add(tr("emi.retromcrenewed.veins", Numbers.count(veins)));
        else if (veins > 0) parts.add(tr("emi.retromcrenewed.veins.rare", Math.round(1 / veins)));
        if (this.deposit.getSize() > 0) parts.add(tr("emi.retromcrenewed.veins.size", this.deposit.getSize()));
        return String.join(", ", parts);
    }

    private int getX(int height) {
        return height * WIDTH / this.top;
    }

    private static int widthOf(int number) {
        return net.minecraft.client.Minecraft.getMinecraft().fontRenderer.getStringWidth(String.valueOf(number));
    }

    /** The number of a height below the chart, not over the one before it. */
    private void addMark(WidgetHolder widgets, int height, int least) {
        int x = Math.min(WIDTH - widthOf(height), Math.max(least, this.getX(height) - widthOf(height) / 2));
        widgets.addText(Text.literal(String.valueOf(height)), x, CHART_TOP + CHART_HEIGHT + 2, QUIET, false);
    }

    private void drawChart(DrawContext draw) {
        draw.fill(0, 0, WIDTH, CHART_HEIGHT, ROCK);
        for (int x = 0; x < WIDTH; x++) {
            int from = x * this.top / WIDTH;
            int to = Math.max(from, (x + 1) * this.top / WIDTH - 1);
            double share = 0;
            for (int y = from; y <= to; y++) share = Math.max(share, this.deposit.getShare(y));
            int height = (int) Math.round(share * (CHART_HEIGHT - 4));
            if (height > 0) draw.fill(x, CHART_HEIGHT - 1 - height, x + 1, CHART_HEIGHT - 1, ORE);
        }
        draw.fill(0, CHART_HEIGHT - 1, WIDTH, CHART_HEIGHT, AXIS);
    }

    private List<Text> describeHeight(int mouseX) {
        int y = Math.max(0, Math.min(this.top - 1, mouseX * this.top / WIDTH));
        List<Text> lines = new ArrayList<>();
        lines.add(Text.translatable("emi.retromcrenewed.height", y));
        lines.add(Text.translatable("emi.retromcrenewed.height.share", Numbers.percent(this.deposit.getShare(y))));
        return lines;
    }
}
