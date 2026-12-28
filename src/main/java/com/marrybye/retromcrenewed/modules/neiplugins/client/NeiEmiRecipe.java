package com.marrybye.retromcrenewed.modules.neiplugins.client;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.api.emi.recipe.BasicEmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.DrawableWidget;
import com.marrybye.retromcrenewed.api.emi.widget.SlotWidget;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.lib.gui.GuiDraw;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.PositionedStack;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.GuiRecipe;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.IRecipeHandler;

/** A recipe that its mod draws itself. Only the items are slots of EMI. */
final class NeiEmiRecipe extends BasicEmiRecipe {

    private static final int WIDTH = 166;
    /** Of a page of Not Enough Items, which has one or two recipes. */
    private static final int PAGE_HEIGHT = 130;
    private static final int SLOT = 18;

    final NeiPage page;
    final IRecipeHandler handler;
    final int number;
    private final List<PositionedStack> shown = new ArrayList<>();
    private final PositionedStack result;

    NeiEmiRecipe(EmiRecipeCategory category, ResourceLocation id, NeiPage page, IRecipeHandler handler, int number) {
        super(category, id, WIDTH, PAGE_HEIGHT / Math.max(1, Math.min(2, handler.recipiesPerPage())));
        this.page = page;
        this.handler = handler;
        this.number = number;
        this.result = handler.getResultStack(number);
        List<PositionedStack> ingredients = notNull(handler.getIngredientStacks(number));
        List<PositionedStack> others = notNull(handler.getOtherStacks(number));
        int right = 0;
        for (PositionedStack stack : ingredients) {
            this.inputs.add(toIngredient(stack));
            right = Math.max(right, stack.relx);
        }
        if (isThere(this.result)) this.outputs.addAll(toIngredient(this.result).getEmiStacks());
        for (PositionedStack stack : others) {
            // Fuel is below the ingredients, more results are behind the arrow.
            if (stack.relx > right) this.outputs.addAll(toIngredient(stack).getEmiStacks());
            else this.catalysts.add(toIngredient(stack));
        }
        this.shown.addAll(ingredients);
        this.shown.addAll(others);
        for (PositionedStack stack : this.shown) this.height = Math.max(this.height, stack.rely + SLOT);
        if (isThere(this.result)) this.height = Math.max(this.height, this.result.rely + SLOT);
    }

    private static List<PositionedStack> notNull(List<PositionedStack> stacks) {
        return stacks == null ? Collections.emptyList()
            : stacks.stream()
                .filter(NeiEmiRecipe::isThere)
                .collect(Collectors.toList());
    }

    private static boolean isThere(PositionedStack stack) {
        return stack != null && stack.items != null
            && Arrays.stream(stack.items)
                .anyMatch(item -> item != null && item.getItem() != null);
    }

    static EmiIngredient toIngredient(PositionedStack stack) {
        List<EmiIngredient> kinds = new ArrayList<>();
        for (ItemStack item : stack.items)
            if (item != null && item.getItem() != null) kinds.add(EmiStack.ofPotentialTag(item));
        return kinds.size() == 1 ? kinds.get(0) : EmiIngredient.of(kinds);
    }

    /** Tells recipes apart that were found several times. */
    String describe() {
        return this.inputs + " > " + this.outputs;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.add(new Picture(true));
        for (PositionedStack stack : this.shown) widgets.add(new ItemSlot(stack));
        if (isThere(this.result)) widgets.add(new ItemSlot(this.result))
            .recipeContext(this);
        widgets.add(new Picture(false));
    }

    /** @param mouseX inside of the recipe */
    static GuiRecipe getScreen(int mouseX, int mouseY) {
        Point mouse = GuiDraw.getMousePosition();
        return new GuiRecipe(new Point(mouse.x - mouseX, mouse.y - mouseY));
    }

    /** Plugins expect that the screen which is open is the one of Not Enough Items. */
    private static <T> T inScreen(int mouseX, int mouseY, Function<GuiRecipe, T> action) {
        Minecraft mc = Minecraft.getMinecraft();
        GuiScreen open = mc.currentScreen;
        GuiRecipe screen = getScreen(mouseX, mouseY);
        mc.currentScreen = screen;
        try {
            return action.apply(screen);
        } finally {
            mc.currentScreen = open;
        }
    }

    private static List<TooltipComponent> toComponents(List<String> lines) {
        return lines.stream()
            .map(
                line -> TooltipComponent.of(
                    Text.literal(line)
                        .asOrderedText()))
            .collect(Collectors.toList());
    }

    /** What the mod draws below and above the items. */
    private final class Picture extends DrawableWidget {

        private final boolean isBelow;

        private Picture(boolean isBelow) {
            super(0, 0, NeiEmiRecipe.this.width, NeiEmiRecipe.this.height, null);
            this.isBelow = isBelow;
        }

        @Override
        public void render(DrawContext draw, int mouseX, int mouseY, float delta) {
            GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
            GL11.glPushMatrix();
            GL11.glColor4f(1, 1, 1, 1);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            try {
                inScreen(mouseX, mouseY, screen -> {
                    this.draw();
                    return null;
                });
            } finally {
                GL11.glPopMatrix();
                GL11.glPopAttrib();
                GL11.glColor4f(1, 1, 1, 1);
            }
        }

        private void draw() {
            if (this.isBelow) {
                NeiEmiRecipe.this.page.update(NeiEmiRecipe.this.handler);
                NeiEmiRecipe.this.handler.drawBackground(NeiEmiRecipe.this.number);
            } else NeiEmiRecipe.this.handler.drawForeground(NeiEmiRecipe.this.number);
        }

        @Override
        public List<TooltipComponent> getTooltip(int mouseX, int mouseY) {
            if (this.isBelow) return Collections.emptyList();
            List<String> lines = inScreen(
                mouseX,
                mouseY,
                screen -> NeiEmiRecipe.this.handler.handleTooltip(screen, new ArrayList<>(), NeiEmiRecipe.this.number));
            return lines == null ? Collections.emptyList() : toComponents(lines);
        }

        @Override
        public boolean mouseClicked(int mouseX, int mouseY, int button) {
            if (this.isBelow) return false;
            // What it opens has to follow the screen of EMI, or there is no way back to it.
            return NeiEmiRecipe.this.handler.mouseClicked(getScreen(mouseX, mouseY), button, NeiEmiRecipe.this.number);
        }
    }

    private final class ItemSlot extends SlotWidget {

        private final PositionedStack item;

        private ItemSlot(PositionedStack item) {
            super(toIngredient(item), item.relx - 1, item.rely - 1);
            this.item = item;
            this.drawBack(false);
        }

        /** Chances and the like. */
        @Override
        public List<TooltipComponent> getTooltip(int mouseX, int mouseY) {
            List<TooltipComponent> all = new ArrayList<>(super.getTooltip(mouseX, mouseY));
            if (this.item.item == null) return all;
            List<String> lines = inScreen(
                mouseX,
                mouseY,
                screen -> NeiEmiRecipe.this.handler
                    .handleItemTooltip(screen, this.item.item, new ArrayList<>(), NeiEmiRecipe.this.number));
            if (lines != null) all.addAll(toComponents(lines));
            return all;
        }
    }
}
