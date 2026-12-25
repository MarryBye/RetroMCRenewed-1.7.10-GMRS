package com.marrybye.retromcrenewed.modules.accessories.client;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.modules.accessories.AccessoriesConfig;
import com.marrybye.retromcrenewed.modules.accessories.CarriedLight;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Shows the light of the lanterns that players carry. The dynamic lights of Angelica ask for it in
 * {@code DynamicLightsMixin}; without them this puts shining air next to the players, only into the world of the
 * client.
 */
public final class LanternLights {

    private static final ModuleLogger LOG = new ModuleLogger("accessories", () -> false);
    private static final int INTERVAL = 2;

    private static Method areLightsEnabled;
    private static boolean lookedUp;

    private final Map<EntityPlayer, ChunkCoordinates> places = new HashMap<>();
    private World world;
    private int ticks;

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ++this.ticks % INTERVAL != 0) return;
        World now = Minecraft.getMinecraft().theWorld;
        if (now != this.world) this.places.clear();
        this.world = now;
        if (now == null) return;
        boolean shown = AccessoriesConfig.lanternLight && !hasSmoothLights();
        for (Object entity : now.playerEntities) {
            EntityPlayer player = (EntityPlayer) entity;
            int light = shown ? CarriedLight.getLight(player) : 0;
            if (light > 0) this.move(player, light);
        }
        for (Iterator<Map.Entry<EntityPlayer, ChunkCoordinates>> left = this.places.entrySet()
            .iterator(); left.hasNext();) {
            Map.Entry<EntityPlayer, ChunkCoordinates> entry = left.next();
            if (shown && now.playerEntities.contains(entry.getKey()) && CarriedLight.getLight(entry.getKey()) > 0)
                continue;
            left.remove();
            this.putOut(entry.getValue());
        }
    }

    private void move(EntityPlayer player, int light) {
        ChunkCoordinates old = this.places.get(player);
        ChunkCoordinates place = new ChunkCoordinates(
            MathHelper.floor_double(player.posX),
            MathHelper.floor_double(player.boundingBox.minY + 1),
            MathHelper.floor_double(player.posZ));
        Block block = this.world.getBlock(place.posX, place.posY, place.posZ);
        // Inside of water and plants the last place goes on shining.
        if (block.getMaterial() != Material.air) return;
        boolean lit = block == CarriedLight.block
            && this.world.getBlockMetadata(place.posX, place.posY, place.posZ) >= light;
        // The new one first, so that it never gets dark between them.
        if (!lit) this.world.setBlock(place.posX, place.posY, place.posZ, CarriedLight.block, light, 2);
        this.places.put(player, place);
        if (old != null && !old.equals(place)) this.putOut(old);
    }

    /** Unless another player stands there. */
    private void putOut(ChunkCoordinates place) {
        if (this.places.containsValue(place)
            || this.world.getBlock(place.posX, place.posY, place.posZ) != CarriedLight.block) return;
        this.world.setBlock(place.posX, place.posY, place.posZ, Blocks.air, 0, 2);
    }

    /** Whether the dynamic lights of Angelica are on. */
    private static boolean hasSmoothLights() {
        if (!lookedUp) {
            lookedUp = true;
            try {
                if (Loader.isModLoaded("angelica")) {
                    areLightsEnabled = Class.forName("com.gtnewhorizons.angelica.dynamiclights.DynamicLights")
                        .getMethod("isEnabled");
                }
            } catch (ReflectiveOperationException e) {
                LOG.error("Cannot use the dynamic lights of Angelica", e);
            }
        }
        try {
            return areLightsEnabled != null && (Boolean) areLightsEnabled.invoke(null);
        } catch (ReflectiveOperationException e) {
            areLightsEnabled = null;
            LOG.error("Cannot use the dynamic lights of Angelica", e);
            return false;
        }
    }
}
