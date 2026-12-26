package com.marrybye.retromcrenewed.mixins.early.inventory.client;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GuiContainer.class)
public interface GuiContainerInvoker {

    @Invoker("getSlotAtPosition")
    Slot inventory$getSlot(int x, int y);

    /** Screens change what a click does, so theirs is called. */
    @Invoker("handleMouseClick")
    void inventory$click(Slot slot, int number, int button, int mode);
}
