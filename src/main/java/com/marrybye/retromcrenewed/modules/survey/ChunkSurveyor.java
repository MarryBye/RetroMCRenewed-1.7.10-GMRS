package com.marrybye.retromcrenewed.modules.survey;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.event.world.ChunkEvent;

import org.apache.logging.log4j.LogManager;

import com.marrybye.retromcrenewed.api.info.OreDeposit;
import com.marrybye.retromcrenewed.api.info.OreDeposits;
import com.marrybye.retromcrenewed.common.config.CacheFiles;
import com.marrybye.retromcrenewed.common.world.ChunkBiomes;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Counts the ores of chunks that the server has made. So the heights of all ores are known, whatever mod they belong to
 * and however it generates them. For all other blocks it remembers in which biomes they are.
 */
public final class ChunkSurveyor {

    /** Some mods still work at a chunk for a while after it is there. */
    private static final int DELAY = 100;
    private static final int CHUNKS_PER_TICK = 4;
    private static final int CHECK_TICKS = 200;
    /** Players get the numbers again when there are this many times as many chunks. */
    private static final double NEWS = 1.25D;

    private static final class Waiting {

        final World world;
        final int x;
        final int z;
        final long time;

        Waiting(World world, int x, int z, long time) {
            this.world = world;
            this.x = x;
            this.z = z;
            this.time = time;
        }
    }

    private final Deque<Waiting> queue = new ArrayDeque<>();
    private final Set<Long> queued = new HashSet<>();
    private SurveyData data;
    private OreBlocks ores;
    private File file;
    private long ticks;
    private int sentChunks;
    private int savedChunks;

    void start(MinecraftServer server) {
        this.ores = new OreBlocks();
        this.file = CacheFiles.get("survey/" + getSignature(server.worldServers[0]) + ".dat");
        this.data = load(this.file);
        this.sentChunks = this.savedChunks = this.data.getChunks();
    }

    void stop() {
        this.save();
        this.data = null;
        this.queue.clear();
        this.queued.clear();
    }

    /** The same mods with the same ores make the same ground in every world, so new worlds know it from the start. */
    private static String getSignature(World world) {
        StringBuilder text = new StringBuilder(
            world.getWorldInfo()
                .getTerrainType()
                .getWorldTypeName());
        for (ModContainer mod : Loader.instance()
            .getActiveModList())
            text.append(mod.getModId())
                .append(mod.getVersion());
        for (OreDeposit deposit : OreDeposits.getAll()) text.append(deposit)
            .append(deposit.getShape())
            .append(deposit.getVeins())
            .append(deposit.getSize());
        long hash = 7;
        for (int i = 0; i < text.length(); i++) hash = hash * 1099511628211L + text.charAt(i);
        return Long.toHexString(hash);
    }

    private static SurveyData load(File file) {
        if (file.isFile()) try (FileInputStream in = new FileInputStream(file)) {
            return SurveyData.read(CompressedStreamTools.readCompressed(in));
        } catch (IOException | RuntimeException e) {
            LogManager.getLogger("RetroMC Renewed")
                .warn("The counted ores in {} cannot be read and are counted again", file, e);
        }
        return new SurveyData();
    }

    private void save() {
        if (this.data == null || this.data.getChunks() == this.savedChunks) return;
        try (FileOutputStream out = new FileOutputStream(this.file)) {
            CompressedStreamTools.writeCompressed(this.data.write(true), out);
            this.savedChunks = this.data.getChunks();
        } catch (IOException e) {
            LogManager.getLogger("RetroMC Renewed")
                .warn("The counted ores cannot be saved", e);
        }
    }

    @SubscribeEvent
    public void onPopulated(PopulateChunkEvent.Post event) {
        // Each chunk also gets things from those to the north and west of it.
        for (int x = 0; x <= 1; x++)
            for (int z = 0; z <= 1; z++) add(event.world, event.chunkX + x, event.chunkZ + z, DELAY);
    }

    @SubscribeEvent
    public void onLoaded(ChunkEvent.Load event) {
        Chunk chunk = event.getChunk();
        if (chunk.isTerrainPopulated) add(event.world, chunk.xPosition, chunk.zPosition, DELAY);
    }

    private void add(World world, int x, int z, int delay) {
        if (world.isRemote || !SurveyConfig.enabled || !(world instanceof WorldServer)) return;
        long key = getKey(world, x, z);
        // While the first world is made, the counting has not started yet.
        if (this.data != null) {
            DimensionSurvey survey = this.data.get(world.provider.dimensionId);
            if (survey.chunks >= DimensionSurvey.MOST_CHUNKS || survey.seen.contains(key)) return;
        }
        if (this.queued.add(key)) this.queue.add(new Waiting(world, x, z, this.ticks + delay));
    }

