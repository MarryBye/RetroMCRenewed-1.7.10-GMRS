package com.marrybye.retromcrenewed.mixins.early.cursor.client;

import net.minecraft.client.gui.achievement.GuiAchievements;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.client.gui.CursorType;
import com.marrybye.retromcrenewed.common.client.gui.Cursors;

@Mixin(GuiAchievements.class)
public abstract class GuiAchievementsMixin {

    /** 1 while the map is dragged. */
    @Shadow
    private int field_146554_D;

    @Inject(method = "drawScreen", at = @At("RETURN"))
    private void cursor$request(CallbackInfo ci) {
        if (this.field_146554_D == 1) Cursors.request(CursorType.RESIZE_ALL);
    }
}
