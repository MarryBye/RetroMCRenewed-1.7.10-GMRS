package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import net.minecraft.item.ItemStack;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.api.info.OreDeposit;
import com.marrybye.retromcrenewed.api.info.OreDeposits;
import com.marrybye.retromcrenewed.modules.survey.DimensionSurvey;
import com.marrybye.retromcrenewed.modules.survey.KnownOres;
import com.marrybye.retromcrenewed.modules.survey.OreCount;
import com.marrybye.retromcrenewed.modules.survey.SurveyData;

/**
 * One ore in one dimension. What the server has counted in its chunks comes first; until it knows enough, the page
 * shows what the generators have declared.
 */
public final class OrePlace {

    private static final int[] SMOOTH = { 1, 2, 3, 2, 1 };
    /** Fewer blocks would draw needles instead of a line. */
    private static final int FEWEST_BLOCKS = 12;

    private final String name;
    public final List<ItemStack> blocks;
    public final int[] dimensions;
    public final List<OreDeposit> declared;
    private SurveyData shown;
    private double[] density = {};
    private int chunks;
    private List<BiomeGenBase> biomes = Collections.emptyList();

    private OrePlace(String name, List<ItemStack> blocks, int[] dimensions, List<OreDeposit> declared) {
        this.name = name;
        this.blocks = blocks;
        this.dimensions = dimensions;
        this.declared = declared;
    }

    /** Names like oreIron. The rock around the ore does not matter to those who look for it. */
    public static Set<String> getOreNames(Collection<ItemStack> blocks) {
        Set<String> names = new TreeSet<>();
        for (ItemStack block : blocks) if (block != null && block.getItem() != null)
            for (int id : OreDictionary.getOreIDs(block)) if (OreDictionary.getOreName(id)
                .startsWith("ore")) names.add(OreDictionary.getOreName(id));
        return names;
    }

    private static String nameOf(ItemStack block) {
        Set<String> names = getOreNames(Collections.singletonList(block));
        return names.isEmpty() ? block.getUnlocalizedName() + "@" + block.getItemDamage()
            : names.iterator()
                .next();
    }

    private static List<OreCount> getCounts(DimensionSurvey survey, String name) {
        List<OreCount> counts = new ArrayList<>();
        for (OreCount count : survey.getOres()) {
            ItemStack stack = new ItemStack(count.block, 1, count.meta);
            if (stack.getItem() != null && nameOf(stack).equals(name)) counts.add(count);
        }
        return counts;
    }

    public static List<OrePlace> getAll() {
        List<OreDeposit> deposits = OreDeposits.getAll();
        Map<String, List<OreDeposit>> declared = new LinkedHashMap<>();
        for (OreDeposit deposit : deposits) for (ItemStack block : deposit.getBlocks()) {
            if (block == null || block.getItem() == null) continue;
            declared.computeIfAbsent(nameOf(block), key -> new ArrayList<>())
                .add(deposit);
            break;
        }
        List<OrePlace> places = new ArrayList<>();
        Map<String, Set<Integer>> known = new LinkedHashMap<>();
        for (DimensionSurvey survey : KnownOres.get()
            .getAll()) {
            if (!survey.isEnough()) continue;
            Map<String, List<ItemStack>> found = new LinkedHashMap<>();
            Map<String, Integer> totals = new LinkedHashMap<>();
            for (OreCount count : survey.getOres()) {
                ItemStack stack = new ItemStack(count.block, 1, count.meta);
                if (stack.getItem() == null) continue;
                found.computeIfAbsent(nameOf(stack), key -> new ArrayList<>())
                    .add(stack);
                totals.merge(nameOf(stack), count.getTotal(), Integer::sum);
            }
            found.forEach((name, blocks) -> {
                if (totals.get(name) < FEWEST_BLOCKS) return;
                known.computeIfAbsent(name, key -> new TreeSet<>())
                    .add(survey.dimension);
                places.add(
                    new OrePlace(
                        name,
                        blocks,
                        new int[] { survey.dimension },
                        inDimension(declared.getOrDefault(name, Collections.emptyList()), survey.dimension)));
            });
        }
        declared.forEach((name, all) -> {
            // Those with the same dimensions belong on one page.
            Map<List<Integer>, List<OreDeposit>> groups = new LinkedHashMap<>();
            for (OreDeposit deposit : all) {
                List<Integer> left = new ArrayList<>();
                for (int dimension : deposit.getDimensions()) if (!known.getOrDefault(name, Collections.emptySet())
                    .contains(dimension)) left.add(dimension);
                if (!left.isEmpty()) groups.computeIfAbsent(left, key -> new ArrayList<>())
                    .add(deposit);
            }
            groups.forEach((dimensions, group) -> {
                Map<Object, ItemStack> blocks = new LinkedHashMap<>();
                for (OreDeposit deposit : group) for (ItemStack block : deposit.getBlocks())
                    if (block != null && block.getItem() != null) blocks.putIfAbsent(LootTally.kindOf(block), block);
                places.add(
                    new OrePlace(
                        name,
                        new ArrayList<>(blocks.values()),
                        dimensions.stream()
                            .mapToInt(Integer::intValue)
                            .toArray(),
                        group));
            });
        });
        return places;
    }

