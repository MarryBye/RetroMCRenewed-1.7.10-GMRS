package com.marrybye.retromcrenewed.api.emi.shim.client.gui;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.HoveredTooltipPositioner;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipBackgroundRenderer;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipPositioner;
import com.marrybye.retromcrenewed.api.emi.shim.client.renderer.GlStateManager;
import com.marrybye.retromcrenewed.api.emi.shim.client.util.math.MatrixStack;
import com.marrybye.retromcrenewed.api.emi.shim.client.util.math.Vec2i;
import com.marrybye.retromcrenewed.api.emi.shim.item.ItemStacks;
import com.marrybye.retromcrenewed.api.emi.shim.render.RenderSystem;
import com.marrybye.retromcrenewed.api.emi.shim.text.OrderedText;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.shim.util.math.ColorHelper;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.RetroEMI;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;

public class DrawContext extends Gui {

    private final Minecraft client;
    private final MatrixStack matrices;
    public static final DrawContext INSTANCE = new DrawContext(Minecraft.getMinecraft(), MatrixStack.INSTANCE);
    private ItemStack tooltipStack = ItemStacks.EMPTY;

    public DrawContext(Minecraft client, MatrixStack matrices) {
        this.client = client;
        this.matrices = matrices;
    }

    public MatrixStack getMatrices() {
        return matrices;
    }

    public int getScaledWindowWidth() {
        return client.displayWidth / EmiPort.getGuiScale(client);
    }

    public int getScaledWindowHeight() {
        return client.displayHeight / EmiPort.getGuiScale(client);
    }

    public void enableScissor(int x1, int y1, int x2, int y2) {
        ScaledResolution scaledResolution = new ScaledResolution(client, client.displayWidth, client.displayHeight);
        int scale = scaledResolution.getScaleFactor();
        int x = Math.min(x1, x2) * scale;
        int y = client.displayHeight - Math.max(y1, y2) * scale;
        int width = Math.abs(x2 - x1) * scale;
        int height = Math.abs(y2 - y1) * scale;
        RenderSystem.enableScissor(x, y, width, height);
    }

    public void disableScissor() {
        RenderSystem.disableScissor();
    }

    public void setShaderColor(float red, float green, float blue, float alpha) {
        RenderSystem.setShaderColor(red, green, blue, alpha);
    }

    public void fill(int x1, int y1, int x2, int y2, int color) {
        this.fill(x1, y1, x2, y2, 0, color);
    }

    public void fill(int x1, int y1, int x2, int y2, int z, int color) {
        int i;

        if (x1 < x2) {
            i = x1;
            x1 = x2;
            x2 = i;
        }

        if (y1 < y2) {
            i = y1;
            y1 = y2;
            y2 = i;
        }

        float r = (float) (color >> 24 & 255) / 255.0F;
        float g = (float) (color >> 16 & 255) / 255.0F;
        float b = (float) (color >> 8 & 255) / 255.0F;
        float a = (float) (color & 255) / 255.0F;
        Tessellator bufferBuilder = Tessellator.instance;
        RenderSystem.enableBlend();
        GlStateManager.disableTexture2D();
        RenderSystem.defaultBlendFunc();
        this.setShaderColor(g, b, a, r);
        bufferBuilder.startDrawingQuads();
        bufferBuilder.addVertex(x1, y2, z);
        bufferBuilder.addVertex(x2, y2, z);
        bufferBuilder.addVertex(x2, y1, z);
        bufferBuilder.addVertex(x1, y1, z);
        EmiPort.draw(bufferBuilder);
        GlStateManager.enableTexture2D();
        RenderSystem.disableBlend();
    }

    public void fillGradient(int startX, int startY, int endX, int endY, int colorStart, int colorEnd) {
        this.fillGradient(startX, startY, endX, endY, 0, colorStart, colorEnd);
    }

