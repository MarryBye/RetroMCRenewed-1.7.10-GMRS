package com.marrybye.retromcrenewed.bridges.mods;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Collections;
import java.util.Locale;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import com.marrybye.retromcrenewed.modules.ores.OreMachines;
import com.marrybye.retromcrenewed.modules.ores.Ores;
import com.marrybye.retromcrenewed.modules.ores.config.OresConfig;
import com.marrybye.retromcrenewed.modules.ores.ore.Ore;

import cpw.mods.fml.common.FMLLog;

/**
 * Lets the smeltery of Tinkers' Construct melt our ores and their chunks. It asks the smeltery what the smelted item
 * melts into; a chunk is worth as many of it as the machines that grind ores give, and an ore as much as its chunks.
 * What the smeltery already melts keeps its recipe.
 */
public final class TinkersOres {

    private static final String SMELTERY = "tconstruct.library.crafting.Smeltery";
    private static final int INGOT = 144;
    private static final int TEMPERATURE = 600;
    /** How mods name the molten form of a material that the smeltery does not know. */
    private static final String[] FLUIDS = { "%s.molten", "molten.%s", "%s" };

    private final Method getResult = OreMachines.findMethod(SMELTERY, "getSmelteryResult", ItemStack.class);
    private final Method getTemperature = OreMachines.findMethod(SMELTERY, "getLiquifyTemperature", ItemStack.class);
    private final Method getShown = OreMachines.findMethod(SMELTERY, "getRenderIndex", ItemStack.class);
    private final Method add = OreMachines
        .findMethod(SMELTERY, "addMelting", ItemStack.class, Block.class, int.class, int.class, FluidStack.class);

    private TinkersOres() {}

    /** When all mods have registered their fluids and Tinkers' Construct has its own recipes. */
    public static void register() {
        if (!OresConfig.tinkersIntegration) return;
        TinkersOres smeltery = new TinkersOres();
        try {
            int recipes = 0;
            for (Ore ore : Ores.oreStorage) if (ore.isActive()) recipes += smeltery.add(ore);
            FMLLog.info(
                "[RetroMC Renewed/ores] The smeltery of Tinkers' Construct melts %d of our ores and chunks",
                recipes);
        } catch (ReflectiveOperationException | NullPointerException e) {
            FMLLog.warning(
                "[RetroMC Renewed/ores] " + "Tinkers' Construct has changed, its smeltery does not know our ores"
                    + ": "
                    + e);
        }
    }

    private int add(Ore ore) throws ReflectiveOperationException {
        ItemStack smelted = Ores.resolveSmeltResult(ore);
        FluidStack unit = smelted == null ? null : (FluidStack) this.getResult.invoke(null, smelted);
        int temperature = TEMPERATURE;
        ItemStack shown = null;
        if (unit != null) {
            temperature = (Integer) this.getTemperature.invoke(null, smelted);
            shown = (ItemStack) this.getShown.invoke(null, smelted);
        } else {
            Fluid fluid = findFluid(ore.smeltBases.isEmpty() ? Collections.singleton(ore.name) : ore.smeltBases);
            if (fluid == null) return 0;
            unit = new FluidStack(fluid, INGOT);
        }
        if (ore.generates()) shown = new ItemStack(ore.blockFor(0));
        else if (shown == null) shown = new ItemStack(Blocks.stone);

        int yield = Math.max(1, OresConfig.machineOutputMultiplier);
        int melted = unit.amount * Math.max(1, ore.smeltCount);
        int recipes = 0;
        if (ore.oreDicted) recipes += this.add(
            new ItemStack(Ores.itemChunk, 1, ore.meta),
            shown,
            temperature,
            new FluidStack(unit, melted * (OresConfig.allowProcessing ? yield : 1)));
        FluidStack ofBlock = new FluidStack(unit, melted * yield * Math.max(1, ore.dropCount));
        for (ItemStack stack : ore.blockStacks()) recipes += this.add(stack, stack, temperature, ofBlock);
        return recipes;
    }

    private int add(ItemStack input, ItemStack shown, int temperature, FluidStack melted)
        throws ReflectiveOperationException {
        if (input.getItem() == null || this.getResult.invoke(null, input) != null) return 0;
        this.add
            .invoke(null, input, Block.getBlockFromItem(shown.getItem()), shown.getItemDamage(), temperature, melted);
        return 1;
    }

    private static Fluid findFluid(Collection<String> materials) {
        for (String material : materials) for (String pattern : FLUIDS) {
            Fluid fluid = FluidRegistry.getFluid(String.format(pattern, material.toLowerCase(Locale.ROOT)));
            if (fluid != null) return fluid;
        }
        return null;
    }
}
