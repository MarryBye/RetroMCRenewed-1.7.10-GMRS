package com.marrybye.retromcrenewed.modules.emi.client.screen;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import net.minecraft.util.ResourceLocation;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.render.EmiTooltipComponents;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.util.Formatting;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.DrawableWidget;
import com.marrybye.retromcrenewed.api.emi.widget.SlotWidget;
import com.marrybye.retromcrenewed.api.emi.widget.TextWidget;
import com.marrybye.retromcrenewed.api.emi.widget.TextWidget.Alignment;
import com.marrybye.retromcrenewed.api.emi.widget.Widget;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.common.client.gui.Clip;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.EmiUtil;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.dev.EmiDev;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.dev.RecipeError;
import com.marrybye.retromcrenewed.modules.emi.client.screen.tooltip.EmiTooltip;
import com.marrybye.retromcrenewed.modules.emi.client.widget.RecipeBackground;

public class WidgetGroup implements WidgetHolder {

    /** The background is a little higher than the recipe. */
    private static final int SPARE = 3;
    private static final int SCROLL_STEP = 18;
    private static final int OUTSIDE = -1000;
    private static final int SCROLL_GROOVE = 0x40000000;
    private static final int SCROLL_HANDLE = 0xFF606060;

    public final EmiRecipe recipe;
    public final int x, y, width, height;
    public final List<Widget> widgets = Lists.newArrayList();
    /** What moves when a recipe is higher than the window; the background and the buttons beside it stay. */
    private final Set<Widget> moving = Collections.newSetFromMap(new IdentityHashMap<>());
    private int contentHeight;
    private int scroll;

    public WidgetGroup(EmiRecipe recipe, int x, int y, int width, int height) {
        this.recipe = recipe;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        if (recipe != null) {
            widgets.add(new RecipeBackground(-4, -4, width + 8, height + 8));
        }
    }

    public void error(Throwable e) {
        widgets.clear();
        moving.clear();
        contentHeight = scroll = 0;
        widgets.add(new RecipeBackground(-4, -4, width + 8, height + 8));
        widgets.add(
            new TextWidget(
                EmiPort.ordered(EmiPort.translatable("emi.error.recipe.render")),
                width / 2,
                height / 2 - 5,
                Formatting.RED.getColorValue(),
                true).horizontalAlign(Alignment.CENTER));
        widgets.add(
            new DrawableWidget(0, 0, width, height, (raw, mouseX, mouseY, delta) -> {}).tooltip(
                (i, j) -> EmiUtil.getStackTrace(e)
                    .stream()
                    .map(EmiPort::literal)
                    .map(EmiPort::ordered)
                    .map(TooltipComponent::of)
                    .collect(Collectors.toList())));
    }

    public void decorateDevMode() {
        EmiRecipeCategory category = recipe.getCategory();
        ResourceLocation cid = category == null ? null : category.getId();
        ResourceLocation id = recipe.getId();
        List<RecipeError> errors = Lists.newArrayList();
        if (id == null) {
            errors.add(
                new RecipeError(RecipeError.Severity.WARNING, EmiTooltip.splitTranslate("emi.dev.null_recipe_id")));
        } else if (EmiDev.duplicateRecipeIds.contains(id)) {
            List<TooltipComponent> tooltip = Lists.newArrayList();
            if (Objects.equals(id.getResourceDomain(), "minecraft") || Objects.equals(id.getResourceDomain(), "emi")) {
                tooltip.addAll(EmiTooltip.splitTranslate("emi.dev.duplicate_vanilla_recipe_id", id));
            } else {
                tooltip.addAll(EmiTooltip.splitTranslate("emi.dev.duplicate_recipe_id", id));
            }
            if (cid != null) {
                String suggestedPath = cid.getResourcePath() + "/"
                    + id.getResourceDomain()
                    + "/"
                    + id.getResourcePath();
                if (EmiApi.getRecipeManager()
                    .getRecipe(EmiPort.id(cid.getResourceDomain(), suggestedPath)) == null) {
                    tooltip.addAll(
                        EmiTooltip.splitTranslate("emi.dev.suggest_id", cid.getResourceDomain(), suggestedPath));
                } else {
                    tooltip.addAll(EmiTooltip.splitTranslate("emi.dev.synthetic_id"));
                }
            } else {
                tooltip.addAll(EmiTooltip.splitTranslate("emi.dev.synthetic_id"));
            }
            errors.add(new RecipeError(RecipeError.Severity.ERROR, tooltip));
        } else if (EmiDev.incorrectRecipeIds.contains(id)) {
            List<TooltipComponent> tooltip = Lists.newArrayList();
            tooltip.addAll(EmiTooltip.splitTranslate("emi.dev.synthetic_nag_explanation", id));
            tooltip.addAll(EmiTooltip.splitTranslate("emi.dev.synthetic_id"));
            errors.add(new RecipeError(RecipeError.Severity.ERROR, tooltip));
        }

        if (recipe.getInputs() == null || recipe.getOutputs() == null || recipe.getCatalysts() == null) {
            errors.add(
                new RecipeError(RecipeError.Severity.ERROR, EmiTooltip.splitTranslate("emi.dev.null_input_or_output")));
        } else {
            int nullStacks = 0;
            for (EmiIngredient stack : recipe.getInputs()) {
                if (stack == null) {
                    nullStacks++;
                }
            }
            for (EmiIngredient stack : recipe.getCatalysts()) {
                if (stack == null) {
                    nullStacks++;
                }
            }
            for (EmiStack stack : recipe.getOutputs()) {
                if (stack == null) {
                    nullStacks++;
                }
            }
            if (nullStacks > 0) {
                errors.add(
                    new RecipeError(
                        RecipeError.Severity.ERROR,
                        EmiTooltip.splitTranslate("emi.dev.null_input_or_output")));
            }

            if (!recipe.getOutputs()
                .isEmpty() && recipe.supportsRecipeTree()) {
                int recipeContexts = 0;
                for (Widget widget : widgets) {
                    if (widget instanceof SlotWidget sw) {
                        if (sw.getRecipe() != null) {
                            recipeContexts++;
                        }
                    }
                }
                if (recipeContexts == 0) {
                    errors.add(
                        new RecipeError(
                            RecipeError.Severity.WARNING,
                            EmiTooltip.splitTranslate("emi.dev.no_output_slots")));
                }
            }
        }

        if (!errors.isEmpty()) {
            List<TooltipComponent> tooltip = Lists.newArrayList();
            RecipeError.Severity severity = RecipeError.Severity.WARNING;
            for (RecipeError error : errors) {
                if (error.severity() == RecipeError.Severity.ERROR) {
                    severity = RecipeError.Severity.ERROR;
                }
                tooltip.add(switch (error.severity()) {
                    case ERROR -> EmiTooltipComponents
                        .of(EmiPort.translatable("emi.dev.severity.error", Formatting.RED));
                    case WARNING -> EmiTooltipComponents
                        .of(EmiPort.translatable("emi.dev.severity.warning", Formatting.YELLOW));
                });
                tooltip.addAll(error.tooltip());
            }
            int errorColor = switch (severity) {
                case ERROR -> 0xCCCC0000;
                case WARNING -> 0xCCCCCC00;
            };
            addDrawable(0, 0, width, height, (raw, mouseX, mouseY, delta) -> {
                EmiDrawContext draw = EmiDrawContext.wrap(raw);
                draw.fill(-2, -3, width, 2, errorColor);
                draw.fill(-2, height + 1, width + 4, 2, errorColor);
            });
            addText(EmiPort.literal("!", Formatting.BOLD), width, -2, 0xFF000000 | errorColor, true);
            addTooltip(tooltip, width - 2, -4, 8, 16);
        }
    }

