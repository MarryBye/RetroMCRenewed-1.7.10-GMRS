package com.marrybye.retromcrenewed.modules.ores;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.ores.config.OresConfig;
import com.marrybye.retromcrenewed.modules.ores.ore.Ore;

import cpw.mods.fml.common.FMLLog;

/**
 * Ore processing ("ore doubling") for this mod's chunks and ore blocks in whichever tech mods the pack ships.
 *
 * <p>
 * Every 1.7.10 tech mod builds its ore-processing recipes from a hard-coded list of materials of its own - Mekanism
 * iterates its {@code Resource} enum, Immersive Engineering its {@code addOreProcessingRecipe} list, Thermal Expansion
 * its metals - and only then looks the ore dictionary up for those few names. That is why registering the ore blocks as
 * {@code oreIron} is enough for iron (Mekanism's Enrichment Chamber picks the block up at its own post-init, since this
 * mod ore-dicts in init), while the hundred materials outside those lists - Rutile, Titanium, the Metallurgy
 * metals,
 * the gems - have no recipe in any machine at all. This class fills exactly that gap: for every enabled ore it
 * registers the doubling recipe into every supported machine that is installed.
 *
 * <p>
 * Everything here goes through reflection and its bridge, so none of these mods is a build dependency
 * and any of them may be missing at runtime. A machine that throws is dropped from the list instead of spamming the log
 * once per ore.
 *
 * <p>
 * What a recipe pays out is {@link #resolveOutput}: a dust when the pack has one, otherwise the same finished item the
 * chunk smelts into (gem, crystal, shard), otherwise the chunk itself. {@code ingot} is deliberately never used - a
 * grinder handing out ingots would skip the smelting step every one of these machines is built around.
 *
 * <p>
 * Both routes out of an ore block pay the same: the chunk it drops when mined, and the block itself when it is silk
 * touched. The block's payout is multiplied by its <em>minimum</em> chunk drop, so the silk-touch route never beats
 * simply mining the ore and processing the chunks - that route still gets Fortune on top.
 */
public final class OreMachines {

    private static final List<Supplier<IOreMachine>> FOUND = new ArrayList<>();

    private OreMachines() {}

    /** Asked after all mods have started. Null if the mod has changed. */
    public static void add(Supplier<IOreMachine> machine) {
        FOUND.add(machine);
    }

    /** Registers the ore-processing recipes for every enabled ore. Called from {@link OresModule#postInit}. */
    public static void register() {
        if (!OresConfig.techModIntegration) return;

        List<IOreMachine> machines = new ArrayList<>();
        for (Supplier<IOreMachine> found : FOUND) {
            IOreMachine machine = found.get();
            if (machine != null) machines.add(machine);
        }

        if (machines.isEmpty()) {
            FMLLog.info("[RetroMC Renewed/ores] No supported ore-processing machine found; chunks stay furnace-only.");
            return;
        }

        StringBuilder found = new StringBuilder();
        for (IOreMachine machine : machines) {
            if (found.length() > 0) found.append(", ");
            found.append(machine.name());
        }

        int recipes = 0;
        int materials = 0;
        for (Ore ore : Ores.oreStorage) {
            if (!ore.isActive()) continue;

            int added = registerOre(ore, machines);
            recipes += added;
            if (added > 0) materials++;
        }

        FMLLog.info(
            "[RetroMC Renewed/ores] Ore processing: %d recipes for %d materials registered in %s (x%d per chunk).",
            recipes,
            materials,
            found,
            OresConfig.machineOutputMultiplier);
    }

    /** Registers one ore's chunk and ore blocks in every machine; returns how many recipes were accepted. */
    private static int registerOre(Ore ore, List<IOreMachine> machines) {
        int multiplier = OresConfig.machineOutputMultiplier;
        int smeltCount = Math.max(1, ore.smeltCount);
        int dropCount = Math.max(1, ore.dropCount);

        ItemStack chunk = new ItemStack(Ores.itemChunk, 1, ore.meta);
        ItemStack output = resolveOutput(ore);
        int recipes = 0;

        if (output == null) {
            // Nothing to grind this material into: the ore block still doubles, into the chunks it would have dropped.
            // The chunk itself is left alone - it is the end of the line until the pack provides a dust or a gem.
            // Without raw ore there is no chunk either, and the block goes straight into the furnace.
            if (!ore.oreDicted) return 0;
            return registerBlocks(ore, machines, sized(chunk, multiplier * dropCount));
        }

        // With AllowProcessing off the chunk carries a raw* tag instead of ore*, so other mods' machines leave it
        // alone; also skip grinding it in our own machines, matching the original "furnace only" intent.
        if (OresConfig.allowProcessing && ore.oreDicted) {
            recipes += addRecipe(machines, chunk, sized(output, multiplier * smeltCount));
        }
        recipes += registerBlocks(ore, machines, sized(output, multiplier * dropCount * smeltCount));
        return recipes;
    }

