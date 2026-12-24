package com.marrybye.retromcrenewed.modules.village.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMerchant;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraftforge.client.event.GuiOpenEvent;

import com.marrybye.retromcrenewed.api.village.VillagerProfession;
import com.marrybye.retromcrenewed.mixins.early.village.client.AccessorGuiMerchant;
import com.marrybye.retromcrenewed.modules.village.VillageConfig;
import com.marrybye.retromcrenewed.modules.village.client.gui.GuiVillager;
import com.marrybye.retromcrenewed.modules.village.container.ContainerVillager;
import com.marrybye.retromcrenewed.modules.village.trade.VillagerTradeManager;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class ClientGuiEventHandler {

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (!VillageConfig.enableTrading) {
            return;
        }
        if (event.gui instanceof GuiMerchant) {
            GuiMerchant oldGui = (GuiMerchant) event.gui;
            AccessorGuiMerchant accessor = (AccessorGuiMerchant) oldGui;
            IMerchant merchant = accessor.getMerchant();

            if (merchant instanceof EntityVillager) {
                EntityVillager villager = (EntityVillager) merchant;
                if (VillagerTradeManager.isCustomizableVillager(villager)) {
                    VillagerProfession prof = VillagerTradeManager.getProfession(villager);
                    if (prof == null || prof == VillagerProfession.NITWIT) {
                        event.setCanceled(true);
                        return;
                    }
                }
            }

            String title = accessor.getTitle();
            InventoryPlayer playerInv = Minecraft.getMinecraft().thePlayer.inventory;
            ContainerVillager container = new ContainerVillager(playerInv, merchant, Minecraft.getMinecraft().theWorld);
            container.windowId = oldGui.inventorySlots.windowId;

            event.gui = new GuiVillager(container, merchant, title);
        }
    }
}
