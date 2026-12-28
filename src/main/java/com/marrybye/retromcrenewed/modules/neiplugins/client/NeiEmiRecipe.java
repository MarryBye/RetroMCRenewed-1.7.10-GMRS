package com.marrybye.retromcrenewed.modules.neiplugins.client;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.api.emi.recipe.BasicEmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.Bounds;
import com.marrybye.retromcrenewed.api.emi.widget.DrawableWidget;
import com.marrybye.retromcrenewed.api.emi.widget.SlotWidget;
import com.marrybye.retromcrenewed.api.emi.widget.TankWidget;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.lib.gui.GuiDraw;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.PositionedStack;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.Badge;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.GuiRecipe;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.IRecipeHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.StackInfo;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.TemplateRecipeHandler;

/** A recipe that its mod draws itself. Only the items are slots of EMI. */
final class NeiEmiRecipe extends BasicEmiRecipe {

    private static final int WIDTH = 166;
    private static final int MOST_WIDTH = 240;
    /** Of a page of Not Enough Items, which has one or two recipes. */
    private static final int PAGE_HEIGHT = 130;
    /** Higher ones than the window can be scrolled. */
    private static final int MOST_HEIGHT = 300;
    private static final int SLOT = 18;

    final NeiPage page;
    final IRecipeHandler handler;
    final int number;
    /** Some draw above their upper edge. Everything is moved down by this. */
    private final int top;
    private boolean isMeasured;
    private final List<PositionedStack> shown = new ArrayList<>();
    /** Those that the plugin gives as ingredients. */
    private final Set<PositionedStack> moreResults = Collections.newSetFromMap(new IdentityHashMap<>());
    /** Those that the plugin draws. */
    private final List<FluidPlace> fluids = new ArrayList<>();
    private final PositionedStack result;

    NeiEmiRecipe(EmiRecipeCategory category, ResourceLocation id, NeiPage page, IRecipeHandler handler, int number) {
        super(category, id, WIDTH, PAGE_HEIGHT / Math.max(1, Math.min(2, handler.recipiesPerPage())));
        this.page = page;
        this.handler = handler;
        this.number = number;
        if (page.info != null) this.height = Math.min(MOST_HEIGHT, Math.max(1, page.info.getHeight()));
        this.result = handler.getResultStack(number);
        List<PositionedStack> ingredients = notNull(handler.getIngredientStacks(number));
        List<PositionedStack> others = notNull(handler.getOtherStacks(number));
        int right = 0;
        for (PositionedStack stack : findMoreResults(this.result, ingredients)) this.moreResults.add(stack);
        for (PositionedStack stack : ingredients) {
            if (this.moreResults.contains(stack)) continue;
            // What is only needed, like the mould in a machine.
            if (getChance(stack) == 0) this.catalysts.add(toIngredient(stack));
            else this.inputs.add(toIngredient(stack));
            right = Math.max(right, stack.relx);
        }
        if (isThere(this.result)) this.outputs.addAll(toIngredient(this.result).getEmiStacks());
        // Most have the result itself among them.
        for (PositionedStack stack : this.moreResults)
            if (stack.relx != this.result.relx || stack.rely != this.result.rely) this.addOutput(stack);
        for (PositionedStack stack : others) {
            // Fuel is below the ingredients, more results are behind the arrow.
            // A page without a result has only these.
            if (stack.relx > right || this.result == null) this.addOutput(stack);
            else this.catalysts.add(toIngredient(stack));
        }
        for (FluidPlace fluid : FluidPlace.find(handler, number, right)) {
            if (fluid.isOutput) this.outputs.add(fluid.fluid);
            else this.inputs.add(fluid.fluid);
            if (fluid.place != null) this.fluids.add(fluid);
        }
        this.shown.addAll(ingredients);
        this.shown.addAll(others);
        List<PositionedStack> all = new ArrayList<>(this.shown);
        if (isThere(this.result)) all.add(this.result);
        this.top = getTop(all, page.info == null ? 0 : page.info.getYShift());
        for (PositionedStack stack : all) this.height = Math.max(this.height, stack.rely + SLOT + this.top);
    }

    /** Some plugins put all slots among the ingredients. Those that touch the slot of the result belong to it. */
    static Set<PositionedStack> findMoreResults(PositionedStack result, List<PositionedStack> ingredients) {
        Set<PositionedStack> found = Collections.newSetFromMap(new IdentityHashMap<>());
        if (result == null) return found;
        List<PositionedStack> known = new ArrayList<>(Collections.singletonList(result));
        for (int i = 0; i < known.size(); i++) for (PositionedStack stack : ingredients) {
            boolean isBeside = Math.abs(stack.relx - known.get(i).relx) <= SLOT
                && Math.abs(stack.rely - known.get(i).rely) <= SLOT;
            if (isBeside && stack.relx >= result.relx && found.add(stack)) known.add(stack);
        }
        return found;
    }

    /** @param shift what the plugin says itself */
    static int getTop(List<PositionedStack> stacks, int shift) {
        int top = Math.max(0, shift);
        // Those that are much further away are scrolled out of sight.
        for (PositionedStack stack : stacks) if (stack.rely > -SLOT * 3) top = Math.max(top, 1 - stack.rely);
        return top;
    }

    private void addOutput(PositionedStack stack) {
        for (EmiStack output : toIngredient(stack).getEmiStacks())
            this.outputs.add(getChance(stack) < 1 ? output.setChance(getChance(stack)) : output);
    }

