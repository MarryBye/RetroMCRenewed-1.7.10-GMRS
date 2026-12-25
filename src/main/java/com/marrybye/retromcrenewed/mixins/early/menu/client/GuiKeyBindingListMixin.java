package com.marrybye.retromcrenewed.mixins.early.menu.client;

import net.minecraft.client.gui.GuiKeyBindingList;
import net.minecraft.client.gui.GuiSlot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.menu.client.MenuConfig;
import com.marrybye.retromcrenewed.modules.menu.client.screen.KeyRows;

@Mixin(GuiKeyBindingList.class)
public abstract class GuiKeyBindingListMixin {

    @ModifyReturnValue(method = "getListWidth", at = @At("RETURN"))
    private int menu$widen(int width) {
        return MenuConfig.modernScreens ? KeyRows.WIDTH : width;
    }

    @ModifyReturnValue(method = "getScrollBarX", at = @At("RETURN"))
    private int menu$moveScrollbar(int x) {
        return MenuConfig.modernScreens ? ((GuiSlot) (Object) this).width / 2 + KeyRows.WIDTH / 2 + 8 : x;
    }
}
