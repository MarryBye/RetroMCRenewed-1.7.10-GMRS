package com.marrybye.retromcrenewed.modules.boats.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.client.render.RenderNothing;
import com.marrybye.retromcrenewed.common.entity.EntitySeat;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.boats.BoatsConfig;
import com.marrybye.retromcrenewed.modules.boats.BoatsModule;
import com.marrybye.retromcrenewed.modules.boats.entity.EntityChestBoat;
import com.marrybye.retromcrenewed.modules.boats.entity.EntityModernBoat;
import com.marrybye.retromcrenewed.modules.boats.network.BoatsNetwork;
import com.marrybye.retromcrenewed.modules.boats.network.CorrectBoat;
import com.marrybye.retromcrenewed.modules.boats.network.OpenChest;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class BoatsClientModule extends BoatsModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.BLOCKS, new OptionScreen(BoatsConfig.FILE, UiIcons.TUNE));
        RenderingRegistry.registerEntityRenderingHandler(EntityModernBoat.class, new RenderModernBoat(false));
        RenderingRegistry.registerEntityRenderingHandler(EntityChestBoat.class, new RenderModernBoat(true));
        RenderingRegistry.registerEntityRenderingHandler(EntitySeat.class, new RenderNothing());
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public boolean isLocalPlayer(Entity entity) {
        return entity != null && entity == Minecraft.getMinecraft().thePlayer;
    }

    @Override
    public void onCorrection(CorrectBoat message) {
        EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
        if (player != null && player.ridingEntity instanceof EntityModernBoat boat)
            boat.correct(message.x, message.y, message.z, message.yaw);
    }

    /** Hands that row can do nothing else (isHandsBusy of 26.4). */
    public static boolean isRowing() {
        EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
        return player != null && player.ridingEntity instanceof EntityModernBoat
            && (player.moveForward != 0 || player.moveStrafing != 0);
    }

    @SubscribeEvent
    public void onOpen(GuiOpenEvent event) {
        EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
        if (!(event.gui instanceof GuiInventory) || player == null || !(player.ridingEntity instanceof EntityChestBoat))
            return;
        event.setCanceled(true);
        BoatsNetwork.INSTANCE.sendToServer(new OpenChest());
    }
}
