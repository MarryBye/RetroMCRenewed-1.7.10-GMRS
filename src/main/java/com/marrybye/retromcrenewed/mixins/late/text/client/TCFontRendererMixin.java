package com.marrybye.retromcrenewed.mixins.late.text.client;

import net.minecraft.util.ResourceLocation;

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

/** The Thaumonomicon has a copy of the font renderer of the game. */
@Pseudo
@Mixin(targets = "thaumcraft.client.lib.TCFontRenderer", remap = false)
public abstract class TCFontRendererMixin {

    /** The texture; the mod was built with older names. */
    @Shadow(remap = false)
    private ResourceLocation field_111273_g;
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
        if (c != 167 && ModernFont.replaces(this.field_111273_g)) {
            cir.setReturnValue(ModernFont.getAdvance(c, this.unicodeFlag));
        }
    }

    @WrapOperation(
        method = "renderStringAtPos",
        at = @At(
            value = "INVOKE",
            target = "Lthaumcraft/client/lib/TCFontRenderer;renderCharAtPos(ICZ)F",
            ordinal = 0,
            remap = false),
        remap = false)
    private float text$renderChar(@Coerce Object renderer, int index, char c, boolean italic, Operation<Float> original,
        @Local(argsOnly = true) boolean shadow) {
        if (!ModernFont.replaces(this.field_111273_g)) return original.call(renderer, index, c, italic);
        return ModernFont.draw(
            c,
            this.posX,
            this.posY,
            // It has 0 for a character that is not in the texture.
            index <= 0 ? -1 : index,
            this.unicodeFlag,
            italic,
            this.boldStyle,
            this.randomStyle,
            shadow);
    }

    /** The second copy of a bold letter has been drawn together with the first. */
    @WrapOperation(
        method = "renderStringAtPos",
        at = @At(
            value = "INVOKE",
            target = "Lthaumcraft/client/lib/TCFontRenderer;renderCharAtPos(ICZ)F",
            ordinal = 1,
            remap = false),
        remap = false)
    private float text$renderBoldCopy(@Coerce Object renderer, int index, char c, boolean italic,
        Operation<Float> original) {
        return ModernFont.replaces(this.field_111273_g) ? 0.0F : original.call(renderer, index, c, italic);
    }
}
