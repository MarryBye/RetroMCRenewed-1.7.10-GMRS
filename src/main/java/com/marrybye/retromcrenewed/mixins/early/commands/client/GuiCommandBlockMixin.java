package com.marrybye.retromcrenewed.mixins.early.commands.client;

import java.util.Collections;

import net.minecraft.client.gui.GuiCommandBlock;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;

import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.commands.client.ClientCommands;
import com.marrybye.retromcrenewed.modules.commands.client.CommandSuggestions;

@Mixin(GuiCommandBlock.class)
public abstract class GuiCommandBlockMixin extends GuiScreen {

    @Shadow
    private GuiTextField commandTextField;

    @Unique
    private CommandSuggestions commands$suggestions;

    @Inject(method = "initGui", at = @At("RETURN"))
    private void commands$open(CallbackInfo ci) {
        this.commands$suggestions = ClientCommands.open(this, this.commandTextField, false);
    }

    @Inject(method = "onGuiClosed", at = @At("RETURN"))
    private void commands$close(CallbackInfo ci) {
        ClientCommands.close();
    }

    @Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
    private void commands$key(char typed, int key, CallbackInfo ci) {
        if (this.commands$suggestions != null && this.commands$suggestions.keyPressed(key)) ci.cancel();
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0 && this.commands$suggestions != null)
            this.commands$suggestions.mouseScrolled(Integer.signum(wheel));
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void commands$click(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (this.commands$suggestions != null && this.commands$suggestions.mouseClicked(mouseX, mouseY, button))
            ci.cancel();
    }

    @Inject(method = "drawScreen", at = @At("RETURN"))
    private void commands$draw(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (this.commands$suggestions == null) return;
        String tooltip = this.commands$suggestions.draw(mouseX, mouseY);
        if (tooltip != null) func_146283_a(Collections.singletonList(tooltip), mouseX, mouseY);
    }
}