    /** Chunks of other seeds are other chunks. */
    private static long getKey(World world, int x, int z) {
        long key = world.getSeed() * 31 + world.provider.dimensionId;
        key = (key ^ x) * 0x9E3779B97F4A7C15L;
        key = (key ^ key >>> 29 ^ z) * 0xBF58476D1CE4E5B9L;
        return key ^ key >>> 32;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || this.data == null) return;
        this.ticks++;
        for (int i = 0; i < CHUNKS_PER_TICK && !this.queue.isEmpty() && this.queue.peek().time <= this.ticks; i++) {
            Waiting next = this.queue.poll();
            long key = getKey(next.world, next.x, next.z);
            this.queued.remove(key);
            if (isDone(next.world, next.x, next.z)) this.count(next, key);
        }
        if (this.ticks % CHECK_TICKS != 0) return;
        int chunks = this.data.getChunks();
        if (chunks < Math.max(DimensionSurvey.LEAST_CHUNKS, this.sentChunks * NEWS)) return;
        this.sentChunks = chunks;
        this.save();
        SurveyNetwork.sendToAll(this.data);
    }

    @SubscribeEvent
    public void onLogin(PlayerLoggedInEvent event) {
        if (this.data != null && event.player instanceof EntityPlayerMP player) SurveyNetwork.send(this.data, player);
    }

    /** Whether everything that generates in this chunk is there. */
    private static boolean isDone(World world, int x, int z) {
        for (int dx = -1; dx <= 0; dx++) for (int dz = -1; dz <= 0; dz++) if (!world.getChunkProvider()
            .chunkExists(x + dx, z + dz) || !world.getChunkFromChunkCoords(x + dx, z + dz).isTerrainPopulated)
            return false;
        return true;
    }

    /** Null for blocks that have no item or are different in every place. */
    private static BlockCount getCount(DimensionSurvey survey, Waiting place, Block block, int x, int y, int z) {
        if (Item.getItemFromBlock(block) == null) return null;
        try {
            int damage = block.getDamageValue(place.world, place.x * 16 + x, y, place.z * 16 + z);
            return survey.getBlock(block, damage);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private void count(Waiting place, long key) {
        DimensionSurvey survey = this.data.get(place.world.provider.dimensionId);
        if (survey.chunks >= DimensionSurvey.MOST_CHUNKS || !survey.seen.add(key)) return;
        Chunk chunk = place.world.getChunkFromChunkCoords(place.x, place.z);
        survey.chunks++;
        int[] biomes = new int[256];
        for (int i = 0; i < biomes.length; i++) {
            biomes[i] = ChunkBiomes.get(chunk, i).biomeID;
            survey.columns.merge(biomes[i], 1, Integer::sum);
        }
        Set<BlockCount> met = new HashSet<>();
        // The damage values of the items, by block and metadata.
        Map<Integer, BlockCount> known = new HashMap<>();
        for (ExtendedBlockStorage part : chunk.getBlockStorageArray()) {
            if (part == null || part.isEmpty()) continue;
            BlockCount last = null;
            int lastKind = -1;
            for (int i = 0; i < 4096; i++) {
                int x = i & 15;
                int y = i >> 8;
                int z = i >> 4 & 15;
                Block block = part.getBlockByExtId(x, y, z);
                if (block == Blocks.air || block == Blocks.stone || block == Blocks.bedrock) continue;
                int meta = part.getExtBlockMetadata(x, y, z);
                int height = part.getYLocation() + y;
                if (!this.ores.isOre(block, meta)) {
                    int kind = Block.getIdFromBlock(block) << 4 | meta;
                    if (kind != lastKind) {
                        lastKind = kind;
                        last = known.get(kind);
                        if (last == null && !known.containsKey(kind)) {
                            last = getCount(survey, place, block, x, height, z);
                            known.put(kind, last);
                        }
                    }
                    if (last == null) continue;
                    last.add(height, biomes[z << 4 | x]);
                    if (met.add(last)) last.chunks++;
                    continue;
                }
                int damage = this.ores.getDamage(place.world, block, meta, place.x * 16 + x, height, place.z * 16 + z);
                survey.getOre(OreBlocks.getUnlit(block), damage)
                    .add(height, biomes[z << 4 | x]);
            }
        }
    }
}
