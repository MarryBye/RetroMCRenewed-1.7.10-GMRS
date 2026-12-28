package com.marrybye.retromcrenewed.mixins.early.hud.client;

import net.minecraftforge.client.GuiIngameForge;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.hud.client.HudConfig;
import com.marrybye.retromcrenewed.modules.hud.client.HudRows;

/** Moves whole methods, with the events in them, so that the additions of mods to a bar move with it. */
@Mixin(value = GuiIngameForge.class, remap = false)
public abstract class GuiIngameForgeMixin {

    @Inject(
        method = { "renderHotbar", "renderHealth", "renderArmor", "renderFood", "renderHealthMount", "renderAir",
            "renderJumpBar", "renderExperience", "renderToolHightlight", "renderRecordOverlay" },
        at = @At("HEAD"))
    private void hud$raise(CallbackInfo ci) {
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, -HudConfig.hotbarOffset, 0.0F);
    }

    /** The texts have fixed places, but there may be more rows of hearts than those leave room for. */
    @Inject(method = "renderToolHightlight", at = @At("HEAD"))
    private void hud$raiseName(CallbackInfo ci) {
        GL11.glTranslatef(0, -HudRows.getTextShift(hud$getRows(), HudRows.NAME), 0);
    }

    @Inject(method = "renderRecordOverlay", at = @At("HEAD"))
    private void hud$raiseMessage(CallbackInfo ci) {
        GL11.glTranslatef(0, -HudRows.getTextShift(hud$getRows(), HudRows.MESSAGE), 0);
    }

    @Unique
    private static int hud$getRows() {
        return Math.max(GuiIngameForge.left_height, GuiIngameForge.right_height);
    }

    @Inject(
        method = { "renderHotbar", "renderHealth", "renderArmor", "renderFood", "renderHealthMount", "renderAir",
            "renderJumpBar", "renderExperience", "renderToolHightlight", "renderRecordOverlay" },
        at = @At("RETURN"))
    private void hud$lower(CallbackInfo ci) {
        GL11.glPopMatrix();
    }
}
