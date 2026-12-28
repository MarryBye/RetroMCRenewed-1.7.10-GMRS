package com.marrybye.retromcrenewed.bridges.mods.client.thaumcraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.api.emi.render.EmiTooltipComponents;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.serializer.EmiStackSerializer;
import com.marrybye.retromcrenewed.common.compat.Reading;
import com.marrybye.retromcrenewed.modules.emi.client.EmiRenderHelper;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;

/** An aspect, so that players can ask for it like for an item: what it is made of, what has it, what needs it. */
final class AspectStack extends EmiStack {

    static final String MOD = "thaumcraft";
    private static final int SIZE = 16;

    private final Object aspect;
    private final String tag;

    AspectStack(Object aspect, long amount) {
        this.aspect = aspect;
        this.tag = Reading.call(aspect, "getTag");
        this.amount = amount;
    }

    Object getAspect() {
        return this.aspect;
    }

    String getTag() {
        return this.tag;
    }

    @Override
    public EmiStack copy() {
        AspectStack copy = new AspectStack(this.aspect, this.amount);
        copy.chance = this.chance;
        copy.comparison = this.comparison;
        return copy;
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    public NBTTagCompound getNbt() {
        return null;
    }

    @Override
    public Object getKey() {
        return this.aspect;
    }

    @Override
    public ResourceLocation getId() {
        return new ResourceLocation(MOD, this.tag);
    }

    @Override
    public int getSubtype() {
        return 0;
    }

    @Override
    public void render(DrawContext raw, int x, int y, float delta, int flags) {
        if ((flags & RENDER_ICON) != 0) draw(this.aspect, x, y, SIZE);
        if ((flags & RENDER_AMOUNT) != 0 && this.amount > 1)
            EmiRenderHelper.renderAmount(EmiDrawContext.wrap(raw), x, y, Text.literal("" + this.amount));
    }

    static void draw(Object aspect, int x, int y, int size) {
        int color = Reading.<Integer>call(aspect, "getColor");
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(Reading.call(aspect, "getImage"));
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.004F);
        GL11.glColor4f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, 1);
        Gui.func_152125_a(x, y, 0, 0, 1, 1, size, size, 1, 1);
        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }

    @Override
    public List<Text> getTooltipText() {
        List<Text> lines = new ArrayList<>();
        lines.add(this.getName());
        lines.add(Text.literal(Reading.call(this.aspect, "getLocalizedDescription")));
        return lines;
    }

    @Override
    public List<TooltipComponent> getTooltip() {
        List<TooltipComponent> lines = new ArrayList<>();
        for (Text line : this.getTooltipText()) lines.add(EmiTooltipComponents.of(line));
        List<AspectStack> parts = this.getParts();
        if (parts.isEmpty()) lines.add(TooltipComponent.of(Text.translatable("emi.retromcrenewed.aspect.primal")));
        else lines.add(new AspectRow(parts));
        if (this.amount > 1) lines.add(EmiTooltipComponents.getAmount(this));
        EmiTooltipComponents.appendModName(lines, "Thaumcraft");
        lines.addAll(super.getTooltip());
        return lines;
    }

    /** The two it is made of, or nothing for the six primal ones. */
    List<AspectStack> getParts() {
        Object[] parts = Reading.call(this.aspect, "getComponents");
        if (parts == null || parts.length < 2) return Collections.emptyList();
        List<AspectStack> stacks = new ArrayList<>();
        for (Object part : parts) stacks.add(new AspectStack(part, 1));
        return stacks;
    }

    @Override
    public Text getName() {
        String name = Reading.call(this.aspect, "getName");
        return Text.literal(name == null ? StatCollector.translateToLocal(this.tag) : name);
    }

    /** For favourites. */
    static final class Serializer implements EmiStackSerializer<AspectStack> {

        @Override
        public String getType() {
            return "aspect";
        }

        @Override
        public EmiStack create(ResourceLocation id, NBTTagCompound nbt, long amount, int subtype) {
            Object aspect = Reading.callStatic(Magic.ASPECT, "getAspect", id.getResourcePath());
            return aspect == null ? EmiStack.EMPTY : new AspectStack(aspect, amount);
        }
    }
}