    private static List<OreDeposit> inDimension(List<OreDeposit> deposits, int dimension) {
        List<OreDeposit> here = new ArrayList<>();
        for (OreDeposit deposit : deposits)
            for (int id : deposit.getDimensions()) if (id == dimension) here.add(deposit);
        return here;
    }

    /** What all pages together depend on: if it changes, there are other pages. */
    public static Set<String> getKnownNames() {
        Set<String> names = new TreeSet<>();
        for (DimensionSurvey survey : KnownOres.get()
            .getAll())
            if (survey.isEnough())
                for (OreCount count : survey.getOres()) if (count.getTotal() >= FEWEST_BLOCKS) names.add(
                    survey.dimension + " "
                        + net.minecraft.block.Block.blockRegistry.getNameForObject(count.block)
                        + count.meta);
        return names;
    }

    /** The server goes on counting while the page is there. */
    private void refresh() {
        SurveyData data = KnownOres.get();
        if (data == this.shown) return;
        this.shown = data;
        this.chunks = 0;
        for (DimensionSurvey survey : data.getAll()) {
            if (this.dimensions.length != 1 || survey.dimension != this.dimensions[0] || !survey.isEnough()) continue;
            List<OreCount> counts = getCounts(survey, this.name);
            int total = 0;
            for (OreCount count : counts) total += count.getTotal();
            if (total < FEWEST_BLOCKS) continue;
            this.chunks = survey.getChunks();
            double[] sum = new double[OreCount.HEIGHTS];
            for (OreCount count : counts)
                for (int y = 0; y < sum.length; y++) sum[y] += (double) count.byHeight[y] / this.chunks;
            this.density = smooth(sum);
            this.biomes = new ArrayList<>();
            for (int id : survey.findBiomes(counts)) {
                BiomeGenBase biome = BiomeGenBase.getBiome(id);
                if (biome != null) this.biomes.add(biome);
            }
            return;
        }
        this.density = declare(this.declared);
        this.biomes = new ArrayList<>();
        for (OreDeposit deposit : this.declared) {
            if (deposit.getBiomes() == null) {
                this.biomes.clear();
                return;
            }
            for (BiomeGenBase biome : Places.getBiomes(deposit.getDimensions()[0], deposit.getBiomes()))
                if (!this.biomes.contains(biome)) this.biomes.add(biome);
        }
    }

    static double[] smooth(double[] values) {
        double[] smooth = new double[values.length];
        int reach = SMOOTH.length / 2;
        for (int y = 0; y < values.length; y++) {
            double sum = 0;
            int weights = 0;
            for (int i = 0; i < SMOOTH.length; i++) {
                int at = y + i - reach;
                if (at < 0 || at >= values.length) continue;
                sum += values[at] * SMOOTH[i];
                weights += SMOOTH[i];
            }
            smooth[y] = sum / weights;
        }
        return smooth;
    }

    /** Blocks at each height of a chunk, as far as the declarations tell. */
    static double[] declare(Collection<OreDeposit> deposits) {
        double[] density = new double[OreCount.HEIGHTS];
        for (OreDeposit deposit : deposits) {
            double all = 0;
            for (int y = 0; y < density.length; y++) all += deposit.getShare(y);
            if (all == 0) continue;
            double blocks = Math.max(1.0E-6D, deposit.getVeins()) * Math.max(1, deposit.getSize());
            for (int y = 0; y < density.length; y++) density[y] += blocks * deposit.getShare(y) / all;
        }
        return density;
    }

    /** Blocks of the ore at each height of a chunk. */
    public double[] getDensity() {
        this.refresh();
        return this.density;
    }

    /** How many chunks the numbers are from, 0 if they are only declared. */
    public int getChunks() {
        this.refresh();
        return this.chunks;
    }

    /** Empty if it is in all of them. */
    public List<BiomeGenBase> getBiomes() {
        this.refresh();
        return this.biomes;
    }
}
