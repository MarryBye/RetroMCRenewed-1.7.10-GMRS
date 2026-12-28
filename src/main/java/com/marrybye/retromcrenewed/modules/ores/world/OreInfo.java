package com.marrybye.retromcrenewed.modules.ores.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.DimensionManager;

import com.marrybye.retromcrenewed.api.info.OreDeposit;
import com.marrybye.retromcrenewed.api.info.OreDeposits;
import com.marrybye.retromcrenewed.modules.ores.Ores;
import com.marrybye.retromcrenewed.modules.ores.config.OresConfig;
import com.marrybye.retromcrenewed.modules.ores.config.VeinType;
import com.marrybye.retromcrenewed.modules.ores.ore.HostRock;
import com.marrybye.retromcrenewed.modules.ores.ore.Ore;

/** Tells others where the ores of this module are, with the options as they are now. */
public final class OreInfo {

    private static final int NETHER = -1;
    private static final int END = 1;

    private OreInfo() {}

    public static void register() {
        OreDeposits.add(OreInfo::getOwnVeins);
        OreDeposits.addChange(OreInfo::getReplacement);
    }

    /** Dimensions in which an ore has the same heights and rocks make one deposit. */
    private static List<OreDeposit> getOwnVeins() {
        List<OreDeposit> deposits = new ArrayList<>();
        int totalWeight = 0;
        for (Ore ore : Ores.oreStorage)
            if (ore.generatesVeins() && ore.effectiveVeinType() == VeinType.GREG) totalWeight += ore.gregVeinWeight;
        List<Integer> others = new ArrayList<>();
        for (int id : DimensionManager.getStaticDimensionIDs()) if (id != NETHER && id != END) others.add(id);
        for (Ore ore : Ores.oreStorage) {
            if (!ore.generatesVeins()) continue;
            addVeins(deposits, ore, totalWeight, others);
            addVeins(deposits, ore, totalWeight, Collections.singletonList(NETHER));
            addVeins(deposits, ore, totalWeight, Collections.singletonList(END));
        }
        return deposits;
    }

    private static void addVeins(List<OreDeposit> deposits, Ore ore, int totalWeight, List<Integer> dimensions) {
        int[] allowed = dimensions.stream()
            .mapToInt(Integer::intValue)
            .filter(ore::allowsDimension)
            .toArray();
        if (allowed.length == 0) return;
        int dimension = allowed[0];
        OreDeposit deposit;
        if (ore.effectiveVeinType() == VeinType.GREG) {
            double perCell = OresConfig.gregVeinChance / 100.0D * ore.gregVeinWeight / Math.max(1, totalWeight);
            deposit = OreDeposit.of(getBlocks(ore, dimension), ore.gregMinYFor(dimension), ore.gregMaxYFor(dimension))
                .veins(perCell / (OresConfig.gregVeinSpacing * OresConfig.gregVeinSpacing), 0)
                .note("ore.retromcrenewed.large_vein");
        } else {
            deposit = OreDeposit.of(getBlocks(ore, dimension), ore.minYFor(dimension), ore.maxYFor(dimension))
                .veins(ore.veinsPerChunk * ore.veinChance / 100.0D, ore.veinSize);
        }
        deposits.add(
            deposit.dimensions(allowed)
                .biomes(ore.biomes.isUnrestricted() ? null : ore.biomes::matches));
    }

    /** What is there when an ore of the game or of another mod generates. */
    private static List<ItemStack> getReplacement(OreDeposit deposit) {
        ItemStack first = deposit.getBlocks()
            .get(0);
        Block block = Block.getBlockFromItem(first.getItem());
        if (OreGenSuppressor.isSuppressed(block, first.getItemDamage())) return Collections.emptyList();
        Ore ore = OreGenSuppressor.getReplacement(block, first.getItemDamage());
        return ore == null ? null : getBlocks(ore, deposit.getDimensions()[0]);
    }

    /** The ore in the rocks of this dimension. */
    private static List<ItemStack> getBlocks(Ore ore, int dimension) {
        List<ItemStack> blocks = new ArrayList<>();
        for (int i = 0; i < HostRock.count(); i++) {
            HostRock rock = HostRock.get(i);
            if (rock != null && getHome(rock.block) == home(dimension)) blocks.add(ore.blockStack(i));
        }
        return blocks.isEmpty() ? Collections.singletonList(ore.blockStack(0)) : blocks;
    }

    private static int home(int dimension) {
        return dimension == NETHER || dimension == END ? dimension : 0;
    }

    private static int getHome(Block rock) {
        if (rock == Blocks.end_stone) return END;
        String name = Block.blockRegistry.getNameForObject(rock);
        return rock == Blocks.netherrack || rock.getMaterial() == Material.rock
            && (name.contains("nether") || name.contains("blackstone") || name.endsWith("basalt")) ? NETHER : 0;
    }
}