    public void fillGradient(int startX, int startY, int endX, int endY, int z, int colorStart, int colorEnd) {
        float rs = (float) (colorStart >> 24 & 255) / 255.0F;
        float gs = (float) (colorStart >> 16 & 255) / 255.0F;
        float bs = (float) (colorStart >> 8 & 255) / 255.0F;
        float as = (float) (colorStart & 255) / 255.0F;
        float re = (float) (colorEnd >> 24 & 255) / 255.0F;
        float ge = (float) (colorEnd >> 16 & 255) / 255.0F;
        float be = (float) (colorEnd >> 8 & 255) / 255.0F;
        float ae = (float) (colorEnd & 255) / 255.0F;
        GlStateManager.disableTexture2D();
        RenderSystem.enableBlend();
        GlStateManager.disableAlpha();
        RenderSystem.defaultBlendFunc();
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        Tessellator bufferBuilder = Tessellator.instance;
        bufferBuilder.startDrawingQuads();
        bufferBuilder.setColorRGBA_F(gs, bs, as, rs);
        bufferBuilder.addVertex(endX, startY, z);
        bufferBuilder.addVertex(startX, startY, z);
        bufferBuilder.setColorRGBA_F(ge, be, ae, re);
        bufferBuilder.addVertex(startX, endY, z);
        bufferBuilder.addVertex(endX, endY, z);
        EmiPort.draw(bufferBuilder);
        GlStateManager.shadeModel(GL11.GL_FLAT);
        RenderSystem.disableBlend();
        GlStateManager.enableAlpha();
        EmiPort.setPositionTexShader();
    }

    public void drawCenteredTextWithShadow(FontRenderer textRenderer, String text, int centerX, int y, int color) {
        this.drawTextWithShadow(textRenderer, text, centerX - textRenderer.getStringWidth(text) / 2, y, color);
    }

    public void drawCenteredTextWithShadow(FontRenderer textRenderer, Text text, int centerX, int y, int color) {
        OrderedText orderedText = text.asOrderedText();
        this.drawTextWithShadow(
            textRenderer,
            orderedText,
            centerX - textRenderer.getStringWidth(orderedText.asString()) / 2,
            y,
            color);
    }

    public void drawCenteredTextWithShadow(FontRenderer textRenderer, OrderedText text, int centerX, int y, int color) {
        this.drawTextWithShadow(
            textRenderer,
            text,
            centerX - textRenderer.getStringWidth(text.asString()) / 2,
            y,
            color);
    }

    public int drawTextWithShadow(FontRenderer textRenderer, String text, int x, int y, int color) {
        return this.drawText(textRenderer, text, x, y, color, true);
    }

    public int drawText(FontRenderer textRenderer, String text, int x, int y, int color, boolean shadow) {
        if (text == null) {
            return 0;
        } else {
            int i = textRenderer.drawString(text, x, y, color, shadow);
            return i;
        }
    }

    public int drawTextWithShadow(FontRenderer textRenderer, OrderedText text, int x, int y, int color) {
        return this.drawText(textRenderer, text, x, y, color, true);
    }

    public int drawText(FontRenderer textRenderer, OrderedText text, int x, int y, int color, boolean shadow) {
        int i = textRenderer.drawString(text.asString(), x, y, color, shadow);
        return i;
    }

    public int drawTextWithShadow(FontRenderer textRenderer, Text text, int x, int y, int color) {
        return this.drawText(textRenderer, text, x, y, color, true);
    }

    public int drawText(FontRenderer textRenderer, Text text, int x, int y, int color, boolean shadow) {
        return this.drawText(textRenderer, text.asOrderedText(), x, y, color, shadow);
    }

    public void drawTextWrapped(FontRenderer textRenderer, String text, int x, int y, int width, int color) {
        this.drawText(textRenderer, textRenderer.trimStringToWidth(text, width), x, y, color, false);
        Objects.requireNonNull(textRenderer);
    }

    public int drawTextWithBackground(FontRenderer textRenderer, Text text, int x, int y, int width, int color) {
        int i = (int) this.client.gameSettings.chatOpacity;
        if (i != 0) {
            int j = 2;
            int var10001 = x - j;
            int var10002 = y - j;
            int var10003 = x + width + j;
            Objects.requireNonNull(textRenderer);
            this.fill(var10001, var10002, var10003, y + 9 + j, ColorHelper.Argb.mixColor(i, color));
        }

        return this.drawText(textRenderer, text, x, y, color, true);
    }

    public void drawGuiTexture(ResourceLocation texture, int x, int y, int width, int height) {
        this.drawGuiTexture(texture, x, y, 0, width, height);
    }

