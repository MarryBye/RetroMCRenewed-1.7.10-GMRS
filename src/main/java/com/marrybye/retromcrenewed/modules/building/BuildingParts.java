package com.marrybye.retromcrenewed.modules.building;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks.Variant;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernButton;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernDoor;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernFence;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernFenceGate;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernPressurePlate;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernSign;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernStairs;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernTrapdoor;
import com.marrybye.retromcrenewed.modules.building.block.BlockPillar;
import com.marrybye.retromcrenewed.modules.building.block.BlockPlainSlab;
import com.marrybye.retromcrenewed.modules.building.block.BlockPlainWall;
import com.marrybye.retromcrenewed.modules.building.item.ItemModernDoor;
import com.marrybye.retromcrenewed.modules.building.item.ItemModernSign;
import com.marrybye.retromcrenewed.modules.building.item.ItemPlainSlab;
import com.marrybye.retromcrenewed.modules.workstations.recipe.StonecutterRecipes;

import cpw.mods.fml.common.registry.GameRegistry;

/** The blocks that 26.4 makes of every kind of wood or stone, with their recipes. */
public final class BuildingParts {

    private BuildingParts() {}

    /** Fence, gate, door, trapdoor, button, pressure plate and sign. */
    static void registerWood(String wood, Variant planks) {
        registerWood(wood, planks, new BlockModernFence(wood, planks), new BlockModernFenceGate(wood, planks));
    }

    private static void registerWood(String wood, Variant planks, BlockModernFence fence, BlockModernFenceGate gate) {
        ModernBlocks.register(wood + "_fence", fence);
        ModernBlocks.register(wood + "_fence_gate", gate);
        BlockModernDoor door = new BlockModernDoor(wood, planks);
        ModernBlocks.registerWithItem(wood + "_door", door, new ItemModernDoor(wood, door));
        ModernBlocks.register(wood + "_trapdoor", new BlockModernTrapdoor(wood, planks));
        registerSmallParts(wood, planks);
    }

    private static void registerSmallParts(String wood, Variant planks) {
        ModernBlocks.register(wood + "_button", new BlockModernButton(wood, planks));
        ModernBlocks.register(wood + "_pressure_plate", new BlockModernPressurePlate(wood, planks));
        BlockModernSign standing = new BlockModernSign(wood, planks, true);
        BlockModernSign wall = new BlockModernSign(wood, planks, false);
        GameRegistry.registerBlock(wall, null, wood + "_wall_sign");
        ModernBlocks.addVariant(wood + "_wall_sign", wall, 0);
        ModernBlocks.registerWithItem(wood + "_sign", standing, new ItemModernSign(wood, standing, wall));
    }

    /** Button, pressure plate and sign with their recipes, for a wood that has everything else. */
    public static void addSmallParts(String wood, Variant planks) {
        registerSmallParts(wood, planks);
        ModernRecipes.addWoodParts(wood, planks.toStack(1));
    }

    /**
     * All blocks of a new wood whose planks exist already.
     *
     * @param log  what the trunk is called: log or stem
     * @param bark what the block with bark on all sides is called: wood or hyphae. Without one, as for bamboo, the
     *             trunk only gives two planks
     */
    public static void addWood(String wood, Block planks, String log, String bark, Block.SoundType logSound,
        BlockModernFence fence, BlockModernFenceGate gate) {
        Variant full = new Variant(planks, 0);
        ItemStack stack = full.toStack(1);
        registerWood(wood, full, fence, gate);
        addStairs(wood, full);
        addSlab(wood, full);
        ModernRecipes.addWoodParts(wood, stack);
        OreDictionary.registerOre("plankWood", stack);
        for (String prefix : new String[] { "", "stripped_" }) {
            String name = prefix + wood + "_" + log;
            Block trunk = new BlockPillar(name, planks.getMaterial(), name, name + "_top", 2, 2, "axe", logSound);
            ModernBlocks.register(name, trunk);
            GameRegistry.addShapelessRecipe(full.toStack(bark == null ? 2 : 4), trunk);
            OreDictionary.registerOre("logWood", trunk);
            if (bark == null) continue;
            Block all = new BlockPillar(
                prefix + wood + "_" + bark,
                planks.getMaterial(),
                name,
                name,
                2,
                2,
                "axe",
                logSound);
            ModernBlocks.register(prefix + wood + "_" + bark, all);
            ModernRecipes.addSquare(new ItemStack(trunk), prefix + wood + "_" + bark, 3);
            GameRegistry.addShapelessRecipe(full.toStack(4), all);
            OreDictionary.registerOre("logWood", all);
        }
        ModernToolHandler.addStripped(
            ModernBlocks.findBlock(wood + "_" + log),
            ModernBlocks.findBlock("stripped_" + wood + "_" + log));
        if (bark != null) ModernToolHandler.addStripped(
            ModernBlocks.findBlock(wood + "_" + bark),
            ModernBlocks.findBlock("stripped_" + wood + "_" + bark));
    }

    public static void addWood(String wood, Block planks, String log, String bark, Block.SoundType logSound) {
        Variant full = new Variant(planks, 0);
        addWood(
            wood,
            planks,
            log,
            bark,
            logSound,
            new BlockModernFence(wood, full),
            new BlockModernFenceGate(wood, full));
    }

    /** Stairs, slab and wall of a stone with their recipes, also in the stonecutter. */
    public static void addStone(String name, Variant full) {
        addStairs(name, full);
        addSlab(name, full);
        ItemStack stack = full.toStack(1);
        GameRegistry.addRecipe(ModernBlocks.getStack(name + "_stairs", 4), "#  ", "## ", "###", '#', stack);
        GameRegistry.addRecipe(ModernBlocks.getStack(name + "_slab", 6), "###", '#', stack);
        addWall(name, full);
        cut(stack, name);
    }

    /** With its recipe. */
    static void addWall(String name, Variant full) {
        ModernBlocks.register(name + "_wall", new BlockPlainWall(name + "_wall", full));
        GameRegistry.addRecipe(ModernBlocks.getStack(name + "_wall", 6), "###", "###", '#', full.toStack(1));
    }

    /** Lets the stonecutter make the parts of another stone, such as polished ones from the raw one. */
    public static void cut(ItemStack from, String name) {
        StonecutterRecipes.add(from, ModernBlocks.getStack(name + "_slab", 2));
        StonecutterRecipes.add(from, ModernBlocks.getStack(name + "_stairs", 1));
        if (ModernBlocks.isOwn(name + "_wall")) StonecutterRecipes.add(from, ModernBlocks.getStack(name + "_wall", 1));
    }

    public static void addStairs(String name, Variant full) {
        ModernBlocks.register(name + "_stairs", new BlockModernStairs(name + "_stairs", full));
    }

    public static void addSlab(String name, Variant full) {
        BlockPlainSlab single = new BlockPlainSlab(name + "_slab", full, false);
        BlockPlainSlab both = new BlockPlainSlab(name + "_slab", full, true);
        single.setSingle(single);
        both.setSingle(single);
        GameRegistry.registerBlock(single, ItemPlainSlab.class, name + "_slab", single, both, Boolean.FALSE);
        GameRegistry.registerBlock(both, ItemPlainSlab.class, name + "_double_slab", single, both, Boolean.TRUE);
        ModernBlocks.addVariant(name + "_slab", single, 0);
        ModernBlocks.addVariant(name + "_double_slab", both, 0);
    }
}
