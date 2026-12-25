package com.marrybye.retromcrenewed.mixins.early.accessories.client;

import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.accessories.SlotAccessory;
import com.marrybye.retromcrenewed.modules.accessories.client.AccessoryPanel;

@Mixin(GuiContainerCreative.class)
public abstract class GuiContainerCreativeMixin extends InventoryEffectRenderer {

    private GuiContainerCreativeMixin(Container container) {
        super(container);
    }

    /** The screen puts every slot that it does not know below the others. */
    @Inject(method = "setCurrentCreativeTab", at = @At("RETURN"))
    private void accessories$placeSlots(CreativeTabs tab, CallbackInfo ci) {
        AccessoryPanel.close();
        if (tab != CreativeTabs.tabInventory) return;
        List<Slot> slots = this.mc.thePlayer.inventoryContainer.inventorySlots;
        for (int i = 0; i < slots.size(); i++) {
            if (!(slots.get(i) instanceof SlotAccessory)) continue;
            Slot slot = (Slot) this.inventorySlots.inventorySlots.get(i);
            slot.xDisplayPosition = slot.yDisplayPosition = SlotAccessory.NOWHERE;
        }
    }
}
