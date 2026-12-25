package com.marrybye.retromcrenewed.mixins.early.menu.client;

import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.ServerListEntryNormal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.modules.menu.client.MenuConfig;
import com.marrybye.retromcrenewed.modules.menu.client.screen.ServerButtons;

@Mixin(ServerListEntryNormal.class)
public abstract class ServerListEntryNormalMixin {

    @Shadow
    @Final
    private GuiMultiplayer field_148303_c;
    @Shadow
    private DynamicTexture field_148305_h;

    @Inject(method = "drawEntry", at = @At("TAIL"))
    private void menu$drawButtons(int index, int x, int y, int width, int height, Tessellator tessellator, int mouseX,
        int mouseY, boolean hovered, CallbackInfo ci) {
        if (!MenuConfig.modernScreens) return;
        if (this.field_148305_h == null) ServerButtons.drawIcon(x, y);
        if (hovered) {
            ServerButtons.draw(this.field_148303_c, index, x, y, mouseX - x, mouseY - y);
        }
    }

    @Inject(method = "mousePressed", at = @At("HEAD"), cancellable = true)
    private void menu$pressButton(int index, int mouseX, int mouseY, int button, int relativeX, int relativeY,
        CallbackInfoReturnable<Boolean> cir) {
        if (MenuConfig.modernScreens && ServerButtons.press(this.field_148303_c, index, relativeX, relativeY)) {
            cir.setReturnValue(true);
        }
    }

    /** 1.7.10 has these texts only in English. */
    @ModifyExpressionValue(
        method = "drawEntry",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/multiplayer/ServerData;serverMOTD:Ljava/lang/String;",
            opcode = Opcodes.GETFIELD))
    private String menu$translateFailure(String text) {
        return ServerButtons.translate(text);
    }

    @ModifyConstant(
        method = "drawEntry",
        constant = { @Constant(stringValue = "Client out of date!"), @Constant(stringValue = "Server out of date!"),
            @Constant(stringValue = "(no connection)"), @Constant(stringValue = "Pinging...") })
    private String menu$translateState(String text) {
        return ServerButtons.translate(text);
    }

    /**
     * A server that does not answer blocks its thread for twenty seconds. With the five threads of the game five of
     * them
     * hold up all others. Threads are only started when they are needed.
     */
    @ModifyExpressionValue(method = "<clinit>", at = @At(value = "CONSTANT", args = "intValue=5"))
    private static int menu$moreThreads(int threads) {
        return 64;
    }
}