    public void drawGuiTexture(ResourceLocation texture, int x, int y, int z, int width, int height) {
        this.drawSprite(texture, x, y, z, width, height);
    }

    public void drawGuiTexture(ResourceLocation texture, int i, int j, int k, int l, int x, int y, int width,
        int height) {
        this.drawGuiTexture(texture, i, j, k, l, x, y, 0, width, height);
    }

    public void drawGuiTexture(ResourceLocation texture, int i, int j, int k, int l, int x, int y, int z, int width,
        int height) {
        this.drawSprite(texture, i, j, k, l, x, y, z, width, height);
    }

    private void drawSprite(ResourceLocation sprite, int u1, int v1, int u2, int v2, int x, int y, int z, int width,
        int height) {
        if (width != 0 && height != 0) {
            float scale = 1.0f / 256.0f;
            this.drawTexturedQuad(
                sprite,
                x,
                x + width,
                y,
                y + height,
                z,
                u1 * scale,
                (u1 + u2) * scale,
                v1 * scale,
                (v1 + v2) * scale);
        }
    }

    private void drawSprite(ResourceLocation sprite, int x, int y, int z, int width, int height) {
        if (width != 0 && height != 0) {
            float scale = 1.0f / 256.0f;
            this.drawTexturedQuad(
                sprite,
                x,
                x + width,
                y,
                y + height,
                z,
                0 * scale,
                width * scale,
                0 * scale,
                height * scale);
        }
    }

    public void drawTexture(ResourceLocation texture, int x, int y, int u, int v, int width, int height) {
        this.drawTexture(texture, x, y, 0, (float) u, (float) v, width, height, 256, 256);
    }

    public void drawTexture(ResourceLocation texture, int x, int y, int z, float u, float v, int width, int height,
        int textureWidth, int textureHeight) {
        this.drawTexture(texture, x, x + width, y, y + height, z, width, height, u, v, textureWidth, textureHeight);
    }

    public void drawTexture(ResourceLocation texture, int x, int y, int width, int height, float u, float v,
        int regionWidth, int regionHeight, int textureWidth, int textureHeight) {
        this.drawTexture(
            texture,
            x,
            x + width,
            y,
            y + height,
            0,
            regionWidth,
            regionHeight,
            u,
            v,
            textureWidth,
            textureHeight);
    }

    public void drawTexture(ResourceLocation texture, int x, int y, float u, float v, int width, int height,
        int textureWidth, int textureHeight) {
        this.drawTexture(texture, x, y, width, height, u, v, width, height, textureWidth, textureHeight);
    }

    void drawTexture(ResourceLocation texture, int x1, int x2, int y1, int y2, int z, int regionWidth, int regionHeight,
        float u, float v, int textureWidth, int textureHeight) {
        this.drawTexturedQuad(
            texture,
            x1,
            x2,
            y1,
            y2,
            z,
            (u + 0.0F) / (float) textureWidth,
            (u + (float) regionWidth) / (float) textureWidth,
            (v + 0.0F) / (float) textureHeight,
            (v + (float) regionHeight) / (float) textureHeight);
    }

    void drawTexturedQuad(ResourceLocation texture, int x1, int x2, int y1, int y2, int z, float u1, float u2, float v1,
        float v2) {
        RenderSystem.setShaderTexture(0, texture);
        EmiPort.setPositionTexShader();
        Tessellator bufferBuilder = Tessellator.instance;
        bufferBuilder.startDrawingQuads();
        bufferBuilder.addVertexWithUV(x1, y2, z, u1, v2);
        bufferBuilder.addVertexWithUV(x2, y2, z, u2, v2);
        bufferBuilder.addVertexWithUV(x2, y1, z, u2, v1);
        bufferBuilder.addVertexWithUV(x1, y1, z, u1, v1);
        EmiPort.draw(bufferBuilder);
    }

