package com.marrybye.retromcrenewed.common.client.mount;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraftforge.client.event.GuiOpenEvent;

import com.marrybye.retromcrenewed.common.mount.IChestMount;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** The key of the inventory opens that of the animal, as 1.7.10 has it only for horses. */
public final class MountKey {

    @SubscribeEvent
    public void onOpen(GuiOpenEvent event) {
        EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
        if (!(event.gui instanceof GuiInventory) || player == null || !(player.ridingEntity instanceof IChestMount))
            return;
        event.setCanceled(true);
        player.func_110322_i();
    }
}
