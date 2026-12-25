package com.marrybye.retromcrenewed.modules.materials;

import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.EntityInteractEvent;

import com.marrybye.retromcrenewed.modules.materials.item.ItemModernDye;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Collars of wolves: the animal compares the item with the dye of 1.7.10. */
public class DyeHandler {

    @SubscribeEvent
    public void onInteract(EntityInteractEvent event) {
        EntityPlayer player = event.entityPlayer;
        ItemStack held = player.getCurrentEquippedItem();
        if (held == null || !(held.getItem() instanceof ItemModernDye)
            || !(event.target instanceof EntityWolf wolf)
            || !wolf.isTamed()
            || !wolf.func_152114_e(player)) return;
        int color = 15 - ItemModernDye.toVanilla(held)
            .getItemDamage();
        event.setCanceled(true);
        if (wolf.getCollarColor() == color) return;
        wolf.setCollarColor(color);
        if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
    }
}
