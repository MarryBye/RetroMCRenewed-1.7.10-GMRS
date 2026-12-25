package com.marrybye.retromcrenewed.mixins.early.menu.client;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GuiScreen.class)
public interface GuiScreenInvoker {

    @Invoker("actionPerformed")
    void menu$press(GuiButton button);

    @Invoker(value = "func_146283_a", remap = false)
    void menu$drawTooltip(List<String> lines, int x, int y);
}
