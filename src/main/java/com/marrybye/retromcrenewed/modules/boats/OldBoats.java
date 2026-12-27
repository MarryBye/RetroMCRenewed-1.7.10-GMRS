package com.marrybye.retromcrenewed.modules.boats;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

import com.marrybye.retromcrenewed.common.registry.BoatWoods;
import com.marrybye.retromcrenewed.modules.boats.entity.EntityModernBoat;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Turns the boats of 1.7.10 into the ones of 26.4, wherever they come from: old worlds, dispensers, commands. */
public final class OldBoats {

    /** The lists of the world must not change while it adds the entities of a chunk, so they wait for the next tick. */
    private final List<EntityBoat> waiting = new ArrayList<>();

    @SubscribeEvent
    public void onJoin(EntityJoinWorldEvent event) {
        // Boats of other mods are subclasses and stay.
        if (BoatsConfig.replaceOldBoats && !event.world.isRemote && event.entity.getClass() == EntityBoat.class)
            this.waiting.add((EntityBoat) event.entity);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.START || this.waiting.isEmpty()) return;
        List<EntityBoat> boats = new ArrayList<>(this.waiting);
        this.waiting.clear();
        for (EntityBoat old : boats) {
            if (!old.isDead) replace(old);
        }
    }

    private static void replace(EntityBoat old) {
        EntityModernBoat boat = EntityModernBoat.create(old.worldObj, BoatWoods.oak(), false);
        // The bow of the old one points along the x axis.
        boat.setLocationAndAngles(old.posX, old.boundingBox.minY, old.posZ, old.rotationYaw + 90, 0);
        Entity rider = old.riddenByEntity;
        if (rider != null) rider.mountEntity(null);
        old.setDead();
        old.worldObj.spawnEntityInWorld(boat);
        if (rider != null) rider.mountEntity(boat);
    }
}
