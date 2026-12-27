package com.marrybye.retromcrenewed.modules.accessories.baubles.original.api.expanded;

import java.util.List;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.client.input.gamepad.InputModeManager;
import com.marrybye.retromcrenewed.modules.accessories.baubles.original.api.BaublesApi;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BaubleItemHelper {

    /** @return whether shift is held */
    @SideOnly(Side.CLIENT)
    public static boolean addSlotInformation(List<String> tooltip, String[] types) {
        // A gamepad has no Shift.
        boolean details = GuiScreen.isShiftKeyDown() || InputModeManager.isGamepadMode();
        if (!details) {
            tooltip.add(StatCollector.translateToLocal("tooltip.retromcrenewed.accessory.shift"));
            return false;
        }
        for (String type : types) tooltip.add(StatCollector.translateToLocal("slot.retromcrenewed." + type));
        return true;
    }

    /** Puts the item into the first free slot for it. */
    public static ItemStack onBaubleRightClick(ItemStack stack, World world, EntityPlayer player) {
        IInventory baubles = BaublesApi.getBaubles(player);
        if (world.isRemote || baubles == null) return stack;
        for (int slot = 0; slot < baubles.getSizeInventory(); slot++) {
            if (baubles.getStackInSlot(slot) != null || !baubles.isItemValidForSlot(slot, stack)) continue;
            ItemStack worn = stack.copy();
            worn.stackSize = 1;
            baubles.setInventorySlotContents(slot, worn);
            if (!player.capabilities.isCreativeMode) stack.stackSize--;
            return stack;
        }
        return stack;
    }
}