    /** Between 0 and 1. */
    private static float getChance(PositionedStack stack) {
        List<Badge> badges = stack.getBadges();
        return badges == null || badges.isEmpty() ? 1 : badges.get(0).chance;
    }

    private static List<PositionedStack> notNull(List<PositionedStack> stacks) {
        return stacks == null ? Collections.emptyList()
            : stacks.stream()
                .filter(NeiEmiRecipe::isThere)
                .collect(Collectors.toList());
    }

    private static boolean isThere(PositionedStack stack) {
        if (stack instanceof PositionedStack.Tank tank) return !tank.fluids.isEmpty();
        return stack != null && stack.items != null
            && Arrays.stream(stack.items)
                .anyMatch(item -> item != null && item.getItem() != null);
    }

    static EmiIngredient toIngredient(PositionedStack stack) {
        List<EmiIngredient> kinds = new ArrayList<>();
        if (stack instanceof PositionedStack.Tank tank)
            for (FluidStack fluid : tank.fluids) kinds.add(EmiStack.of(fluid));
        for (ItemStack item : stack.items) {
            if (item == null || item.getItem() == null) continue;
            FluidStack fluid = StackInfo.getDisplayedFluid(item);
            if (fluid != null) kinds.add(EmiStack.of(fluid));
            // Without an amount it is only needed.
            else kinds.add(EmiStack.ofPotentialTag(item, Math.max(1, item.stackSize)));
        }
        return kinds.size() == 1 ? kinds.get(0) : EmiIngredient.of(kinds);
    }

    /** Tells recipes apart that were found several times. */
    String describe() {
        return this.inputs + " > " + this.outputs;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.add(new Picture(true));
        for (PositionedStack stack : this.shown) widgets.add(createSlot(stack));
        if (isThere(this.result)) widgets.add(this.createSlot(this.result))
            .recipeContext(this);
        for (FluidPlace fluid : this.fluids) widgets.add(new DrawnTank(fluid))
            .recipeContext(fluid.isOutput ? this : null);
        widgets.add(new Picture(false));
    }

    @Override
    public int getDisplayHeight() {
        this.measure();
        return this.height;
    }

    @Override
    public int getDisplayWidth() {
        this.measure();
        return this.width;
    }

    /** Plugins do not say how large their pictures are, so they are drawn once without being seen. */
    private void measure() {
        if (this.isMeasured || !Minecraft.getMinecraft()
            .func_152345_ab()) return;
        this.isMeasured = true;
        GuiDraw.lowest = 0;
        GuiDraw.widest = 0;
        GL11.glPushAttrib(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glColorMask(false, false, false, false);
        GL11.glDepthMask(false);
        try {
            new Picture(true).render(null, -1, -1, 0);
            new Picture(false).render(null, -1, -1, 0);
        } finally {
            GL11.glPopAttrib();
        }
        this.height = Math.max(this.height, Math.min(GuiDraw.lowest + this.top, MOST_HEIGHT));
        this.width = Math.max(this.width, Math.min(GuiDraw.widest, MOST_WIDTH));
    }

    private SlotWidget createSlot(PositionedStack stack) {
        if (!(stack instanceof PositionedStack.Tank tank)) return new ItemSlot(stack);
        EmiIngredient fluid = toIngredient(tank);
        return new TankWidget(
            fluid,
            tank.relx - 1,
            tank.rely - 1 + this.top,
            tank.width + 2,
            tank.height + 2,
            tank.getCapacity() > 0 ? tank.getCapacity() : Math.max(1, fluid.getAmount())).drawBack(false);
    }

    /** @param mouseX inside of the recipe */
    private GuiRecipe getScreen(int mouseX, int mouseY) {
        Point mouse = GuiDraw.getMousePosition();
        return new GuiRecipe(new Point(mouse.x - mouseX, mouse.y - mouseY + this.top));
    }

    /** Plugins expect that the screen which is open is the one of Not Enough Items. */
    private <T> T inScreen(int mouseX, int mouseY, Function<GuiRecipe, T> action) {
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
            GL11.glTranslatef(0, NeiEmiRecipe.this.top, 0);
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

        @Override
        public boolean mouseScrolled(int mouseX, int mouseY, int amount) {
            return !this.isBelow && NeiEmiRecipe.this.handler instanceof TemplateRecipeHandler template
                && template.mouseScrolled(getScreen(mouseX, mouseY), amount, NeiEmiRecipe.this.number);
        }
    }

    /** Its plugin draws it and says what is in it; a click opens the recipes of the fluid. */
    private final class DrawnTank extends TankWidget {

        private DrawnTank(FluidPlace fluid) {
            super(
                fluid.fluid,
                fluid.place.x - 1,
                fluid.place.y - 1 + NeiEmiRecipe.this.top,
                fluid.place.width + 2,
                fluid.place.height + 2,
                1);
            this.drawBack(false);
        }

        @Override
        public void drawStack(DrawContext draw, int mouseX, int mouseY, float delta) {}
    }

    /** Its place can change, because some plugins let their items be scrolled. */
    private final class ItemSlot extends SlotWidget {

        private final PositionedStack item;

        private ItemSlot(PositionedStack item) {
            super(toIngredient(item), item.relx - 1, item.rely - 1 + NeiEmiRecipe.this.top);
            this.item = item;
            this.drawBack(false);
        }

        @Override
        public Bounds getBounds() {
            return new Bounds(this.item.relx - 1, this.item.rely - 1 + NeiEmiRecipe.this.top, SLOT, SLOT);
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
