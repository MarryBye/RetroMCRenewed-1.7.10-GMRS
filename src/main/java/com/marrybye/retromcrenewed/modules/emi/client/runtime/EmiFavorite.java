package com.marrybye.retromcrenewed.modules.emi.client.runtime;

import java.util.List;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.render.EmiTooltipComponents;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.client.render.VertexConsumerProvider;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.shim.util.Formatting;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.FluidEmiStack;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.EmiRenderHelper;
import com.marrybye.retromcrenewed.modules.emi.client.config.EmiConfig;
import com.marrybye.retromcrenewed.modules.emi.client.config.HelpLevel;
import com.marrybye.retromcrenewed.modules.emi.client.registry.EmiRecipeFiller;
import com.marrybye.retromcrenewed.modules.emi.client.screen.MicroTextRenderer;
import com.marrybye.retromcrenewed.modules.emi.client.screen.StackBatcher.Batchable;
import com.marrybye.retromcrenewed.modules.emi.client.screen.tooltip.RecipeTooltipComponent;

public class EmiFavorite implements EmiIngredient, Batchable {

    protected final EmiIngredient stack;
    protected final EmiRecipe recipe;

    public EmiFavorite(EmiIngredient stack, EmiRecipe recipe) {
        this.stack = stack;
        this.recipe = recipe;
    }

    public EmiIngredient getStack() {
        return stack;
    }

    @Override
    public EmiIngredient copy() {
        return new EmiFavorite(stack, recipe);
    }

    @Override
    public long getAmount() {
        return stack.getAmount();
    }

    @Override
    public EmiIngredient setAmount(long amount) {
        return this;
    }

    @Override
    public float getChance() {
        return 1;
    }

    @Override
    public EmiIngredient setChance(float chance) {
        return this;
    }

    public EmiRecipe getRecipe() {
        return recipe;
    }

    @Override
    public List<EmiStack> getEmiStacks() {
        return stack.getEmiStacks();
    }

    @Override
    public void render(DrawContext raw, int x, int y, float delta, int flags) {
        EmiDrawContext context = EmiDrawContext.wrap(raw);
        if (recipe != null) {
            flags |= EmiIngredient.RENDER_AMOUNT;
        }
        stack.render(context.raw(), x, y, delta, flags);
        if ((flags & EmiIngredient.RENDER_INGREDIENT) > 0 && recipe != null) {
            EmiRenderHelper.renderRecipeFavorite(stack, context, x, y);
        }
    }

    @Override
    public List<TooltipComponent> getTooltip() {
        List<TooltipComponent> list = Lists.newArrayList();
        list.addAll(stack.getTooltip());
        if (recipe != null) {
            list.add(new RecipeTooltipComponent(recipe, true));
        }
        return list;
    }

