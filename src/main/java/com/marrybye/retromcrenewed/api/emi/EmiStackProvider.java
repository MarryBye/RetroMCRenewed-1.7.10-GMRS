package com.marrybye.retromcrenewed.api.emi;

import net.minecraft.client.gui.GuiScreen;

import com.marrybye.retromcrenewed.api.emi.stack.EmiStackInteraction;

public interface EmiStackProvider<T extends GuiScreen> {

    /**
     * Gets the EmiIngredient at the provided location.
     * Should <b>never</b> return null, instead use {@link EmiStackInteraction.EMPTY} to indicate the absence of a
     * stack.
     */
    EmiStackInteraction getStackAt(T screen, int x, int y);
}
