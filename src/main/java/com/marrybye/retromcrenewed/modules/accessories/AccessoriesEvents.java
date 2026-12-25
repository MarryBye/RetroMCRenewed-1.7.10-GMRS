package com.marrybye.retromcrenewed.modules.accessories;

import java.io.File;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.player.PlayerDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import com.marrybye.retromcrenewed.modules.accessories.baubles.Baubles;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Keeps the worn things through deaths, worlds and the network. */
public class AccessoriesEvents {

    private static final int PICKUP_DELAY = 40;

    @SubscribeEvent
    public void onConstruct(EntityEvent.EntityConstructing event) {
        if (event.entity instanceof EntityPlayer)
            event.entity.registerExtendedProperties(PlayerAccessories.IDENTIFIER, new PlayerAccessories());
    }

    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        EntityPlayer player = event.player;
        Baubles.tick(player);
        if (!(player instanceof EntityPlayerMP user)) return;
        PlayerAccessories.get(player)
            .sendChanges(user);
        CarriedLight.tick(player);
    }

    @SubscribeEvent
    public void onLogin(PlayerLoggedInEvent event) {
        PlayerAccessories.get(event.player)
            .moveLeft();
        sendAll(event.player, event.player);
        Baubles.onLogin(event.player);
    }

    @SubscribeEvent
    public void onLogout(PlayerLoggedOutEvent event) {
        CarriedLight.putOut(event.player);
    }

    @SubscribeEvent
    public void onRespawn(PlayerRespawnEvent event) {
        sendAll(event.player, event.player);
    }

    @SubscribeEvent
    public void onDimension(PlayerChangedDimensionEvent event) {
        sendAll(event.player, event.player);
    }

    @SubscribeEvent
    public void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.target instanceof EntityPlayer target) sendAll(target, event.entityPlayer);
    }

    private static void sendAll(EntityPlayer of, EntityPlayer to) {
        if (to instanceof EntityPlayerMP user) PlayerAccessories.get(of)
            .sendAll(user);
    }

    /** The game asks only when the rule keepInventory is off. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onDrops(PlayerDropsEvent event) {
        EntityPlayer player = event.entityPlayer;
        CarriedLight.putOut(player);
        PlayerAccessories accessories = PlayerAccessories.get(player);
        for (int place = 0; place < PlayerAccessories.SIZE; place++) {
            ItemStack stack = accessories.getOwn(place);
            if (stack == null) continue;
            accessories.setOwn(place, null);
            EntityItem item = new EntityItem(
                player.worldObj,
                player.posX,
                player.posY - 0.3D + player.getEyeHeight(),
                player.posZ,
                stack);
            item.delayBeforeCanPickup = PICKUP_DELAY;
            // As EntityPlayer throws the rest of the inventory.
            float speed = player.worldObj.rand.nextFloat() * 0.5F;
            double angle = player.worldObj.rand.nextFloat() * Math.PI * 2;
            item.motionX = -Math.sin(angle) * speed;
            item.motionZ = Math.cos(angle) * speed;
            item.motionY = 0.2D;
            event.drops.add(item);
        }
    }

    @SubscribeEvent
    public void onClone(PlayerEvent.Clone event) {
        PlayerAccessories.get(event.entityPlayer)
            .copyFrom(PlayerAccessories.get(event.original));
    }

    /** Worlds that were played with Baubles have a file of it. */
    @SubscribeEvent
    public void onLoad(PlayerEvent.LoadFromFile event) {
        if (Baubles.INSTALLED || !PlayerAccessories.get(event.entityPlayer)
            .startImport()) return;
        String name = event.entityPlayer.getCommandSenderName();
        Baubles.importFile(
            event.entityPlayer,
            new File(event.playerDirectory, name + ".baub"),
            new File(event.playerDirectory, name + ".baubback"));
    }
}
