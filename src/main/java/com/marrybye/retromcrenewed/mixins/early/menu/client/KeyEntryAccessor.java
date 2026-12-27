package com.marrybye.retromcrenewed.mixins.early.menu.client;

import net.minecraft.client.gui.GuiKeyBindingList;
import net.minecraft.client.settings.KeyBinding;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiKeyBindingList.KeyEntry.class)
public interface KeyEntryAccessor {

    @Accessor("field_148282_b")
    KeyBinding menu$getKey();
}
