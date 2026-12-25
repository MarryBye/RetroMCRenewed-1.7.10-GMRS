package com.marrybye.retromcrenewed.mixins.early.menu.client;

import net.minecraft.client.gui.GuiRenameWorld;
import net.minecraft.client.gui.GuiTextField;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiRenameWorld.class)
public interface GuiRenameWorldAccessor {

    @Accessor("field_146583_f")
    GuiTextField menu$getName();

    @Accessor("field_146584_g")
    String menu$getFolder();
}
