package com.marrybye.retromcrenewed.mixins.early.text;

import net.minecraft.item.ItemWritableBook;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

@Mixin(ItemWritableBook.class)
public abstract class ItemWritableBookMixin {

    /** WritableBookContent.PAGE_EDIT_LENGTH */
    @ModifyExpressionValue(method = "func_150930_a", at = @At(value = "CONSTANT", args = "intValue=256"))
    private static int text$longerPages(int limit) {
        return 1024;
    }
}
