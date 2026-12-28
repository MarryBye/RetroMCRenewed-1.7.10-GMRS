package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.NEIServerUtils;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.PositionedStack;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.IOverlayHandler;

/** Puts what the player has into the slots, with the same clicks as by hand. */
public class DefaultOverlayHandler implements IOverlayHandler {

    public int offsetx;
    public int offsety;

    public DefaultOverlayHandler(int x, int y) {
        this.offsetx = x;
        this.offsety = y;
    }

    public DefaultOverlayHandler() {
        this(5, 11);
    }

    @Override
    public void overlayRecipe(GuiContainer gui, IRecipeHandler recipe, int recipeIndex, boolean shift) {
        this.transferRecipe(gui, recipe, recipeIndex, shift ? 64 : 1);
    }

    /** @return how many times the recipe is in the slots now */
    public int transferRecipe(GuiContainer gui, IRecipeHandler recipe, int recipeIndex, int multiplier) {
        List<PositionedStack> needed = recipe.getIngredientStacks(recipeIndex);
        Slot[][] targets = this.mapIngredSlots(gui, needed);
        for (Slot[] slots : targets) for (Slot slot : slots) if (slot.getHasStack()) click(gui, slot, 0, 1);
        int times = 0;
        while (times < multiplier && this.addOnce(gui, needed, targets)) times++;
        return times;
    }

    private boolean addOnce(GuiContainer gui, List<PositionedStack> needed, Slot[][] targets) {
        boolean isFull = true;
        for (int i = 0; i < targets.length; i++) {
            if (targets[i].length == 0) continue;
            for (int count = needed.get(i).items[0].stackSize; count > 0; count--)
                isFull &= this.addOne(gui, needed.get(i), targets[i][0]);
        }
        return isFull;
    }

    private boolean addOne(GuiContainer gui, PositionedStack needed, Slot target) {
        ItemStack there = target.getStack();
        if (there != null && there.stackSize >= Math.min(there.getMaxStackSize(), target.getSlotStackLimit()))
            return false;
        for (Object entry : gui.inventorySlots.inventorySlots) {
            Slot slot = (Slot) entry;
            if (!slot.getHasStack() || !this.canMoveFrom(slot, gui) || !needed.contains(slot.getStack())) continue;
            if (there != null && !this.canStack(there, slot.getStack())) continue;
            click(gui, slot, 0, 0);
            click(gui, target, 1, 0);
            click(gui, slot, 0, 0);
            return true;
        }
        return false;
    }

    private static void click(GuiContainer gui, Slot slot, int button, int mode) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.playerController.windowClick(gui.inventorySlots.windowId, slot.slotNumber, button, mode, mc.thePlayer);
    }

    protected boolean canStack(ItemStack stack1, ItemStack stack2) {
        return NEIServerUtils.areStacksSameType(stack1, stack2);
    }

    public boolean canMoveFrom(Slot slot, GuiContainer gui) {
        return slot.inventory instanceof InventoryPlayer;
    }

    public Slot[][] mapIngredSlots(GuiContainer gui, List<PositionedStack> ingredients) {
        Slot[][] slots = new Slot[ingredients.size()][];
        for (int i = 0; i < slots.length; i++) {
            PositionedStack stack = ingredients.get(i);
            slots[i] = new Slot[0];
            for (Object entry : gui.inventorySlots.inventorySlots) {
                Slot slot = (Slot) entry;
                if (slot.xDisplayPosition == stack.relx + this.offsetx
                    && slot.yDisplayPosition == stack.rely + this.offsety) {
                    slots[i] = new Slot[] { slot };
                    break;
                }
            }
        }
        return slots;
    }
}
