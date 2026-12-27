package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GuiContainer.class)
public interface GuiContainerInvoker {

    @Invoker("getSlotAtPosition")
    Slot common$findSlot(int x, int y);

    /** Screens change what a click does, so theirs is called. */
    @Invoker("handleMouseClick")
    void common$click(Slot slot, int number, int button, int mode);
}
