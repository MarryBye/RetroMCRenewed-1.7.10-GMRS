package com.marrybye.retromcrenewed.mixins.late.text.client;

import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.modules.text.client.ModernFont;

/** The books of Mantle, for example those of Tinkers' Construct, have a copy of the font renderer of the game. */
@Pseudo
@Mixin(targets = "mantle.client.SmallFontRenderer", remap = false)
public abstract class SmallFontRendererMixin {

    @Shadow(remap = false)
    @Final
    private ResourceLocation locationFontTexture;
    @Shadow(remap = false)
    private float posX;
    @Shadow(remap = false)
    private float posY;
    @Shadow(remap = false)
    private boolean unicodeFlag;
    @Shadow(remap = false)
    private boolean randomStyle;
    @Shadow(remap = false)
    private boolean boldStyle;

    @Inject(method = "getCharWidth", at = @At("HEAD"), cancellable = true, remap = false)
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
            target = "Lmantle/client/SmallFontRenderer;renderCharAtPos(ICZ)F",
            ordinal = 0,
            remap = false),
        remap = false)
    private float text$renderChar(@Coerce Object renderer, int index, char c, boolean italic, Operation<Float> original,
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
            target = "Lmantle/client/SmallFontRenderer;renderCharAtPos(ICZ)F",
            ordinal = 1,
            remap = false),
        remap = false)
    private float text$renderBoldCopy(@Coerce Object renderer, int index, char c, boolean italic,
        Operation<Float> original) {
        return ModernFont.replaces(this.locationFontTexture) ? 0.0F : original.call(renderer, index, c, italic);
    }
}
