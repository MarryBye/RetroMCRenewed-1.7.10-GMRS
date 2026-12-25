package com.marrybye.retromcrenewed.mixins.early.menu.client;

import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiKeyBindingList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiControls.class)
public interface GuiControlsAccessor {

    @Accessor("keyBindingList")
    GuiKeyBindingList menu$getList();

    @Accessor("field_146495_a")
    void menu$setTitle(String title);
}
