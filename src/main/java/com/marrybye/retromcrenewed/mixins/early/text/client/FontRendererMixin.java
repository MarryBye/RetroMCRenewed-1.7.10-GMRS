package com.marrybye.retromcrenewed.mixins.early.text.client;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.modules.text.client.ModernFont;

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
        if (!ModernFont.replaces(this.locationFontTexture)) return original.call(renderer, index, c, italic);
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
        return ModernFont.replaces(this.locationFontTexture) ? 0.0F : original.call(renderer, index, c, italic);
    }
}
