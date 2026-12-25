package com.marrybye.retromcrenewed.modules.end;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.block.BlockCubes;
import com.marrybye.retromcrenewed.common.item.ItemSimple;
import com.marrybye.retromcrenewed.common.registry.MergedBlocks;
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
import com.marrybye.retromcrenewed.modules.nether.entity.PiglinItems;

import cpw.mods.fml.common.registry.GameRegistry;

/** Blocks and items of the End since 1.9. The hardness and the resistance are those of 26.4. */
public final class EndBlocks {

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
    private static final String SHULKER_BOX_TILE = "RMC_ShulkerBox";
    public static Block shulkerBox;

    private EndBlocks() {}

    static void init() {
        BuildingParts.addStone(
            "end_stone_brick",
            ModernBlocks.addCube(BlockCubes.add("end_stone_bricks", 3, 9, Block.soundTypeStone)));
        ModernBlocks.Variant purpur = ModernBlocks
            .addCube(BlockCubes.add("purpur_block", 1.5F, 6, Block.soundTypeStone));
        BuildingParts.addStairs("purpur", purpur);
        BuildingParts.addSlab("purpur", purpur);
        ModernBlocks.registerPillar(
            new BlockPillar(
                Material.rock,
                1.5F,
                6,
                "pickaxe",
                Block.soundTypeStone,
                new String[] { "purpur_pillar", "purpur_pillar_side", "purpur_pillar_top" }));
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
        shulkerBox = new BlockShulkerBox();
        ModernBlocks.register("shulker_box", shulkerBox, ItemShulkerBox.class);
        PiglinItems.addGuarded(shulkerBox);
        for (int color = 0; color < DyeColors.COUNT; color++) {
            String name = DyeColors.getName(color) + "_shulker_box";
            MergedBlocks
                .addColored(name, name, shulkerBox, Item.getItemFromBlock(shulkerBox), SHULKER_BOX_TILE, color + 1);
        }
        GameRegistry.registerTileEntity(TileEntityShulkerBox.class, SHULKER_BOX_TILE);
    }

    private static Block registerHead(String name, boolean piglin) {
        Block head = new BlockMobHead(name, piglin);
        ModernBlocks.register(name, head, ItemMobHead.class);
        return head;
    }

    /** The box of a wool colour or the one without a dye. */
    public static ItemStack getShulkerBox(int color) {
        return new ItemStack(shulkerBox, 1, color + 1);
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