    /** @return whether the widget at the mouse, given for the whole screen, wanted the wheel */
    public boolean scrollWidgets(int mouseX, int mouseY, double amount) {
        int turned = (int) Math.signum(amount);
        for (Widget widget : widgets) if (isOver(widget, mouseX - x(), mouseY - y())
            && widget.mouseScrolled(mouseX - x(), mouseY - y() + getScroll(widget), turned)) return true;
        return false;
    }

    /** Everything that was added up to now can be scrolled, if there is no room for it. */
    public void makeScrollable() {
        int bottom = 0;
        for (Widget widget : widgets) if (!(widget instanceof RecipeBackground)) bottom = Math.max(
            bottom,
            widget.getBounds()
                .bottom());
        if (bottom <= height + SPARE) return;
        contentHeight = bottom;
        for (Widget widget : widgets) if (!(widget instanceof RecipeBackground)) moving.add(widget);
    }

    public boolean isScrollable() {
        return contentHeight > 0;
    }

    /**
     * @param amount above 0 for up
     * @return false at the end, and if everything is visible
     */
    public boolean scroll(double amount) {
        if (!isScrollable()) return false;
        int before = scroll;
        scroll = Math.max(0, Math.min(contentHeight - height, scroll - (int) Math.round(amount * SCROLL_STEP)));
        return scroll != before;
    }

    /** How far this one is above its own place. */
    public int getScroll(Widget widget) {
        return moving.contains(widget) ? scroll : 0;
    }

    /** Whether a place, relative to this group, is on the visible part of a widget. */
    public boolean isOver(Widget widget, int mouseX, int mouseY) {
        if (moving.contains(widget) && (mouseY < 0 || mouseY >= height)) return false;
        return widget.getBounds()
            .contains(mouseX, mouseY + getScroll(widget));
    }

    public void render(EmiDrawContext context, int mouseX, int mouseY, float delta) {
        for (Widget widget : widgets) if (!moving.contains(widget)) widget.render(context.raw(), mouseX, mouseY, delta);
        if (!isScrollable()) return;
        // Nothing is under the mouse where it is cut off.
        int over = mouseY < 0 || mouseY >= height ? OUTSIDE : mouseY + scroll;
        drawScrolled(
            context,
            () -> {
                for (Widget widget : widgets)
                    if (moving.contains(widget)) widget.render(context.raw(), mouseX, over, delta);
            });
        int handle = Math.max(8, height * height / contentHeight);
        int top = (height - handle) * scroll / (contentHeight - height);
        context.fill(width + 1, 0, 2, height, SCROLL_GROOVE);
        context.fill(width + 1, top, 2, handle, SCROLL_HANDLE);
    }

    /** For what is drawn over the slots. */
    public void drawScrolled(EmiDrawContext context, Runnable drawing) {
        if (!isScrollable()) {
            drawing.run();
            return;
        }
        Clip.draw(x - 4, y - 1, width + 8, height + 2, () -> {
            context.push();
            context.translate(0, -scroll);
            EmiPort.applyModelViewMatrix();
            drawing.run();
            context.pop();
            EmiPort.applyModelViewMatrix();
        });
    }

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public <T extends Widget> T add(T widget) {
        widgets.add(widget);
        return widget;
    }
}
