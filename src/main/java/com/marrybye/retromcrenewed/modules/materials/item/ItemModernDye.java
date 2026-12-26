package com.marrybye.retromcrenewed.modules.materials.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.common.item.ItemVariants;

import cpw.mods.fml.common.registry.GameRegistry;

/**
 * The four dyes that 1.7.10 has only as bone meal, lapis, cocoa and ink. Those still dye as before, so that recipes of
 * other mods work with both.
 */
public class ItemModernDye extends ItemVariants {

    /** Damage of the dyes of 1.7.10 and names in the ore dictionary, by our damage. */
    private static final int[] VANILLA = { 15, 4, 3, 0 };
    private static final String[] ORES = { "dyeWhite", "dyeBlue", "dyeBrown", "dyeBlack" };

    public ItemModernDye() {
        super("modern_dye", CreativeTabs.tabMaterials, "white_dye", "blue_dye", "brown_dye", "black_dye");
        for (int i = 0; i < VANILLA.length; i++) {
            ItemStack dye = this.add(this.getName(i), this.getName(i));
            OreDictionary.registerOre(ORES[i], dye);
            OreDictionary.registerOre("dye", dye);
            GameRegistry.addShapelessRecipe(dye, new ItemStack(Items.dye, 1, VANILLA[i]));
        }
    }

    /** The dye of 1.7.10 with the same colour for code that knows only that; another item stays as it is. */
    public static ItemStack toVanilla(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemModernDye
            ? new ItemStack(Items.dye, stack.stackSize, VANILLA[stack.getItemDamage() & 3])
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