    void drawTexturedQuad(ResourceLocation texture, int x1, int x2, int y1, int y2, int z, float u1, float u2, float v1,
        float v2, float red, float green, float blue, float alpha) {
        RenderSystem.setShaderTexture(0, texture);
        EmiPort.setPositionTexShader();
        RenderSystem.enableBlend();
        this.setShaderColor(red, green, blue, alpha);
        Tessellator bufferBuilder = Tessellator.instance;
        bufferBuilder.startDrawingQuads();
        bufferBuilder.addVertexWithUV(x1, y2, z, u1, v2);
        bufferBuilder.addVertexWithUV(x2, y2, z, u2, v2);
        bufferBuilder.addVertexWithUV(x2, y1, z, u2, v1);
        bufferBuilder.addVertexWithUV(x1, y1, z, u1, v1);
        EmiPort.draw(bufferBuilder);
        RenderSystem.disableBlend();
        this.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public void drawItem(ItemStack stack, int x, int y) {
        if (stack == null) return;
        RetroEMI.instance.itemRenderer
            .renderItemAndEffectIntoGUI(client.fontRenderer, client.getTextureManager(), stack, x, y);
        RenderSystem.defaultBlendFunc();
    }

    public void drawItemInSlot(FontRenderer fontRenderer, ItemStack stack, int x, int y) {
        int count = stack.stackSize;
        stack.stackSize = 1;
        RetroEMI.instance.itemRenderer
            .renderItemOverlayIntoGUI(fontRenderer, client.getTextureManager(), stack, x, y, "");
        stack.stackSize = count;
    }

    public void drawTooltip(FontRenderer textRenderer, Text text, int x, int y) {
        this.drawOrderedTooltip(textRenderer, Immutable.listOf(text.asOrderedText()), x, y);
    }

    public void drawTooltip(FontRenderer textRenderer, List<Text> text, int x, int y) {
        this.drawOrderedTooltip(textRenderer, Lists.transform(text, Text::asOrderedText), x, y);
    }

    public void drawOrderedTooltip(FontRenderer textRenderer, List<? extends OrderedText> text, int x, int y) {
        this.drawTooltip(
            textRenderer,
            text.stream()
                .map(TooltipComponent::of)
                .collect(Collectors.toList()),
            x,
            y,
            HoveredTooltipPositioner.INSTANCE);
    }

    public void drawTooltip(FontRenderer textRenderer, List<OrderedText> text, TooltipPositioner positioner, int x,
        int y) {
        this.drawTooltip(
            textRenderer,
            text.stream()
                .map(TooltipComponent::of)
                .collect(Collectors.toList()),
            x,
            y,
            positioner);
    }

    public void drawTooltip(FontRenderer textRenderer, List<TooltipComponent> components, int x, int y,
        TooltipPositioner positioner) {
        TooltipComponent tooltipComponent2;
        int r;
        if (components.isEmpty()) {
            return;
        }
        int i = 0;
        int j = components.size() == 1 ? -2 : 0;
        for (TooltipComponent tooltipComponent : components) {
            int k = tooltipComponent.getWidth(textRenderer);
            if (k > i) {
                i = k;
            }
            j += tooltipComponent.getHeight();
        }
        int l = i;
        int m = j;
        Vec2i vector2ic = positioner.getPosition(this.getScaledWindowWidth(), this.getScaledWindowHeight(), x, y, l, m);
        int n = vector2ic.x();
        int o = vector2ic.y();
        this.matrices.push();
        int p = 400;
        Tessellator tess = Tessellator.instance;
        GlStateManager.disableTexture2D();
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        TooltipBackgroundRenderer.render(
            (builder, startX, startY, endX, endY, z, colorStart, colorEnd) -> EmiDrawContext.instance()
                .raw()
                .fillGradient(startX, startY, endX, endY, 300, colorStart, colorEnd),
            tess,
            n,
            o,
            l,
            m,
            400,
            TooltipBackgroundRenderer.BACKGROUND_COLOR,
            TooltipBackgroundRenderer.START_Y_BORDER_COLOR,
            TooltipBackgroundRenderer.END_Y_BORDER_COLOR);
        this.matrices.translate(0.0f, 0.0f, p);
        int q = o;
        for (r = 0; r < components.size(); ++r) {
            tooltipComponent2 = components.get(r);
            tooltipComponent2.drawText(textRenderer, n, q);
            q += tooltipComponent2.getHeight() + (r == 0 ? 2 : 0);
        }
        q = o;
        for (r = 0; r < components.size(); ++r) {
            tooltipComponent2 = components.get(r);
            tooltipComponent2.drawItems(textRenderer, n, q);
            q += tooltipComponent2.getHeight() + (r == 0 ? 2 : 0);
        }
        this.matrices.pop();
    }
}
