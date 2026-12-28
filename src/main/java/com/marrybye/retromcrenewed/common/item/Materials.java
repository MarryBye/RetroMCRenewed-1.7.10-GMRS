package com.marrybye.retromcrenewed.common.item;

import net.minecraft.item.Item;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraftforge.common.util.EnumHelper;

/** What tools are made of; every kind of them has its own way to tell. */
public final class Materials {

    // The numbers are those of ToolMaterial and ArmorMaterials in 26.4.

    /** Copper mines what stone does; netherite is above diamond, as other mods of 1.7.10 count. */
    public static final ToolMaterial COPPER_TOOLS = EnumHelper.addToolMaterial("RETROMC_COPPER", 1, 190, 5, 1, 13);
    public static final ToolMaterial NETHERITE_TOOLS = EnumHelper
        .addToolMaterial("RETROMC_NETHERITE", 4, 2031, 9, 4, 15);
    public static final ArmorMaterial COPPER_ARMOR = EnumHelper
        .addArmorMaterial("RETROMC_COPPER", 11, new int[] { 2, 4, 3, 1 }, 8);
    public static final ArmorMaterial NETHERITE_ARMOR = EnumHelper
        .addArmorMaterial("RETROMC_NETHERITE", 37, new int[] { 3, 8, 6, 3 }, 15);

    private Materials() {}

    /** Null for what is no tool, or if a mod gives a name that no material has. */
    public static ToolMaterial ofTool(Item item) {
        if (item instanceof ItemTool tool) return tool.func_150913_i();
        if (item instanceof ItemSword sword) return find(sword.getToolMaterialName());
        if (item instanceof ItemHoe hoe) return find(hoe.getToolMaterialName());
        return null;
    }

    private static ToolMaterial find(String name) {
        for (ToolMaterial material : ToolMaterial.values()) if (material.name()
            .equals(name)) return material;
        return null;
    }
}
