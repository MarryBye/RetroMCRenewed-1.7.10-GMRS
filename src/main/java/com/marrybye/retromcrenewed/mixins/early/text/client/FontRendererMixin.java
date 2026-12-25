package com.marrybye.retromcrenewed.mixins.early.text.client;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.client.text.GlyphBatch;
import com.marrybye.retromcrenewed.common.client.text.ModernFont;
import com.marrybye.retromcrenewed.common.text.TextStyle;

/** Texts of the game and of most mods. */
@Mixin(FontRenderer.class)
public abstract class FontRendererMixin {

    @Shadow
    @Final
    protected ResourceLocation locationFontTexture;
    @Shadow
    protected float posX;
    @Shadow
    protected float posY;
    @Shadow
    private boolean unicodeFlag;
    @Shadow
    private boolean randomStyle;
    @Shadow
    private boolean boldStyle;

    @Unique
    private boolean text$modern;

    @WrapMethod(method = "renderStringAtPos")
    private void text$collectLetters(String text, boolean shadow, Operation<Void> original) {
        this.text$modern = ModernFont.replaces(this.locationFontTexture);
        if (this.text$modern) GlyphBatch.begin();
        original.call(text, shadow);
        if (this.text$modern) GlyphBatch.end();
    }

    /** Forge draws nothing else between two colours. */
    @Inject(method = "setColor", at = @At("HEAD"), remap = false)
    private void text$beforeColor(float red, float green, float blue, float alpha, CallbackInfo ci) {
        if (this.text$modern) GlyphBatch.flush();
    }

    @WrapOperation(
        method = "renderStringAtPos",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;setColor(FFFF)V",
            ordinal = 0,
            remap = false))
    private void text$anyColor(FontRenderer renderer, float red, float green, float blue, float alpha,
        Operation<Void> original, @Local(argsOnly = true) String text, @Local(argsOnly = true) boolean shadow,
        @Local(ordinal = 0) int index) {
        int rgb = TextStyle.getHexBefore(text, index + 2);
        if (rgb >= 0) {
            float light = shadow ? 255.0F * 4 : 255.0F;
            red = (rgb >> 16) / light;
            green = (rgb >> 8 & 255) / light;
            blue = (rgb & 255) / light;
        }
        original.call(renderer, red, green, blue, alpha);
    }

    /** The next line of a text begins with it. */
    @ModifyReturnValue(method = "getFormatFromString", at = @At("RETURN"))
    private static String text$keepAnyColor(String codes, String text) {
        return TextStyle.getCodesAfter(text);
    }

    @WrapMethod(method = "getStringWidth")
    private int text$getWidth(String text, Operation<Integer> original) {
        return text == null || !ModernFont.replaces(this.locationFontTexture) ? original.call(text)
            : ModernFont.getWidth(text, this.unicodeFlag);
    }

    @Inject(method = "getCharWidth", at = @At("HEAD"), cancellable = true)
    private void text$getCharWidth(char c, CallbackInfoReturnable<Integer> cir) {
        // 167 begins a formatting code, which has no width.
        if (c != 167 && ModernFont.replaces(this.locationFontTexture)) {
            cir.setReturnValue(ModernFont.getAdvance(c, this.unicodeFlag));
        }
    }

    @WrapOperation(
        method = "renderStringAtPos",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;renderCharAtPos(ICZ)F",
            ordinal = 0))
    private float text$renderChar(FontRenderer renderer, int index, char c, boolean italic, Operation<Float> original,
        @Local(argsOnly = true) boolean shadow) {
        if (!this.text$modern) return original.call(renderer, index, c, italic);
        return ModernFont
            .draw(c, this.posX, this.posY, index, this.unicodeFlag, italic, this.boldStyle, this.randomStyle, shadow);
    }

    /** The second copy of a bold letter has been drawn together with the first. */
    @WrapOperation(
        method = "renderStringAtPos",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;renderCharAtPos(ICZ)F",
            ordinal = 1))
    private float text$renderBoldCopy(FontRenderer renderer, int index, char c, boolean italic,
        Operation<Float> original) {
        return this.text$modern ? 0.0F : original.call(renderer, index, c, italic);
    }
}
