package com.marrybye.retromcrenewed.modules.end;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import com.marrybye.retromcrenewed.common.item.ItemSimple;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.building.BuildingParts;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.building.block.BlockPillar;
import com.marrybye.retromcrenewed.modules.end.block.BlockChorusFlower;
import com.marrybye.retromcrenewed.modules.end.block.BlockChorusPlant;
import com.marrybye.retromcrenewed.modules.end.block.BlockEndGateway;
import com.marrybye.retromcrenewed.modules.end.block.BlockEndRod;
import com.marrybye.retromcrenewed.modules.end.block.BlockMobHead;
import com.marrybye.retromcrenewed.modules.end.block.BlockShulkerBox;
import com.marrybye.retromcrenewed.modules.end.item.ItemChorusFruit;
import com.marrybye.retromcrenewed.modules.end.item.ItemElytra;
import com.marrybye.retromcrenewed.modules.end.item.ItemEndCrystal;
import com.marrybye.retromcrenewed.modules.end.item.ItemMobHead;
import com.marrybye.retromcrenewed.modules.end.item.ItemShulkerBox;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityEndGateway;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityMobHead;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityShulkerBox;
import com.marrybye.retromcrenewed.modules.nether.block.BlockNether;
import com.marrybye.retromcrenewed.modules.nether.entity.PiglinItems;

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
    public static Item shulkerShell;
    public static Item elytra;
    public static Block dragonHead;
    public static Block piglinHead;
    /** In the order of wool, and the last one without a dye. */
    public static final BlockShulkerBox[] SHULKER_BOXES = new BlockShulkerBox[17];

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
        shulkerShell = item("shulker_shell", new ItemSimple("shulker_shell", CreativeTabs.tabMaterials));
        elytra = item("elytra", new ItemElytra());
        dragonHead = registerHead("dragon_head", false);
        piglinHead = registerHead("piglin_head", true);
        GameRegistry.registerTileEntity(TileEntityMobHead.class, "RMC_MobHead");
        registerShulkerBox(SHULKER_BOXES.length - 1, "shulker_box", BlockShulkerBox.NO_COLOR);
        for (int color = 0; color < SHULKER_BOXES.length - 1; color++)
            registerShulkerBox(color, DyeColors.getName(color) + "_shulker_box", color);
        GameRegistry.registerTileEntity(TileEntityShulkerBox.class, "RMC_ShulkerBox");
    }

    private static Block registerHead(String name, boolean piglin) {
        Block head = new BlockMobHead(name, piglin);
        ModernBlocks.register(name, head, ItemMobHead.class);
        return head;
    }

    private static void registerShulkerBox(int index, String name, int color) {
        SHULKER_BOXES[index] = new BlockShulkerBox(name, color);
        ModernBlocks.register(name, SHULKER_BOXES[index], ItemShulkerBox.class);
        PiglinItems.addGuarded(SHULKER_BOXES[index]);
    }

    /** The box of a wool colour or the one without a dye. */
    public static Block getShulkerBox(int color) {
        return SHULKER_BOXES[color == BlockShulkerBox.NO_COLOR ? SHULKER_BOXES.length - 1 : color];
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
