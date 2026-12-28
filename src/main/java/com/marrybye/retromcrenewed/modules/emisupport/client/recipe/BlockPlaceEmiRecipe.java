package com.marrybye.retromcrenewed.modules.emisupport.client.recipe;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.BlockPlace;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.Numbers;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.Places;

/** Dimensions, biomes and heights of a block that generates. */
public final class BlockPlaceEmiRecipe extends InfoEmiRecipe {

    private static final int LEFT = SLOT + 4;
    private static final int LINES = 3;
    private static final int GAP = 4;

    private final BlockPlace place;

    public BlockPlaceEmiRecipe(EmiRecipeCategory category, ResourceLocation id, BlockPlace place) {
        super(category, id, place.parts.size() * (LINES * LINE + GAP) - GAP);
        this.place = place;
        this.outputs.add(EmiStack.of(place.block));
    }

    private static String tr(String key, Object... values) {
        return StatCollector.translateToLocalFormatted(key, values);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addSlot(this.outputs.get(0), 0, 0)
            .recipeContext(this);
        int y = 0;
        for (BlockPlace.Part part : this.place.parts) {
            addLine(widgets, Places.getDimension(part.dimension), LEFT, y, COLOR);
            if (part.biomes.isEmpty()) addLine(widgets, tr("emi.retromcrenewed.biomes.all"), LEFT, y + LINE, QUIET);
            else addLine(
                widgets,
                Places.describe(part.biomes, part.dimension),
                LEFT,
                y + LINE,
                QUIET,
                Places.list(part.biomes, part.dimension));
            String heights = tr("emi.retromcrenewed.heights", Numbers.range(part.minY, part.maxY));
            if (part.rarity >= 2) heights += ", " + tr("emi.retromcrenewed.rarity", Math.round(part.rarity));
            addLine(widgets, heights, LEFT, y + 2 * LINE, QUIET);
            y += LINES * LINE + GAP;
        }
    }
}
