package com.marrybye.retromcrenewed.mixins.early.menu.client;

import net.minecraft.client.gui.GuiResourcePackAvailable;
import net.minecraft.client.gui.GuiResourcePackSelected;
import net.minecraft.client.gui.GuiScreenResourcePacks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiScreenResourcePacks.class)
public interface GuiScreenResourcePacksAccessor {

    @Accessor("field_146970_i")
    GuiResourcePackAvailable menu$getAvailable();

    @Accessor("field_146967_r")
    GuiResourcePackSelected menu$getSelected();
}
