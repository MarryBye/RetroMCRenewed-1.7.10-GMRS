package com.marrybye.retromcrenewed.bridges.mods.client.thaumcraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.widget.Bounds;
import com.marrybye.retromcrenewed.api.emi.widget.Widget;

/** The name of a research, green if the player has it. A click opens its page. */
final class ResearchLink extends Widget {

    private static final int HEIGHT = 10;
    private static final int KNOWN = 0x1E6B1E;
    private static final int UNKNOWN = 0x7A2E2E;
    private static final int HOVERED = 0x3A3AB0;

    private final String key;
    private final Bounds bounds;
    private final String shown;
    private final boolean isKnown;

    ResearchLink(String key, int x, int y, int width, boolean isCentered) {
        this.key = key;
        this.isKnown = Research.isKnown(key);
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        String name = Research.getName(key);
        if (font.getStringWidth(name) > width)
            name = font.trimStringToWidth(name, width - font.getStringWidth("...")) + "...";
        this.shown = name;
        int used = font.getStringWidth(name);
        this.bounds = new Bounds(isCentered ? x + (width - used) / 2 : x, y, used, HEIGHT);
    }

    @Override
    public Bounds getBounds() {
        return this.bounds;
    }

    @Override
    public boolean isClickable() {
        return Research.getPage(this.key) != null;
    }

    @Override
    public void render(DrawContext draw, int mouseX, int mouseY, float delta) {
        int color = this.bounds.contains(mouseX, mouseY) ? HOVERED : this.isKnown ? KNOWN : UNKNOWN;
        Minecraft.getMinecraft().fontRenderer.drawString(this.shown, this.bounds.x(), this.bounds.y() + 1, color);
    }

    @Override
    public List<TooltipComponent> getTooltip(int mouseX, int mouseY) {
        List<TooltipComponent> lines = new ArrayList<>();
        lines.add(TooltipComponent.of(Text.literal(Research.getName(this.key))));
        lines.add(
            TooltipComponent
                .of(Text.translatable("emi.retromcrenewed.research." + (this.isKnown ? "known" : "unknown"))));
        return Collections.unmodifiableList(lines);
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        EmiRecipe page = Research.getPage(this.key);
        if (page == null || button != 0) return false;
        EmiApi.displayRecipe(page);
        return true;
    }
}
