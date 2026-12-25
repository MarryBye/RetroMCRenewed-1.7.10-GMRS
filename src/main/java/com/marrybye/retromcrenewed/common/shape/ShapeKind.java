package com.marrybye.retromcrenewed.common.shape;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;

/** 1.7.10 asks the block, not the place, for its material, so every kind needs blocks of its own. */
public enum ShapeKind {

    STONE("stone", Material.rock, "pickaxe"),
    WOOD("wooden", Material.wood, "axe"),
    /** Crimson and warped wood neither burns nor is it fuel. */
    FIREPROOF_WOOD("fireproof", new Material(MapColor.netherrackColor), "axe");

    final String prefix;
    public final Material material;
    final String tool;

    ShapeKind(String prefix, Material material, String tool) {
        this.prefix = prefix;
        this.material = material;
        this.tool = tool;
    }

    public boolean isWooden() {
        return this != STONE;
    }

    static ShapeKind of(Block block) {
        return block.getMaterial() == Material.wood ? WOOD
            : block.getMaterial() == FIREPROOF_WOOD.material ? FIREPROOF_WOOD : STONE;
    }
}
