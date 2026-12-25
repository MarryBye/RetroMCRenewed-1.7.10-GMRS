package com.marrybye.retromcrenewed.modules.building;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks.Variant;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernFence;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernFenceGate;
import com.marrybye.retromcrenewed.modules.building.block.BlockPillar;
import com.marrybye.retromcrenewed.modules.workstations.recipe.CuttingRecipes;

import cpw.mods.fml.common.registry.GameRegistry;

/** The blocks that 26.4 makes of every kind of wood or stone, with their recipes. */
public final class BuildingParts {

    private BuildingParts() {}

    static void addShapes(ShapeMaterial material, Shape... shapes) {
        for (Shape shape : shapes) ModernBlocks.addShape(material, shape);
    }

    /** Fence, gate, door, trapdoor, button, pressure plate and sign. */
    static void registerWood(ShapeMaterial wood) {
        addShapes(wood, Shape.FENCE, Shape.FENCE_GATE);
        registerWoodWithoutFence(wood);
    }

    private static void registerWoodWithoutFence(ShapeMaterial wood) {
        addShapes(wood, Shape.DOOR, Shape.TRAPDOOR);
        registerSmallParts(wood);
    }

    private static void registerSmallParts(ShapeMaterial wood) {
        addShapes(wood, Shape.BUTTON, Shape.PRESSURE_PLATE, Shape.SIGN, Shape.WALL_SIGN, Shape.HANGING_SIGN);
    }

    /** Button, pressure plate and sign with their recipes, for a wood that has everything else. */
    public static void addSmallParts(String wood, Variant planks) {
        registerSmallParts(ShapeMaterials.add(wood, planks.block, planks.meta));
        ModernRecipes.addWoodParts(wood, planks.toStack(1));
    }

    /**
     * All blocks of a new wood whose planks exist already.
     *
     * @param log   what the trunk is called: log or stem
     * @param bark  what the block with bark on all sides is called: wood or hyphae. Without one, as for bamboo, the
     *              trunk only gives two planks
     * @param fence blocks of its own that look different, or null
     */
    public static void addWood(String wood, Block planks, String log, String bark, Block.SoundType logSound,
        BlockModernFence fence, BlockModernFenceGate gate) {
        Variant full = new Variant(planks, 0);
        ItemStack stack = full.toStack(1);
        ShapeMaterial material = ShapeMaterials.add(wood, planks, 0);
        if (fence == null) {
            registerWood(material);
        } else {
            ModernBlocks.register(wood + "_fence", fence);
            ModernBlocks.register(wood + "_fence_gate", gate);
            registerWoodWithoutFence(material);
        }
        addStairs(wood, full);
        addSlab(wood, full);
        ModernRecipes.addWoodParts(wood, stack);
        OreDictionary.registerOre("plankWood", stack);
        String trunk = wood + "_" + log;
        String stripped = "stripped_" + trunk;
        String[][] trunks = { { trunk, trunk, trunk + "_top" }, { stripped, stripped, stripped + "_top" } };
        String all = wood + "_" + bark;
        if (bark != null) trunks = new String[][] { trunks[0], trunks[1], { all, trunk, trunk },
            { "stripped_" + all, stripped, stripped } };
        ModernBlocks.registerPillar(new BlockPillar(planks.getMaterial(), 2, 2, "axe", logSound, trunks));
        for (String[] variant : trunks) {
            ItemStack pillar = ModernBlocks.getStack(variant[0], 1);
            GameRegistry.addShapelessRecipe(full.toStack(bark == null ? 2 : 4), pillar);
            OreDictionary.registerOre("logWood", pillar);
        }
        if (bark == null) return;
        ModernRecipes.addSquare(ModernBlocks.getStack(trunk, 1), all, 3);
        ModernRecipes.addSquare(ModernBlocks.getStack(stripped, 1), "stripped_" + all, 3);
    }

    public static void addWood(String wood, Block planks, String log, String bark, Block.SoundType logSound) {
        addWood(wood, planks, log, bark, logSound, null, null);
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
    public static void addWall(String name, Variant full) {
        addShapes(ShapeMaterials.add(name, full.block, full.meta), Shape.WALL);
        GameRegistry.addRecipe(ModernBlocks.getStack(name + "_wall", 6), "###", "###", '#', full.toStack(1));
    }

    /** Lets the stonecutter make the parts of another stone, such as polished ones from the raw one. */
    public static void cut(ItemStack from, String name) {
        CuttingRecipes.STONECUTTER.add(from, ModernBlocks.getStack(name + "_slab", 2));
        CuttingRecipes.STONECUTTER.add(from, ModernBlocks.getStack(name + "_stairs", 1));
        if (ModernBlocks.isOwn(name + "_wall"))
            CuttingRecipes.STONECUTTER.add(from, ModernBlocks.getStack(name + "_wall", 1));
    }

    public static void addStairs(String name, Variant full) {
        addShapes(ShapeMaterials.add(name, full.block, full.meta), Shape.STAIRS);
    }

    public static void addSlab(String name, Variant full) {
        addShapes(ShapeMaterials.add(name, full.block, full.meta), Shape.SLAB, Shape.DOUBLE_SLAB);
    }

    /** The tag stone_tool_materials and stone_crafting_materials. */
    public static void addStoneTools(ItemStack stone) {
        tool(Items.stone_sword, stone, "#", "#", "/");
        tool(Items.stone_shovel, stone, "#", "/", "/");
        tool(Items.stone_pickaxe, stone, "###", " / ", " / ");
        tool(Items.stone_axe, stone, "##", "#/", " /");
        tool(Items.stone_hoe, stone, "##", " /", " /");
        GameRegistry.addRecipe(new ItemStack(Blocks.furnace), "###", "# #", "###", '#', stone);
        GameRegistry.addRecipe(new ItemStack(Items.brewing_stand), " / ", "###", '#', stone, '/', Items.blaze_rod);
    }

    private static void tool(Item result, Object stone, String... pattern) {
        GameRegistry.addRecipe(new ShapedOreRecipe(result, pattern, '#', stone, '/', "stickWood"));
    }
}
