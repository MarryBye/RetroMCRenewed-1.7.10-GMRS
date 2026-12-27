package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraft.client.gui.GuiSlot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GuiSlot.class)
public interface GuiSlotAccessor {

    @Invoker("getSize")
    int common$getSize();

    @Invoker("elementClicked")
    void common$choose(int row, boolean isDoubleClick, int x, int y);
}
