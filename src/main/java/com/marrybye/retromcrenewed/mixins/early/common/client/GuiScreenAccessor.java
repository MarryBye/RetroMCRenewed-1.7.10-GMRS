package com.marrybye.retromcrenewed.mixins.early.common.client;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GuiScreen.class)
public interface GuiScreenAccessor {

    @Accessor("buttonList")
    List<GuiButton> retromc$getButtons();

    @Invoker("mouseClicked")
    void common$press(int x, int y, int button);

    @Invoker("mouseClickMove")
    void common$drag(int x, int y, int button, long time);

    @Invoker("mouseMovedOrUp")
    void common$release(int x, int y, int button);

    @Invoker("keyTyped")
    void common$type(char character, int key);
}
