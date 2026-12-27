package com.marrybye.retromcrenewed.modules.workstations.client.gui;

import java.util.function.IntConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.client.gui.ItemIcon;

/** The results that the stonecutter offers. */
class UiRecipeGrid extends UiSelectionGrid<ItemStack> {

    UiRecipeGrid(IntConsumer onSelect) {
        super("stonecutter", "recipe", 16, 18, 3, 3, onSelect);
    }

    @Override
    void drawEntry(Minecraft mc, ItemStack result, int x, int y) {
        ItemIcon.draw(result, x, y + 1);
        ItemIcon.drawCount(result, x, y + 1);
    }
}
