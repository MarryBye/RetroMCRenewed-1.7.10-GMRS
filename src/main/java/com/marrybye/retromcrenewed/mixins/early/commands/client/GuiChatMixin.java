package com.marrybye.retromcrenewed.mixins.early.commands.client;

import java.util.Collections;

import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.event.ClickEvent;
import net.minecraft.util.IChatComponent;

import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.common.chat.ClickActions;
import com.marrybye.retromcrenewed.modules.commands.client.ClientCommands;
import com.marrybye.retromcrenewed.modules.commands.client.CommandSuggestions;

@Mixin(GuiChat.class)
public abstract class GuiChatMixin extends GuiScreen {

    @Shadow
    protected GuiTextField inputField;
    @Shadow
    private int sentHistoryCursor;

    @Unique
    private CommandSuggestions commands$suggestions;

    @Inject(method = "initGui", at = @At("RETURN"))
    private void commands$open(CallbackInfo ci) {
        this.inputField.setMaxStringLength(ClientCommands.getMaxMessage());
        this.commands$suggestions = ClientCommands.open(this, this.inputField, true);
    }

    @Inject(method = "onGuiClosed", at = @At("RETURN"))
    private void commands$close(CallbackInfo ci) {
        ClientCommands.close();
    }

    @Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
    private void commands$key(char typed, int key, CallbackInfo ci) {
        if (this.commands$suggestions != null && this.commands$suggestions.keyPressed(key)) ci.cancel();
    }

    /** A line of the history does not open the list. */
    @Inject(method = "getSentHistory", at = @At("RETURN"))
    private void commands$history(int step, CallbackInfo ci) {
        if (this.commands$suggestions != null && this.sentHistoryCursor < this.mc.ingameGUI.getChatGUI()
            .getSentMessages()
            .size()) this.commands$suggestions.setAllowSuggestions(false);
    }

    @ModifyExpressionValue(
        method = "handleMouseInput",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;getEventDWheel()I", remap = false))
    private int commands$scroll(int wheel) {
        return wheel != 0 && this.commands$suggestions != null
            && this.commands$suggestions.mouseScrolled(Integer.signum(wheel)) ? 0 : wheel;
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void commands$click(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (this.commands$suggestions != null && this.commands$suggestions.mouseClicked(mouseX, mouseY, button)) {
            ci.cancel();
            return;
        }
        if (button != 0 || !this.mc.gameSettings.chatLinks || isShiftKeyDown()) return;
        IChatComponent text = this.mc.ingameGUI.getChatGUI()
            .func_146236_a(Mouse.getX(), Mouse.getY());
        ClickEvent event = text == null ? null
            : text.getChatStyle()
                .getChatClickEvent();
        if (event == null || event.getAction() != ClickActions.COPY_TO_CLIPBOARD) return;
        setClipboardString(event.getValue());
        ci.cancel();
    }

    @Inject(method = "drawScreen", at = @At("RETURN"))
    private void commands$draw(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (this.commands$suggestions == null) return;
        String tooltip = this.commands$suggestions.draw(mouseX, mouseY);
        if (tooltip != null) func_146283_a(Collections.singletonList(tooltip), mouseX, mouseY);
    }
}
