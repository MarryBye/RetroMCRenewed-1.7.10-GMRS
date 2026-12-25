package com.marrybye.retromcrenewed.modules.materials.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.common.item.ItemSimple;

import cpw.mods.fml.common.registry.GameRegistry;

/**
 * The four dyes that 1.7.10 has only as bone meal, lapis, cocoa and ink. Those still dye as before, so that recipes of
 * other mods work with both.
 */
public class ItemModernDye extends ItemSimple {

    private final int vanillaMeta;

    private ItemModernDye(String name, int vanillaMeta) {
        super(name, CreativeTabs.tabMaterials);
        this.vanillaMeta = vanillaMeta;
    }

    public static void registerAll() {
        register("white", 15, "dyeWhite");
        register("blue", 4, "dyeBlue");
        register("brown", 3, "dyeBrown");
        register("black", 0, "dyeBlack");
    }

    private static void register(String color, int vanillaMeta, String ore) {
        Item dye = new ItemModernDye(color + "_dye", vanillaMeta);
        GameRegistry.registerItem(dye, color + "_dye");
        OreDictionary.registerOre(ore, dye);
        OreDictionary.registerOre("dye", dye);
        GameRegistry.addShapelessRecipe(new ItemStack(dye), new ItemStack(Items.dye, 1, vanillaMeta));
    }

    /** The dye of 1.7.10 with the same colour for code that knows only that; another item stays as it is. */
    public static ItemStack toVanilla(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemModernDye dye
            ? new ItemStack(Items.dye, stack.stackSize, dye.vanillaMeta)
            : stack;
    }

    /** Sheep. */
    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target) {
        ItemStack dye = toVanilla(stack);
        boolean used = Items.dye.itemInteractionForEntity(dye, player, target);
        stack.stackSize = dye.stackSize;
        return used;
    }
}
