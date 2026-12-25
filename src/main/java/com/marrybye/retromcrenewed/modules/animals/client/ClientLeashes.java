package com.marrybye.retromcrenewed.modules.animals.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.leash.ILeashed;
import com.marrybye.retromcrenewed.common.leash.Leashes;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Who holds which leash. The message can come before the holder is there, and a holder that was too far away comes back
 * as
 * another object; 1.7.10 forgets the leash then.
 */
public final class ClientLeashes {

    private static final Map<Integer, Integer> HOLDERS = new HashMap<>();
    private static World world;

    public static void onAttach(World inWorld, int leashed, int holder) {
        if (world != inWorld) HOLDERS.clear();
        world = inWorld;
        if (holder >= 0) HOLDERS.put(leashed, holder);
        else {
            HOLDERS.remove(leashed);
            set(world.getEntityByID(leashed), null);
        }
    }

    private static void set(Entity leashed, Entity holder) {
        if (leashed == null || Leashes.getHolder(leashed) == holder) return;
        if (leashed instanceof ILeashed other) Leashes.setClientHolder(other, holder);
        else if (leashed instanceof EntityLiving living) {
            if (holder == null) living.clearLeashed(false, false);
            else living.setLeashedToEntity(holder, false);
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || HOLDERS.isEmpty()) return;
        if (world != Minecraft.getMinecraft().theWorld) {
            HOLDERS.clear();
            world = null;
            return;
        }
        for (Map.Entry<Integer, Integer> entry : HOLDERS.entrySet()) {
            Entity holder = world.getEntityByID(entry.getValue());
            if (holder != null) set(world.getEntityByID(entry.getKey()), holder);
        }
    }
}
