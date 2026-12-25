package com.marrybye.retromcrenewed.modules.nether;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * A player who goes back through a portal comes out of the one they went into, even if another one is nearer. The idea
 * is that of the mod Nether Portal Fix.
 */
public final class ReturnPortals {

    private static final String KEY = "retromcrenewed.portals";
    private static final int INT_ARRAY = 11;
    /** Portals that are nearer than this are the same one. */
    private static final int SAME = 4 * 4;
    private static final int MAX = 64;
    /** A player who is moved to another world later than this did not use the portal. */
    private static final int FRESH = 20;

    /** The portal a player stands in: dimension, place and time. */
    private static final Map<EntityPlayer, long[]> ENTERED = new WeakHashMap<>();

    private ReturnPortals() {}

    public static void enter(EntityPlayer player, World world, int x, int y, int z) {
        ENTERED.put(player, new long[] { world.provider.dimensionId, x, y, z, getTime() });
    }

    private static long getTime() {
        return MinecraftServer.getServer()
            .getTickCounter();
    }

    private static long[] getEntered(EntityPlayer player) {
        long[] entered = ENTERED.get(player);
        return entered == null || getTime() - entered[4] > FRESH ? null : entered;
    }

    private static NBTTagList getList(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        // Forge keeps this part through deaths.
        NBTTagCompound kept = data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        data.setTag(EntityPlayer.PERSISTED_NBT_TAG, kept);
        NBTTagList list = kept.getTagList(KEY, INT_ARRAY);
        kept.setTag(KEY, list);
        return list;
    }

    /** Each entry: dimension and place of a portal, and of the one it leads to. */
    private static boolean isFrom(int[] entry, long dimension, long x, long y, long z) {
        long distanceX = entry[1] - x;
        long distanceY = entry[2] - y;
        long distanceZ = entry[3] - z;
        return entry[0] == dimension && distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ <= SAME;
    }

    /** The lowest block of the portal in this world that the player came from, or null. */
    public static ChunkCoordinates find(EntityPlayer player, World world) {
        long[] entered = getEntered(player);
        if (entered == null) return null;
        NBTTagList list = getList(player);
        for (int i = list.tagCount() - 1; i >= 0; i--) {
            int[] entry = list.func_150306_c(i);
            if (entry[4] != world.provider.dimensionId
                || !isFrom(entry, entered[0], entered[1], entered[2], entered[3])) continue;
            int y = entry[6];
            if (world.getBlock(entry[5], y, entry[7]) != Blocks.portal) return null;
            while (world.getBlock(entry[5], y - 1, entry[7]) == Blocks.portal) y--;
            return new ChunkCoordinates(entry[5], y, entry[7]);
        }
        return null;
    }

    /** The player has just come out of a portal in this world. */
    public static void remember(EntityPlayer player, World world) {
        long[] entered = getEntered(player);
        if (entered == null) return;
        ENTERED.remove(player);
        int x = MathHelper.floor_double(player.posX);
        int y = MathHelper.floor_double(player.posY);
        int z = MathHelper.floor_double(player.posZ);
        int dimension = world.provider.dimensionId;
        NBTTagList list = getList(player);
        for (int i = list.tagCount() - 1; i >= 0; i--)
            if (isFrom(list.func_150306_c(i), dimension, x, y, z) || i >= MAX) list.removeTag(i);
        list.appendTag(
            new NBTTagIntArray(
                new int[] { dimension, x, y, z, (int) entered[0], (int) entered[1], (int) entered[2],
                    (int) entered[3] }));
    }
}