    /** Registers the same output for the ore block over every rock. */
    private static int registerBlocks(Ore ore, List<IOreMachine> machines, ItemStack output) {
        int recipes = 0;
        for (ItemStack block : ore.blockStacks()) recipes += addRecipe(machines, block, output);
        return recipes;
    }

    /**
     * What one chunk of this ore is worth in a grinding machine. A dust first - it is what an ore-doubling machine is
     * meant to hand out, since it still has to be smelted - then whatever the chunk smelts into short of an ingot: the
     * ore's explicit smelting targets (Thaumcraft's shards, AE2's certus crystal), then a gem, then a crystal.
     */
    private static ItemStack resolveOutput(Ore ore) {
        ItemStack dust = firstWithPrefix("dust", ore);
        if (dust != null) return dust;

        for (String smeltName : ore.smeltNames) {
            ItemStack match = Ores.firstOreDictItem(smeltName);
            if (match != null) return match;
        }

        ItemStack gem = firstWithPrefix("gem", ore);
        if (gem != null) return gem;

        ItemStack crystal = firstWithPrefix("crystal", ore);
        if (crystal != null) return crystal;

        // Vanilla materials with no dust or gem name of their own (coal) still have the item their chunk smelts into.
        return ore.isVanilla ? Ores.resolveSmeltResult(ore) : null;
    }

    /** The first item registered under {@code prefix + } one of the ore's names or aliases, or null. */
    private static ItemStack firstWithPrefix(String prefix, Ore ore) {
        // Vanilla ores (coal, diamond, ...) smelt into a fixed item and carry no smelting bases, so use their name.
        if (ore.smeltBases.isEmpty()) return Ores.firstOreDictItem(prefix + ore.name);

        for (String base : ore.smeltBases) {
            ItemStack match = Ores.firstOreDictItem(prefix + base);
            if (match != null) return match;
        }
        return null;
    }

    /**
     * Offers one recipe to every machine still in the list. A machine that throws is removed rather than left to fail
     * once per ore - a mod whose recipe API moved is a compatibility gap, not a reason to fill the log.
     *
     * @return how many machines accepted the recipe.
     */
    private static int addRecipe(List<IOreMachine> machines, ItemStack input, ItemStack output) {
        if (input == null || output == null || output.getItem() == null) return 0;
        // A recipe turning an item into itself is either a no-op or an infinite loop, depending on the machine.
        if (input.getItem() == output.getItem() && input.getItemDamage() == output.getItemDamage()) return 0;

        int accepted = 0;
        for (Iterator<IOreMachine> it = machines.iterator(); it.hasNext();) {
            IOreMachine machine = it.next();
            try {
                if (machine.add(input.copy(), output.copy())) accepted++;
            } catch (Throwable t) {
                FMLLog.warning(
                    "[RetroMC Renewed/ores] %s rejected an ore-processing recipe (%s); no more recipes will be sent to it: %s",
                    machine.name(),
                    output,
                    t);
                it.remove();
            }
        }
        return accepted;
    }

    /** A copy of {@code stack} holding {@code count} items, kept inside what the item can actually stack to. */
    private static ItemStack sized(ItemStack stack, int count) {
        ItemStack result = stack.copy();
        int max = Math.min(64, Math.max(1, stack.getMaxStackSize()));
        result.stackSize = Math.max(1, Math.min(count, max));
        return result;
    }

    /** A public static method, or null when the class or the method is not there (i.e. the mod is a different one). */
    public static Method findMethod(String className, String methodName, Class<?>... parameters) {
        try {
            return Class.forName(className)
                .getMethod(methodName, parameters);
        } catch (Throwable ignored) {
            return null;
        }
    }

}
