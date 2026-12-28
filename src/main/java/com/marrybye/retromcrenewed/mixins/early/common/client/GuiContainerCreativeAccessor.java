package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraft.client.gui.inventory.GuiContainerCreative;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiContainerCreative.class)
public interface GuiContainerCreativeAccessor {

    /** The tab that the screen has when it opens. */
    @Accessor("selectedTabIndex")
    static void common$setFirstTab(int index) {
        throw new AssertionError();
    }
}
