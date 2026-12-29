package com.marrybye.retromcrenewed.common.client.gui.slots;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.slots.HeldSlotAction;
import com.marrybye.retromcrenewed.common.slots.HeldSlots;

/**
 * The slots that the server knows. The creative inventory is a container of the client alone, with slots of its own,
 * and tells the server afterwards what has changed.
 */
public final class RealSlots {

    /** Panels that are closed keep their slots far outside. */
    private static final int NOWHERE = -100;

    private RealSlots() {}

    /** Whether this is the creative inventory with all items to choose from. */
    public static boolean isCatalogue(GuiContainer gui) {
        return gui instanceof GuiContainerCreative creative
            && creative.func_147056_g() != CreativeTabs.tabInventory.getTabIndex();
    }

    public static boolean isShown(Slot slot) {
        return slot.xDisplayPosition > NOWHERE && slot.yDisplayPosition > NOWHERE && slot.func_111238_b();
    }

    static Container getContainer(GuiContainer gui) {
        return gui instanceof GuiContainerCreative ? Minecraft.getMinecraft().thePlayer.inventoryContainer
            : gui.inventorySlots;
    }

    /** The slot that the server knows, or null for the items to choose from in the creative inventory. */
    public static Slot find(GuiContainer gui, Slot slot) {
        if (!(gui instanceof GuiContainerCreative)) return slot;
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        List<Slot> slots = player.inventoryContainer.inventorySlots;
        if (!isCatalogue(gui)) {
            int index = gui.inventorySlots.inventorySlots.indexOf(slot);
            return index >= 0 && index < slots.size() ? slots.get(index) : null;
        }
        if (slot.inventory != player.inventory) return null;
        for (Slot own : slots) {
            if (own.inventory == slot.inventory && own.getSlotIndex() == slot.getSlotIndex()) return own;
        }
        return null;
    }

    /** Throws what is in a place of the item in this slot on the ground. */
    static void drop(GuiContainer gui, Slot holder, int place, boolean isAll) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!(gui instanceof GuiContainerCreative)) {
            run(gui, HeldSlotAction.drop(holder, place, isAll));
            return;
        }
        // In creative mode the client tells the server what lies there.
        ItemStack dropped = HeldSlots.takeOut(mc.thePlayer, holder, place, isAll);
        if (dropped == null) return;
        mc.playerController.sendPacketDropItem(dropped);
        mc.thePlayer.inventoryContainer.detectAndSendChanges();
    }

    /** Does something with slots that the server knows, here and there. @return whether something has changed */
    public static boolean run(GuiContainer gui, HeldSlotAction action) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        boolean isDone = action.in(getContainer(gui))
            .run(player, getContainer(gui));
        if (gui instanceof GuiContainerCreative) player.inventoryContainer.detectAndSendChanges();
        else HeldSlots.send(action);
        return isDone;
    }
}
