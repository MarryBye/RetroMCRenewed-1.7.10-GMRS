package com.marrybye.retromcrenewed.api.emi.recipe;

import java.util.Comparator;
import java.util.List;

import net.minecraft.util.ResourceLocation;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.render.EmiRenderable;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.client.renderer.GlStateManager;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.shim.util.Formatting;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.EmiUtil;
import com.marrybye.retromcrenewed.modules.emi.client.config.EmiConfig;
import com.marrybye.retromcrenewed.modules.emi.client.data.EmiRecipeCategoryProperties;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;

public class EmiRecipeCategory implements EmiRenderable {

    public ResourceLocation id;
    public EmiRenderable icon, simplified;
    public Comparator<EmiRecipe> sorter;

    /**
     * A constructor to use only a single renderable for both the icon and simplified icon.
     * It is generally recommended that simplified icons be unique and follow the style of vanilla icons.
     * <p>
     * {@link EmiStack} instances can be passed as {@link EmiRenderable}
     */
    public EmiRecipeCategory(ResourceLocation id, EmiRenderable icon) {
        this(id, icon, icon);
    }

    /**
     * {@link EmiStack} instances can be passed as {@link EmiRenderable}
     */
    public EmiRecipeCategory(ResourceLocation id, EmiRenderable icon, EmiRenderable simplified) {
        this(id, icon, simplified, EmiRecipeSorting.none());
    }

    /**
     * {@link EmiStack} instances can be passed as {@link EmiRenderable}
     */
    public EmiRecipeCategory(ResourceLocation id, EmiRenderable icon, EmiRenderable simplified,
        Comparator<EmiRecipe> sorter) {
        this.id = id;
        this.icon = icon;
        this.simplified = simplified;
        this.sorter = sorter;
    }

    public Text getName() {
        return EmiPort.translatable(EmiUtil.translateId("emi.category.", getId()));
    }

    public ResourceLocation getId() {
        return id;
    }

    @Override
    public void render(DrawContext draw, int x, int y, float delta) {
        EmiDrawContext context = EmiDrawContext.wrap(draw);
        context.push();
        GlStateManager.enableAlpha();
        EmiRecipeCategoryProperties.getIcon(this)
            .render(draw, x, y, delta);
        GlStateManager.disableAlpha();
        context.pop();
    }

    public void renderSimplified(DrawContext draw, int x, int y, float delta) {
        EmiDrawContext context = EmiDrawContext.wrap(draw);
        context.push();
        GlStateManager.enableAlpha();
        EmiRecipeCategoryProperties.getSimplifiedIcon(this)
            .render(draw, x, y, delta);
        GlStateManager.disableAlpha();
        context.pop();
    }

    public List<TooltipComponent> getTooltip() {
        List<TooltipComponent> list = Lists.newArrayList();
        list.add(TooltipComponent.of(EmiPort.ordered(getName())));
        if (EmiUtil.showAdvancedTooltips()) {
            list.add(TooltipComponent.of(EmiPort.ordered(EmiPort.literal(id.toString(), Formatting.DARK_GRAY))));
        }
        if (EmiConfig.appendModId) {
            list.add(
                TooltipComponent.of(
                    EmiPort.ordered(
                        EmiPort.literal(
                            EmiUtil.getModName(getId().getResourceDomain()),
                            Formatting.BLUE,
                            Formatting.ITALIC))));
        }
        return list;
    }

    public Comparator<EmiRecipe> getSort() {
        return sorter;
    }
}
