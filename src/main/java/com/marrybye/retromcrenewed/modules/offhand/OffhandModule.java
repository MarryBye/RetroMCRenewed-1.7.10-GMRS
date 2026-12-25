package com.marrybye.retromcrenewed.modules.offhand;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S04PacketEntityEquipment;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;

import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** The second hand of 26.4. What other modules need of it is in {@link Offhand}. */
public class OffhandModule extends Module {

    public OffhandModule() {
        super("offhand");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onStartTracking(PlayerEvent.StartTracking event) {
        if (!(event.target instanceof EntityPlayer target) || !(event.entityPlayer instanceof EntityPlayerMP player))
            return;
        if (Offhand.getItem(target) == null) return;
        player.playerNetServerHandler.sendPacket(
            new S04PacketEntityEquipment(target.getEntityId(), Offhand.EQUIPMENT_SLOT, Offhand.getItem(target)));
    }
}
