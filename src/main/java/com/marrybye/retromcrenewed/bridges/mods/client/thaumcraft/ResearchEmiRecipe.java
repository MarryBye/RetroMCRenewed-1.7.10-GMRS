package com.marrybye.retromcrenewed.bridges.mods.client.thaumcraft;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.api.emi.recipe.BasicEmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.common.compat.Reading;

/** What a research is about, what it needs and what it teaches. */
final class ResearchEmiRecipe extends BasicEmiRecipe {

    private static final int WIDTH = 170;
    private static final int SLOT = 18;
    private static final int LINE = 10;
    private static final int COLUMNS = WIDTH / SLOT;
    private static final int MOST_TAUGHT = 2 * COLUMNS;
    private static final int BLACK = 0x202020;
    private static final int QUIET = 0x505050;

    private final Object research;
    private final String key;
    private final List<AspectStack> cost;
    private final List<EmiIngredient> triggers = new ArrayList<>();
    private final List<String> parents;

    ResearchEmiRecipe(EmiRecipeCategory category, Object research, List<EmiStack> taught) {
        super(category, null, WIDTH, 0);
        this.research = research;
        this.key = Reading.get(research, "key");
        this.id = new ResourceLocation(AspectStack.MOD, "/research/" + this.key.toLowerCase(java.util.Locale.ROOT));
        this.cost = Magic.toStacks(Reading.get(research, "tags"));
        this.parents = Research.getParents(research);
        for (ItemStack item : Research.getItemTriggers(research)) this.triggers.add(Magic.toIngredient(item));
        this.triggers.addAll(Research.getAspectTriggers(research));
        this.inputs.addAll(this.cost);
        this.catalysts.addAll(this.triggers);
        this.outputs.addAll(taught);
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    /** Text is as long as the language makes it. */
    @Override
    public int getDisplayHeight() {
        if (this.height == 0) this.height = this.arrange(null);
        return this.height;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        this.arrange(widgets);
    }

    private static String tr(String key, Object... values) {
        return StatCollector.translateToLocalFormatted("emi.retromcrenewed.research." + key, values);
    }

    /** @return the height; without widgets it is only measured */
    private int arrange(WidgetHolder widgets) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        if (widgets != null) {
            ItemStack icon = Reading.get(this.research, "icon_item");
            ResourceLocation picture = Reading.get(this.research, "icon_resource");
            if (icon != null && icon.getItemDamage() == OreDictionary.WILDCARD_VALUE)
                icon = new ItemStack(icon.getItem());
            if (icon != null) widgets.addSlot(EmiStack.of(icon), 0, 0)
                .drawBack(false);
            else if (picture != null) widgets.addDrawable(1, 1, 16, 16, (draw, mouseX, mouseY, delta) -> {
                Minecraft.getMinecraft()
                    .getTextureManager()
                    .bindTexture(picture);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glColor4f(1, 1, 1, 1);
                Gui.func_152125_a(0, 0, 0, 0, 1, 1, 16, 16, 1, 1);
            });
            widgets.add(new ResearchLink(this.key, SLOT + 3, 0, WIDTH - SLOT - 3, false));
        }
        int y = LINE;
        for (Object line : font
            .listFormattedStringToWidth(Research.getCategory(this.research) + this.describeKind(), WIDTH - SLOT - 3)) {
            this.write(widgets, (String) line, SLOT + 3, y, QUIET);
            y += LINE;
        }
        y += 2;
        for (Object line : font.listFormattedStringToWidth(Reading.call(this.research, "getText"), WIDTH)) {
            this.write(widgets, (String) line, 0, y, BLACK);
            y += LINE;
        }
        if (!this.parents.isEmpty()) {
            this.write(widgets, tr("parents"), 0, y + 2, QUIET);
            y += LINE + 2;
            for (String parent : this.parents) {
                if (widgets != null) widgets.add(new ResearchLink(parent, 4, y, WIDTH - 4, false));
                y += LINE;
            }
        }
        List<EmiIngredient> needed = new ArrayList<>(this.cost);
        // Those that come with others or with a start of the game cost nothing.
        if (!needed.isEmpty() && !Research.is(this.research, "AutoUnlock") && !Research.is(this.research, "Virtual"))
            y = this.addRow(widgets, tr("cost"), needed, y);
        if (!this.triggers.isEmpty()) y = this.addRow(widgets, tr("examine"), this.triggers, y);
        List<String> mobs = Research.getEntityTriggers(this.research);
        if (!mobs.isEmpty()) {
            for (Object line : font.listFormattedStringToWidth(tr("examine_mobs", String.join(", ", mobs)), WIDTH)) {
                this.write(widgets, (String) line, 0, y + 2, QUIET);
                y += LINE;
            }
            y += 2;
        }
        if (!this.outputs.isEmpty()) y = this
            .addRow(widgets, tr("teaches"), this.outputs.subList(0, Math.min(MOST_TAUGHT, this.outputs.size())), y);
        return y;
    }

    private String describeKind() {
        for (String kind : new String[] { "AutoUnlock", "Virtual", "Lost", "Hidden", "Concealed", "Secondary" })
            if (Research.is(this.research, kind)) return " - " + tr(kind.toLowerCase(java.util.Locale.ROOT));
        return "";
    }

    private void write(WidgetHolder widgets, String text, int x, int y, int color) {
        if (widgets != null) widgets.addText(Text.literal(text), x, y, color, false);
    }

    private int addRow(WidgetHolder widgets, String title, List<? extends EmiIngredient> stacks, int y) {
        this.write(widgets, title, 0, y + 2, QUIET);
        int top = y + LINE + 2;
        if (widgets != null) for (int i = 0; i < stacks.size(); i++)
            widgets.addSlot(stacks.get(i), i % COLUMNS * SLOT, top + i / COLUMNS * SLOT)
                .drawBack(false);
        return top + (stacks.size() + COLUMNS - 1) / COLUMNS * SLOT;
    }
}