    public boolean strictEquals(EmiIngredient other) {
        List<EmiStack> as = this.getEmiStacks();
        List<EmiStack> bs = other.getEmiStacks();
        if (as.size() != bs.size()) {
            return false;
        }
        for (int i = 0; i < as.size(); i++) {
            if (!as.get(i)
                .isEqual(bs.get(i), EmiPort.compareStrict())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof EmiIngredient ingredient && EmiIngredient.areEqual(this, ingredient);
    }

    @Override
    public boolean isSideLit() {
        return stack instanceof Batchable b && b.isSideLit();
    }

    @Override
    public boolean isUnbatchable() {
        return !(stack instanceof Batchable b) || b.isUnbatchable();
    }

    @Override
    public void setUnbatchable() {
        if (stack instanceof Batchable b) {
            b.setUnbatchable();
        }
    }

    @Override
    public void renderForBatch(VertexConsumerProvider vcp, DrawContext raw, int x, int y, int z, float delta) {
        if (stack instanceof Batchable b) {
            b.renderForBatch(vcp, raw, x, y, z, delta);
        }
    }

    public static class Craftable extends EmiFavorite {

        public Craftable(EmiRecipe recipe) {
            super(
                recipe.getOutputs()
                    .isEmpty() ? EmiStack.EMPTY
                        : recipe.getOutputs()
                            .get(0),
                recipe);
        }

        @Override
        public void render(DrawContext raw, int x, int y, float delta, int flags) {
            super.render(raw, x, y, delta, flags & (~EmiIngredient.RENDER_INGREDIENT));
        }
    }

    public static class Synthetic extends EmiFavorite {

        public final long batches;
        public final long amount;
        public final int state;
        public final long total;

        public Synthetic(EmiRecipe recipe, long batches, long amount, long total, int state) {
            super(
                recipe.getOutputs()
                    .get(0),
                recipe);
            this.batches = batches;
            this.amount = amount;
            this.total = total;
            this.state = state;
        }

        public Synthetic(EmiIngredient ingredient, long needed, long total) {
            super(ingredient, null);
            this.batches = needed;
            this.amount = needed;
            this.total = total;
            this.state = -1;
        }

        @Override
        public void render(DrawContext raw, int x, int y, float delta, int flags) {
            EmiDrawContext context = EmiDrawContext.wrap(raw);
            int color = 0x915900; // Orange
            if (state == 1) {
                color = 0x790091; // Magenta
            } else if (state == 2) {
                color = 0x00918e; // Blue
            } else if (state == -1) {
                color = 0x911300; // Red
            }
            // context.fill(x - 1, y - 1, 18, 18, 0x44000000 | color);
            stack.render(context.raw(), x, y, delta, flags & (~EmiIngredient.RENDER_AMOUNT));
            MicroTextRenderer.render(
                context,
                amount,
                stack.getEmiStacks()
                    .get(0) instanceof FluidEmiStack,
                18,
                x + 17,
                y + 17,
                color);
        }

        @Override
        public List<TooltipComponent> getTooltip() {
            List<TooltipComponent> list = Lists.newArrayList();
            list.addAll(super.getTooltip());

            long diff = total - amount;
            list.add(
                EmiTooltipComponents.of(
                    EmiPort.translatable("tooltip.emi.synfav.remaining", EmiRenderHelper.getAmountText(stack, amount))
                        .formatted(Formatting.GRAY)));
            list.add(
                EmiTooltipComponents.of(
                    EmiPort
                        .translatable(
                            "tooltip.emi.synfav.obtained",
                            EmiRenderHelper.getAmountText(stack, diff),
                            EmiRenderHelper.getAmountText(stack, total))
                        .formatted(Formatting.GRAY)));
            if (batches != amount) {
                list.add(
                    EmiTooltipComponents.of(
                        EmiPort.translatable("tooltip.emi.synfav.batches_remaining", batches)
                            .formatted(Formatting.GRAY)));
            }

            if (state == -1) {
                return list;
            }

            Text craftKey = null;

            if (EmiConfig.helpLevel.has(HelpLevel.NORMAL)
                && EmiRecipeFiller.getFirstValidHandler(recipe, EmiApi.getHandledScreen()) != null) {
                if (EmiConfig.craftAllToInventory.isBound()) {
                    craftKey = EmiConfig.craftAllToInventory.getBindText();
                } else if (EmiConfig.craftAll.isBound()) {
                    craftKey = EmiConfig.craftAll.getBindText();
                }
            }
            if (state == 0) {
                list.add(
                    TooltipComponent.of(
                        EmiPort.translatable("tooltip.emi.synfav.uncraftable")
                            .asOrderedText()));
            } else if (state == 1) {
                list.add(
                    TooltipComponent.of(
                        EmiPort.translatable("tooltip.emi.synfav.partially_craftable")
                            .asOrderedText()));
                if (craftKey != null) {
                    list.add(
                        TooltipComponent.of(
                            EmiPort.translatable("tooltip.emi.synfav.craft_some", craftKey)
                                .asOrderedText()));
                }
            } else if (state == 2) {
                list.add(
                    TooltipComponent.of(
                        EmiPort.translatable("tooltip.emi.synfav.fully_craftable", batches)
                            .asOrderedText()));
                if (craftKey != null) {
                    list.add(
                        TooltipComponent.of(
                            EmiPort.translatable("tooltip.emi.synfav.craft_all", craftKey, batches)
                                .asOrderedText()));
                }
            }
            return list;
        }

        @Override
        public boolean isUnbatchable() {
            return true;
        }
    }
}
