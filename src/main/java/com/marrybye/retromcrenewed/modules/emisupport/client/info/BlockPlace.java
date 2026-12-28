package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.modules.survey.BlockCount;
import com.marrybye.retromcrenewed.modules.survey.DimensionSurvey;
import com.marrybye.retromcrenewed.modules.survey.KnownOres;

/** Where a block that is no ore was found, in all dimensions. */
public final class BlockPlace {

    /** What was found in one of them. */
    public static final class Part {

        public final int dimension;
        /** Empty if it is in all of them. */
        public final List<BiomeGenBase> biomes = new ArrayList<>();
        public final int minY;
        public final int maxY;
        /** One of this many chunks has it. */
        public final double rarity;

        private Part(DimensionSurvey survey, BlockCount count) {
            this.dimension = survey.dimension;
            this.minY = count.getMinY();
            this.maxY = count.getMaxY();
            this.rarity = (double) survey.getChunks() / count.getChunks();
            for (int id : survey.findBiomes(count)) {
                BiomeGenBase biome = BiomeGenBase.getBiome(id);
                if (biome != null) this.biomes.add(biome);
            }
        }
    }

    public final ItemStack block;
    public final List<Part> parts = new ArrayList<>();

    private BlockPlace(ItemStack block) {
        this.block = block;
    }

    public static List<BlockPlace> getAll() {
        Map<Object, BlockPlace> places = new LinkedHashMap<>();
        for (DimensionSurvey survey : KnownOres.get()
            .getAll()) {
            if (!survey.isEnough()) continue;
            for (BlockCount count : survey.getBlocks()) {
                ItemStack stack = new ItemStack(count.block, 1, count.damage);
                if (!count.isNatural() || stack.getItem() == null || count.block == Blocks.water) continue;
                places.computeIfAbsent(LootTally.kindOf(stack), key -> new BlockPlace(stack)).parts
                    .add(new Part(survey, count));
            }
        }
        return new ArrayList<>(places.values());
    }

    /** What all pages together depend on. */
    public static Set<String> getKnownNames() {
        Set<String> names = new TreeSet<>();
        for (DimensionSurvey survey : KnownOres.get()
            .getAll())
            if (survey.isEnough()) for (BlockCount count : survey.getBlocks()) if (count.isNatural())
                names.add(survey.dimension + " " + Block.blockRegistry.getNameForObject(count.block) + count.damage);
        return names;
    }
}
