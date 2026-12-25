package com.marrybye.retromcrenewed.mixins.early.text;

import net.minecraft.tileentity.TileEntitySign;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

/** Since 1.8 the width of the board limits the text of a sign, and not the number of letters. */
@Mixin(TileEntitySign.class)
public abstract class TileEntitySignMixin {

    @ModifyExpressionValue(method = "readFromNBT", at = @At(value = "CONSTANT", args = "intValue=15"))
    private int text$longerLines(int limit) {
        return 384;
    }
}
