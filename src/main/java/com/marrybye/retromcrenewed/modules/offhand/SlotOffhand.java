package com.marrybye.retromcrenewed.modules.offhand;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.common.entity.Offhand;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class SlotOffhand extends Slot {

    @SideOnly(Side.CLIENT)
    public static IIcon emptyIcon;

    public SlotOffhand(InventoryPlayer inventory) {
        super(inventory, Offhand.getSlot(inventory), 77, 62);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getBackgroundIconIndex() {
        return emptyIcon;
    }
}
