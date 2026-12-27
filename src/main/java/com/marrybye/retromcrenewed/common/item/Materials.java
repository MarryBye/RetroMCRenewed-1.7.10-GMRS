package com.marrybye.retromcrenewed.common.item;

import net.minecraft.item.Item;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;

/** What tools are made of; every kind of them has its own way to tell. */
public final class Materials {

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
