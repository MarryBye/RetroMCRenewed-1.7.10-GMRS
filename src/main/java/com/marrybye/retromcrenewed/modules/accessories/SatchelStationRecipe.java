package com.marrybye.retromcrenewed.modules.accessories;

import java.util.Arrays;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

/** A satchel and a station. The satchel keeps its tier, its name and what is in it. */
public class SatchelStationRecipe extends ShapelessRecipes {

    private final String station;

    SatchelStationRecipe(String station, ItemStack block) {
        super(
            SatchelStations.build(new ItemStack(AccessoryItems.satchel), station),
            Arrays.asList(new ItemStack(AccessoryItems.satchel, 1, OreDictionary.WILDCARD_VALUE), block.copy()));
        this.station = station;
    }

    private static ItemStack findSatchel(InventoryCrafting grid) {
        for (int i = 0; i < grid.getSizeInventory(); i++) {
            ItemStack stack = grid.getStackInSlot(i);
            if (stack != null && AccessoryItems.isSatchel(stack)) return stack;
        }
        return null;
    }

    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        return super.matches(grid, world) && !SatchelStations.has(findSatchel(grid), this.station);
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        return SatchelStations.build(findSatchel(grid), this.station);
    }
}
