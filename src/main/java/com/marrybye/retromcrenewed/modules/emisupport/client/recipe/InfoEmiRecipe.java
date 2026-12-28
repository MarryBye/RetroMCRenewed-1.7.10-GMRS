package com.marrybye.retromcrenewed.modules.emisupport.client.recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.recipe.BasicEmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;

/** A page that tells something and makes nothing, so chains of recipes do not go through it. */
abstract class InfoEmiRecipe extends BasicEmiRecipe {

    static final int WIDTH = 160;
    static final int LINE = 10;
    static final int SLOT = 18;
    static final int COLOR = 0xFFFFFF;
    static final int QUIET = 0x404040;
    /** Only under some condition, which the tooltip tells. */
    static final int CONDITION = 0x8A4500;

    InfoEmiRecipe(EmiRecipeCategory category, ResourceLocation id, int height) {
        super(category, id, WIDTH, height);
    }

    /** One line, shortened if it does not fit. The whole text is in the tooltip then, or what is given for it. */
    static void addLine(WidgetHolder widgets, String text, int x, int y, int color, List<Text> tooltip) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int space = widgets.getWidth() - x;
        String shown = text;
        if (font.getStringWidth(text) > space) {
            shown = font.trimStringToWidth(text, space - font.getStringWidth("...")) + "...";
            tooltip = new ArrayList<>(tooltip);
            tooltip.add(0, Text.literal(text));
        }
        // Dark letters are not readable with a shadow.
        widgets.addText(Text.literal(shown), x, y, color, color == COLOR);
        if (!tooltip.isEmpty()) widgets.addTooltipText(tooltip, x, y - 1, font.getStringWidth(shown), LINE);
    }

    static void addLine(WidgetHolder widgets, String text, int x, int y, int color) {
        addLine(widgets, text, x, y, color, Collections.emptyList());
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }
}
