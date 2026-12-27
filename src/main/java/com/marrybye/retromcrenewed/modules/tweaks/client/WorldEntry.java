package com.marrybye.retromcrenewed.modules.tweaks.client;

import java.util.function.BiPredicate;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiDownloadTerrain;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.modules.tweaks.TweaksConfig;
import com.marrybye.retromcrenewed.modules.tweaks.TweaksModule;

/**
 * LevelLoadTracker of 26.4: who enters a world sees the loading screen and does not move until the land below them has
 * arrived. 1.7.10 lets the player in as soon as their position is known. The first chunks of a new world need longer
 * than that, so the player sank into the ground meanwhile.
 */
public final class WorldEntry {

    /** CLIENT_WAIT_TIMEOUT_MS */
    private static final long LONGEST_WAIT = 30_000;
    private static final int WORLD_HEIGHT = 256;

    private static EntityPlayer waiting;
    private static long waitsUntil;

    private WorldEntry() {}

    /** The position of the player is known. @return whether they have to wait */
    public static boolean begin(EntityPlayer player) {
        waiting = null;
        if (!TweaksConfig.isWaitForLand() || canEnter(player)) return false;
        waiting = player;
        waitsUntil = Minecraft.getSystemTime() + LONGEST_WAIT;
        return true;
    }

    public static boolean holds(Entity player) {
        return waiting == player;
    }

    /** Every tick, also while the player does nothing. */
    static void update() {
        if (waiting == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        // Another world, or none.
        if (mc.thePlayer != waiting) {
            waiting = null;
            return;
        }
        boolean isLate = Minecraft.getSystemTime() > waitsUntil;
        if (!isLate && !canEnter(waiting)) return;
        if (isLate) TweaksModule.LOG.warn("The land did not arrive in time, the player enters the world anyway");
        waiting = null;
        if (mc.currentScreen instanceof GuiDownloadTerrain) mc.displayGuiScreen(null);
    }

    private static boolean canEnter(EntityPlayer player) {
        if (!player.isEntityAlive() || player.posY < 0 || player.posY >= WORLD_HEIGHT) return true;
        return hasLand(player.boundingBox, (x, z) -> player.worldObj.getChunkFromChunkCoords(x, z).isChunkLoaded);
    }

    /** Whether all chunks are there that the box touches. */
    static boolean hasLand(AxisAlignedBB box, BiPredicate<Integer, Integer> isLoaded) {
        for (int x = MathHelper.floor_double(box.minX) >> 4; x <= MathHelper.floor_double(box.maxX) >> 4; x++) {
            for (int z = MathHelper.floor_double(box.minZ) >> 4; z <= MathHelper.floor_double(box.maxZ) >> 4; z++) {
                if (!isLoaded.test(x, z)) return false;
            }
        }
        return true;
    }
}
