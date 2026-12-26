package com.marrybye.retromcrenewed.mixins.early.text.client;

import net.minecraft.client.gui.GuiNewChat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.text.FormatCodes;

@Mixin(GuiNewChat.class)
public abstract class GuiNewChatMixin {

    /** The rest of a message that is too long for one line keeps its colours. */
    @ModifyArg(
        method = "func_146237_a",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/ChatComponentText;<init>(Ljava/lang/String;)V",
            ordinal = 2))
    private String text$keepColors(String rest, @Local(ordinal = 1) String line) {
        return FormatCodes.last(line) + rest;
    }
}
