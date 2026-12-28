package com.marrybye.retromcrenewed.modules.survey;

import java.util.Collection;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;

/** The surveys of all dimensions, and how they are saved and sent. */
public final class SurveyData {

    private final Map<Integer, DimensionSurvey> dimensions = new TreeMap<>();

    public DimensionSurvey get(int dimension) {
        return this.dimensions.computeIfAbsent(dimension, DimensionSurvey::new);
    }

    public Collection<DimensionSurvey> getAll() {
        return this.dimensions.values();
    }

    int getChunks() {
        int chunks = 0;
        for (DimensionSurvey survey : this.dimensions.values()) chunks += survey.chunks;
        return chunks;
    }

    /** @param withSeen whether to go on counting later, which players do not need */
    NBTTagCompound write(boolean withSeen) {
        NBTTagList list = new NBTTagList();
        for (DimensionSurvey survey : this.dimensions.values()) {
            if (survey.chunks == 0) continue;
            NBTTagCompound tag = new NBTTagCompound();
            tag.setInteger("id", survey.dimension);
            tag.setInteger("chunks", survey.chunks);
            tag.setIntArray("columns", flatten(survey.columns));
            NBTTagList ores = new NBTTagList();
            for (OreCount count : survey.getOres()) {
                String name = Block.blockRegistry.getNameForObject(count.block);
                if (name == null) continue;
                NBTTagCompound ore = new NBTTagCompound();
                ore.setString("block", name);
                ore.setInteger("meta", count.meta);
                ore.setIntArray("heights", count.byHeight);
                ore.setIntArray("biomes", flatten(count.byBiome));
                ores.appendTag(ore);
            }
            tag.setTag("ores", ores);
            NBTTagList blocks = new NBTTagList();
            for (BlockCount count : survey.getBlocks()) {
                String name = Block.blockRegistry.getNameForObject(count.block);
                // Players only need to know what is really there.
                if (name == null || !withSeen && !count.isNatural()) continue;
                NBTTagCompound block = new NBTTagCompound();
                block.setString("block", name);
                block.setIntArray("numbers", new int[] { count.damage, count.chunks, count.minY, count.maxY });
                block.setIntArray("biomes", flatten(count.byBiome));
                blocks.appendTag(block);
            }
            tag.setTag("blocks", blocks);
            if (withSeen) {
                int[] seen = new int[survey.seen.size() * 2];
                int i = 0;
                for (long chunk : survey.seen) {
                    seen[i++] = (int) (chunk >>> 32);
                    seen[i++] = (int) chunk;
                }
                tag.setIntArray("seen", seen);
            }
            list.appendTag(tag);
        }
        NBTTagCompound root = new NBTTagCompound();
        root.setTag("dimensions", list);
        return root;
    }

    static SurveyData read(NBTTagCompound root) {
        SurveyData data = new SurveyData();
        NBTTagList list = root.getTagList("dimensions", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            DimensionSurvey survey = data.get(tag.getInteger("id"));
            survey.chunks = tag.getInteger("chunks");
            unflatten(tag.getIntArray("columns"), survey.columns);
            NBTTagList ores = tag.getTagList("ores", Constants.NBT.TAG_COMPOUND);
            for (int k = 0; k < ores.tagCount(); k++) {
                NBTTagCompound ore = ores.getCompoundTagAt(k);
                // The block of a mod that is gone.
                if (!Block.blockRegistry.containsKey(ore.getString("block"))) continue;
                OreCount count = new OreCount(
                    (Block) Block.blockRegistry.getObject(ore.getString("block")),
                    ore.getInteger("meta"),
                    ore.getIntArray("heights"));
                unflatten(ore.getIntArray("biomes"), count.byBiome);
                survey.put(count);
            }
            NBTTagList blocks = tag.getTagList("blocks", Constants.NBT.TAG_COMPOUND);
            for (int k = 0; k < blocks.tagCount(); k++) {
                NBTTagCompound block = blocks.getCompoundTagAt(k);
                int[] numbers = block.getIntArray("numbers");
                if (numbers.length < 4 || !Block.blockRegistry.containsKey(block.getString("block"))) continue;
                BlockCount count = survey
                    .getBlock((Block) Block.blockRegistry.getObject(block.getString("block")), numbers[0]);
                count.chunks = numbers[1];
                count.minY = numbers[2];
                count.maxY = numbers[3];
                unflatten(block.getIntArray("biomes"), count.byBiome);
            }
            int[] seen = tag.getIntArray("seen");
            for (int k = 0; k + 1 < seen.length; k += 2)
                survey.seen.add((long) seen[k] << 32 | seen[k + 1] & 0xFFFFFFFFL);
        }
        return data;
    }

    private static int[] flatten(Map<Integer, Integer> map) {
        int[] flat = new int[map.size() * 2];
        int i = 0;
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            flat[i++] = entry.getKey();
            flat[i++] = entry.getValue();
        }
        return flat;
    }

    private static void unflatten(int[] flat, Map<Integer, Integer> map) {
        for (int i = 0; i + 1 < flat.length; i += 2) map.put(flat[i], flat[i + 1]);
    }
}
