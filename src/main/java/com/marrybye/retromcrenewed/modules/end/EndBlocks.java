package com.marrybye.retromcrenewed.modules.end;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import com.marrybye.retromcrenewed.common.item.ItemSimple;
import com.marrybye.retromcrenewed.modules.building.BuildingParts;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.building.block.BlockPillar;
import com.marrybye.retromcrenewed.modules.end.block.BlockChorusFlower;
import com.marrybye.retromcrenewed.modules.end.block.BlockChorusPlant;
import com.marrybye.retromcrenewed.modules.end.block.BlockEndGateway;
import com.marrybye.retromcrenewed.modules.end.block.BlockEndRod;
import com.marrybye.retromcrenewed.modules.end.item.ItemChorusFruit;
import com.marrybye.retromcrenewed.modules.end.item.ItemEndCrystal;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityEndGateway;
import com.marrybye.retromcrenewed.modules.nether.block.BlockNether;

import cpw.mods.fml.common.registry.GameRegistry;

/** Blocks and items of the End since 1.9. The hardness and the resistance are those of 26.4. */
public final class EndBlocks {

    public static Block endStoneBricks;
    public static Block purpurBlock;
    public static Block chorusPlant;
    public static Block chorusFlower;
    public static Block endRod;
    public static Block endGateway;
    public static Item endCrystal;
    public static Item chorusFruit;
    public static Item poppedChorusFruit;

    private EndBlocks() {}

    static void init() {
        endStoneBricks = register("end_stone_bricks", new BlockNether("end_stone_bricks", Material.rock, 3, 9));
        BuildingParts.addStone("end_stone_brick", new ModernBlocks.Variant(endStoneBricks, 0));
        purpurBlock = register("purpur_block", new BlockNether("purpur_block", Material.rock, 1.5F, 6));
        BuildingParts.addStairs("purpur", new ModernBlocks.Variant(purpurBlock, 0));
        BuildingParts.addSlab("purpur", new ModernBlocks.Variant(purpurBlock, 0));
        register(
            "purpur_pillar",
            new BlockPillar(
                "purpur_pillar",
                Material.rock,
                "purpur_pillar_side",
                "purpur_pillar_top",
                1.5F,
                6,
                "pickaxe",
                Block.soundTypeStone));
        chorusPlant = register("chorus_plant", new BlockChorusPlant());
        chorusFlower = register("chorus_flower", new BlockChorusFlower());
        endRod = register("end_rod", new BlockEndRod());
        endGateway = new BlockEndGateway();
        GameRegistry.registerBlock(endGateway, null, "end_gateway");
        ModernBlocks.add("end_gateway", endGateway);
        GameRegistry.registerTileEntity(TileEntityEndGateway.class, "RMC_EndGateway");
        endCrystal = item("end_crystal", new ItemEndCrystal());
        chorusFruit = item("chorus_fruit", new ItemChorusFruit());
        poppedChorusFruit = item(
            "popped_chorus_fruit",
            new ItemSimple("popped_chorus_fruit", CreativeTabs.tabMaterials));
    }

    private static Block register(String name, Block block) {
        ModernBlocks.register(name, block);
        return block;
    }

    private static Item item(String name, Item item) {
        GameRegistry.registerItem(item, name);
        return item;
    }
}
