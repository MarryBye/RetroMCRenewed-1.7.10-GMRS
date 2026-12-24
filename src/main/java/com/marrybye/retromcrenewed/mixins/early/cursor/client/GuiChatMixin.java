package com.marrybye.retromcrenewed.mixins.early.cursor.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.util.IChatComponent;

import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.client.gui.CursorType;
import com.marrybye.retromcrenewed.common.client.gui.Cursors;

@Mixin(GuiChat.class)
public abstract class GuiChatMixin {

    /** Text that does something when it is clicked. */
    @Inject(method = "drawScreen", at = @At("RETURN"))
    private void cursor$request(CallbackInfo ci) {
        IChatComponent text = Minecraft.getMinecraft().ingameGUI.getChatGUI()
            .func_146236_a(Mouse.getX(), Mouse.getY());
        if (text != null && text.getChatStyle()
            .getChatClickEvent() != null) Cursors.request(CursorType.POINTING_HAND);
    }
}
