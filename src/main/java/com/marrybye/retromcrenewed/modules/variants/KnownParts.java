package com.marrybye.retromcrenewed.modules.variants;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.ocean.OceanBlocks;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandBlocks;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandItems;

/** Which stairs, slabs, doors and so on exist, also those that are blocks of their own, by the names of 26.4. */
final class KnownParts {

    private static final Map<String, ItemStack> PARTS = new HashMap<>();

    private KnownParts() {}

    static void init() {
        Block[] stairs = { Blocks.oak_stairs, Blocks.spruce_stairs, Blocks.birch_stairs, Blocks.jungle_stairs,
            Blocks.acacia_stairs, Blocks.dark_oak_stairs };
        for (int i = 0; i < stairs.length; i++) {
            String wood = ModernBlocks.WOODS[i];
            add(wood + "_stairs", stairs[i], 0);
            add(wood + "_slab", Blocks.wooden_slab, i);
            add(wood + "_log", i < 4 ? Blocks.log : Blocks.log2, i % 4);
        }
        add("oak_fence", Blocks.fence, 0);
        add("oak_fence_gate", Blocks.fence_gate, 0);
        add("oak_door", Items.wooden_door);
        add("oak_trapdoor", Blocks.trapdoor, 0);
        add("oak_button", Blocks.wooden_button, 0);
        add("oak_pressure_plate", Blocks.wooden_pressure_plate, 0);
        add("oak_sign", Items.sign);
        add("mangrove_log", WetlandBlocks.mangroveLog, 0);
        add("mangrove_stairs", WetlandBlocks.mangroveStairs, 0);
        add("mangrove_slab", WetlandBlocks.mangroveSlab, 0);
        add("mangrove_fence", WetlandBlocks.mangroveFence, 0);
        add("mangrove_fence_gate", WetlandBlocks.mangroveFenceGate, 0);
        add("mangrove_door", WetlandItems.mangroveDoor);
        add("mangrove_trapdoor", WetlandBlocks.mangroveTrapdoor, 0);

        add("stone_button", Blocks.stone_button, 0);
        add("stone_pressure_plate", Blocks.stone_pressure_plate, 0);
        String[] slabs = { null, "sandstone", null, "cobblestone", "brick", "stone_brick", "nether_brick", "quartz" };
        for (int i = 0; i < slabs.length; i++) {
            if (slabs[i] != null) add(slabs[i] + "_slab", Blocks.stone_slab, i);
        }
        add("sandstone_stairs", Blocks.sandstone_stairs, 0);
        add("cobblestone_stairs", Blocks.stone_stairs, 0);
        add("brick_stairs", Blocks.brick_stairs, 0);
        add("stone_brick_stairs", Blocks.stone_brick_stairs, 0);
        add("nether_brick_stairs", Blocks.nether_brick_stairs, 0);
        add("quartz_stairs", Blocks.quartz_stairs, 0);
        add("cobblestone_wall", Blocks.cobblestone_wall, 0);
        add("mossy_cobblestone_wall", Blocks.cobblestone_wall, 1);
        add("prismarine_stairs", OceanBlocks.prismarineStairs, 0);
        add("prismarine_brick_stairs", OceanBlocks.prismarineBrickStairs, 0);
        add("dark_prismarine_stairs", OceanBlocks.darkPrismarineStairs, 0);
        add("prismarine_slab", OceanBlocks.prismarineSlab, 0);
        add("prismarine_brick_slab", OceanBlocks.prismarineSlab, 1);
        add("dark_prismarine_slab", OceanBlocks.prismarineSlab, 2);
        add("mud_brick_stairs", WetlandBlocks.mudBrickStairs, 0);
        add("mud_brick_slab", WetlandBlocks.mudBrickSlab, 0);
        add("mud_brick_wall", WetlandBlocks.mudBrickWall, 0);
    }

    private static void add(String name, Block block, int meta) {
        PARTS.put(name, new ItemStack(block, 1, meta));
    }

    private static void add(String name, Item item) {
        PARTS.put(name, new ItemStack(item));
    }

    /** Null if there is no such block. */
    static ItemStack get(String name, int count) {
        ItemStack own = ModernBlocks.getStack(name, count);
        if (own != null) return own;
        ItemStack known = PARTS.get(name);
        return known == null ? null : new ItemStack(known.getItem(), count, known.getItemDamage());
    }

    static ItemStack get(ShapeMaterial material, Shape shape, int count) {
        return material.has(shape) ? material.getStack(shape, count)
            : material.isForeign() || material.pattern != null ? null : get(material.getName(shape), count);
    }
}
