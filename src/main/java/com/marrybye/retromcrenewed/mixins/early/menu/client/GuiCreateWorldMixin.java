package com.marrybye.retromcrenewed.mixins.early.menu.client;

import net.minecraft.client.gui.GuiCreateWorld;
import net.minecraft.world.storage.WorldInfo;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.menu.client.screen.NewWorldRules;

@Mixin(GuiCreateWorld.class)
public abstract class GuiCreateWorldMixin {

    @Inject(method = "func_146318_a", at = @At("TAIL"))
    private void menu$copyRules(WorldInfo world, CallbackInfo ci) {
        NewWorldRules.copy((GuiCreateWorld) (Object) this, world.getGameRulesInstance());
    }
}
