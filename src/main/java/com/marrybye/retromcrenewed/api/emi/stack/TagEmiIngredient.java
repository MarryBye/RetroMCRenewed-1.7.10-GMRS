package com.marrybye.retromcrenewed.api.emi.stack;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.render.EmiRender;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.registry.tag.TagKey;
import com.marrybye.retromcrenewed.api.emi.shim.util.Formatting;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.EmiRenderHelper;
import com.marrybye.retromcrenewed.modules.emi.client.EmiUtil;
import com.marrybye.retromcrenewed.modules.emi.client.config.EmiConfig;
import com.marrybye.retromcrenewed.modules.emi.client.registry.EmiTags;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiTagKey;
import com.marrybye.retromcrenewed.modules.emi.client.screen.tooltip.EmiTextTooltipWrapper;
import com.marrybye.retromcrenewed.modules.emi.client.screen.tooltip.RemainderTooltipComponent;
import com.marrybye.retromcrenewed.modules.emi.client.screen.tooltip.TagTooltipComponent;

public class TagEmiIngredient implements EmiIngredient {

    private final ResourceLocation id;
    private List<EmiStack> stacks;
    public final TagKey<?> key;
    private final EmiTagKey<?> tagKey;
    private long amount;
    private float chance = 1;

    public TagEmiIngredient(TagKey<?> key, long amount) {
        this(EmiTagKey.of(key), amount);
    }

    public TagEmiIngredient(TagKey<?> key, List<EmiStack> stacks, long amount) {
        this(EmiTagKey.of(key), stacks, amount);
    }

    public TagEmiIngredient(EmiTagKey<?> key, long amount) {
        this(key, EmiTags.getValues(key), amount);
    }

    private TagEmiIngredient(EmiTagKey<?> key, List<EmiStack> stacks, long amount) {
        this.id = key.id();
        this.key = key.raw();
        this.tagKey = key;
        this.stacks = stacks;
        this.amount = amount;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof TagEmiIngredient tag && tag.key.equals(this.key);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public EmiIngredient copy() {
        EmiIngredient stack = new TagEmiIngredient(tagKey, amount);
        stack.setChance(chance);
        return stack;
    }

    @Override
    public List<EmiStack> getEmiStacks() {
        return stacks;
    }

    @Override
    public long getAmount() {
        return amount;
    }

    @Override
    public EmiIngredient setAmount(long amount) {
        this.amount = amount;
        return this;
    }

    @Override
    public float getChance() {
        return chance;
    }

    @Override
    public EmiIngredient setChance(float chance) {
        this.chance = chance;
        return this;
    }

    @Override
    public void render(DrawContext draw, int x, int y, float delta, int flags) {
        EmiDrawContext context = EmiDrawContext.wrap(draw);
        Minecraft client = Minecraft.getMinecraft();

        if ((flags & RENDER_ICON) != 0) {
            if (stacks.size() > 0) {
                stacks.get(0)
                    .render(context.raw(), x, y, delta, -1 ^ RENDER_AMOUNT);
            }
        }
        if ((flags & RENDER_AMOUNT) != 0 && !tagKey.raw()
            .isOf(EmiPort.getFluidRegistry())) {
            String count = "";
            if (amount != 1) {
                count += amount;
            }
            EmiRenderHelper.renderAmount(context, x, y, EmiPort.literal(count));
        }
        if ((flags & RENDER_INGREDIENT) != 0) {
            EmiRender.renderTagIcon(this, context.raw(), x, y);
        }
        if ((flags & RENDER_REMAINDER) != 0) {
            EmiRender.renderRemainderIcon(this, context.raw(), x, y);
        }
    }

    @Override
    public List<TooltipComponent> getTooltip() {
        List<TooltipComponent> list = Lists.newArrayList();
        list.add(new EmiTextTooltipWrapper(this, EmiPort.ordered(tagKey.getTagName())));
        if (EmiUtil.showAdvancedTooltips()) {
            list.add(TooltipComponent.of(EmiPort.ordered(EmiPort.literal("#" + id, Formatting.DARK_GRAY))));
        }
        if (EmiConfig.appendModId) {
            String mod = EmiUtil.getModName(id.getResourceDomain());
            list.add(TooltipComponent.of(EmiPort.ordered(EmiPort.literal(mod, Formatting.BLUE, Formatting.ITALIC))));
        }
        list.add(new TagTooltipComponent(stacks));
        for (EmiStack stack : stacks) {
            if (!stack.getRemainder()
                .isEmpty()) {
                list.add(new RemainderTooltipComponent(this));
                break;
            }
        }
        return list;
    }
}
