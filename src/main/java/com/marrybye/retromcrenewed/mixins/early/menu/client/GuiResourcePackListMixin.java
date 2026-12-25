package com.marrybye.retromcrenewed.mixins.early.menu.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiResourcePackAvailable;
import net.minecraft.client.gui.GuiResourcePackList;
import net.minecraft.client.resources.ResourcePackListEntry;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.menu.client.MenuConfig;
import com.marrybye.retromcrenewed.modules.menu.client.screen.ResourcePacksAddon;
import com.marrybye.retromcrenewed.modules.menu.client.screen.ScreenAddon;

@Mixin(GuiResourcePackList.class)
public abstract class GuiResourcePackListMixin {

    @ModifyReturnValue(method = "func_148201_l", at = @At("RETURN"))
    private List<ResourcePackListEntry> menu$filter(List<ResourcePackListEntry> packs) {
        return ResourcePacksAddon.filter(Minecraft.getMinecraft().currentScreen, packs);
    }

    @ModifyExpressionValue(
        method = "drawListHeader",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiResourcePackList;func_148202_k()Ljava/lang/String;"))
    private String menu$shortTitle(String title) {
        if (!MenuConfig.modernScreens) return title;
        return ScreenAddon
            .text((Object) this instanceof GuiResourcePackAvailable ? "pack.available.title" : "pack.selected.title");
    }
}
