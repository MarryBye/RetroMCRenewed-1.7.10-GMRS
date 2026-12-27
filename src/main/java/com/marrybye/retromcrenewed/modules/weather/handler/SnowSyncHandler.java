package com.marrybye.retromcrenewed.modules.weather.handler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.PlayerManager;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.world.ChunkWatchEvent;

import com.marrybye.retromcrenewed.modules.weather.WeatherConfig;
import com.marrybye.retromcrenewed.modules.weather.WeatherModule;
import com.marrybye.retromcrenewed.modules.weather.network.OriginalBiomesMessage;
import com.marrybye.retromcrenewed.modules.weather.network.SnowChunkMessage;
import com.marrybye.retromcrenewed.modules.weather.network.SnowConfigSyncMessage;
import com.marrybye.retromcrenewed.modules.weather.network.WeatherNetwork;
import com.marrybye.retromcrenewed.modules.weather.world.ChangedBiomes;
import com.marrybye.retromcrenewed.modules.weather.world.SnowChunkStorage;
import com.marrybye.retromcrenewed.modules.weather.world.SnowLogging;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Synchronizes the visual snow map and the server gameplay configuration to clients. */
public class SnowSyncHandler {

    private static final Map<World, Set<Long>> PENDING_RESENDS = new WeakHashMap<World, Set<Long>>();

    private int sentConfigVersion = -1;

    /** Players on a LAN world follow option changes made by the host. */
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        int version = WeatherConfig.getConfigVersion();
        if (version == sentConfigVersion) {
            return;
        }
        sentConfigVersion = version;
        WeatherNetwork.INSTANCE.sendToAll(new SnowConfigSyncMessage(WeatherConfig.createSnapshot()));
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) event.player;
            WeatherNetwork.INSTANCE.sendTo(new SnowConfigSyncMessage(WeatherConfig.createSnapshot()), player);
            WeatherModule.LOG.debug("Sent server configuration snapshot to " + player.getCommandSenderName() + ".");
        }
    }

    @SubscribeEvent
    public void onChunkWatch(ChunkWatchEvent.Watch event) {
        sendChunk(event.player, event.chunk);
        OriginalBiomesMessage biomes = ChangedBiomes
            .describe(event.player.worldObj.getChunkFromChunkCoords(event.chunk.chunkXPos, event.chunk.chunkZPos));
        if (biomes != null) WeatherNetwork.INSTANCE.sendTo(biomes, event.player);
    }

    /** Another mod has changed the biome of a column. */
    public static void onBiomeChanged(World world, int x, int z, BiomeGenBase biome) {
        if (!(world instanceof WorldServer) || !ChangedBiomes.contains(biome)) return;
        OriginalBiomesMessage message = ChangedBiomes.describe(world.getChunkFromBlockCoords(x, z));
        if (message == null) return;
        for (EntityPlayerMP player : getWatchers(world, x >> 4, z >> 4))
            WeatherNetwork.INSTANCE.sendTo(message, player);
    }

    private static List<EntityPlayerMP> getWatchers(World world, int chunkX, int chunkZ) {
        PlayerManager manager = ((WorldServer) world).getPlayerManager();
        List<EntityPlayerMP> watchers = new ArrayList<>();
        for (EntityPlayer player : world.playerEntities) {
            if (player instanceof EntityPlayerMP watcher && manager.isPlayerWatchingChunk(watcher, chunkX, chunkZ))
                watchers.add(watcher);
        }
        return watchers;
    }

    @SubscribeEvent
    public void onChunkUnwatch(ChunkWatchEvent.UnWatch event) {
        if (event.player == null || event.player.worldObj == null) {
            return;
        }
        SnowChunkStorage.ChunkSnow snow = SnowChunkStorage
            .getChunk(event.player.worldObj.provider.dimensionId, event.chunk.chunkXPos, event.chunk.chunkZPos);
        if (snow == null || snow.isEmpty()) {
            return;
        }
        WeatherNetwork.INSTANCE
            .sendTo(new SnowChunkMessage(event.chunk.chunkXPos, event.chunk.chunkZPos, null, null), event.player);
    }

    /** Remembers a chunk whose snow map changed silently; see {@link #flushResends(World)}. */
    public static void queueResend(World world, int chunkX, int chunkZ) {
        Set<Long> pending = PENDING_RESENDS.get(world);
        if (pending == null) {
            pending = new HashSet<Long>();
            PENDING_RESENDS.put(world, pending);
        }
        pending.add(Long.valueOf(SnowLogging.chunkKey(chunkX, chunkZ)));
    }

    /**
     * Sends silently changed chunks to the players that already hold them. World generation covers a window that
     * reaches into the neighbouring chunks, and those may have been sent to a player long before.
     */
    public static void flushResends(World world) {
        Set<Long> pending = PENDING_RESENDS.remove(world);
        if (pending == null) {
            return;
        }
        for (Long chunkKey : pending) {
            resendChunk(
                world,
                SnowLogging.chunkXFromKey(chunkKey.longValue()),
                SnowLogging.chunkZFromKey(chunkKey.longValue()));
        }
    }

    private static void resendChunk(World world, int chunkX, int chunkZ) {
        if (!(world instanceof WorldServer)) {
            return;
        }
        for (EntityPlayerMP player : getWatchers(world, chunkX, chunkZ)) {
            sendChunk(player, new ChunkCoordIntPair(chunkX, chunkZ));
        }
    }

    private static void sendChunk(EntityPlayerMP player, ChunkCoordIntPair chunk) {
        if (player.worldObj == null) {
            return;
        }
        SnowChunkStorage.ChunkSnow snow = SnowChunkStorage
            .getChunk(player.worldObj.provider.dimensionId, chunk.chunkXPos, chunk.chunkZPos);
        if (snow == null || snow.isEmpty()) {
            return;
        }
        int[] packed = snow.toPackedArray();
        int size = packed.length;
        short[] positions = new short[size];
        byte[] layers = new byte[size];
        for (int i = 0; i < size; i++) {
            int value = packed[i];
            positions[i] = (short) (value >>> 4);
            layers[i] = (byte) (value & 15);
        }
        WeatherNetwork.INSTANCE
            .sendTo(new SnowChunkMessage(chunk.chunkXPos, chunk.chunkZPos, positions, layers), player);
    }
}
