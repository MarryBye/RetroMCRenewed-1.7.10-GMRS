package com.marrybye.retromcrenewed.modules.pale;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.BlockCubes;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.animals.BeeFlowers;
import com.marrybye.retromcrenewed.modules.boats.BoatWoods;
import com.marrybye.retromcrenewed.modules.building.BuildingParts;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.pale.block.BlockCreakingHeart;
import com.marrybye.retromcrenewed.modules.pale.block.BlockEyeblossom;
import com.marrybye.retromcrenewed.modules.pale.block.BlockHangingMoss;
import com.marrybye.retromcrenewed.modules.pale.block.BlockPaleCarpet;
import com.marrybye.retromcrenewed.modules.pale.block.BlockPaleLeaves;
import com.marrybye.retromcrenewed.modules.pale.block.BlockPaleMoss;
import com.marrybye.retromcrenewed.modules.pale.block.BlockPaleSapling;
import com.marrybye.retromcrenewed.modules.pale.block.BlockResinClump;
import com.marrybye.retromcrenewed.modules.pale.block.ItemEyeblossom;
import com.marrybye.retromcrenewed.modules.pale.block.ItemResinClump;
import com.marrybye.retromcrenewed.modules.pale.block.TileEntityCreakingHeart;
import com.marrybye.retromcrenewed.modules.pale.block.TileEntityResinClump;

import cpw.mods.fml.common.registry.GameRegistry;

public final class PaleBlocks {

    /** The trunk and its stripped and barked kinds, with the axis as in other logs. */
    public static Block log;
    public static Block leaves;
    public static Block sapling;
    public static BlockPaleMoss moss;
    public static BlockPaleCarpet carpet;
    public static BlockHangingMoss hangingMoss;
    public static BlockEyeblossom eyeblossom;
    public static BlockResinClump resinClump;
    public static BlockCreakingHeart creakingHeart;
    public static Item resinBrick;

    private PaleBlocks() {}

    static void init() {
        ModernBlocks.Variant planks = ModernBlocks
            .addCube(BlockCubes.add("pale_oak_planks", 2, 3, Block.soundTypeWood));
        BuildingParts.addWood("pale_oak", planks, "log", "wood", Block.soundTypeWood);
        BoatWoods.add("pale_oak", false, planks.toStack(1));
        log = ModernBlocks.findBlock("pale_oak_log");

        leaves = add("pale_oak_leaves", new BlockPaleLeaves());
        sapling = add("pale_oak_sapling", new BlockPaleSapling());
        moss = add("pale_moss_block", new BlockPaleMoss());
        carpet = add("pale_moss_carpet", new BlockPaleCarpet());
        hangingMoss = add("pale_hanging_moss", new BlockHangingMoss());

        eyeblossom = new BlockEyeblossom();
        GameRegistry.registerBlock(eyeblossom, ItemEyeblossom.class, "eyeblossom");
        for (int meta = BlockEyeblossom.CLOSED; meta <= BlockEyeblossom.OPEN; meta++)
            ModernBlocks.addVariant(eyeblossom.getVariantName(meta), eyeblossom, meta);
        BeeFlowers.add(eyeblossom, 1 << BlockEyeblossom.OPEN);

        resinClump = new BlockResinClump();
        GameRegistry.registerBlock(resinClump, ItemResinClump.class, "resin_clump");
        ModernBlocks.add("resin_clump", resinClump);
        GameRegistry.registerTileEntity(TileEntityResinClump.class, RetroMCRenewed.MODID + ":resin_clump");
        creakingHeart = add("creaking_heart", new BlockCreakingHeart());
        GameRegistry.registerTileEntity(TileEntityCreakingHeart.class, RetroMCRenewed.MODID + ":creaking_heart");

        ModernBlocks.addCube(BlockCubes.add("resin_block", 0, 0, new ModernSound("resin")));
        ModernSound bricks = new ModernSound("resin_bricks");
        ModernBlocks.Variant resinBricks = ModernBlocks.addCube(BlockCubes.add("resin_bricks", 1.5F, 6, bricks));
        BuildingParts.addStone("resin_brick", resinBricks);
        ModernBlocks.addCube(BlockCubes.add("chiseled_resin_bricks", 1.5F, 6, bricks));
        resinBrick = new Item().setUnlocalizedName(RetroMCRenewed.MODID + ".resin_brick")
            .setTextureName(RetroMCRenewed.MODID + ":resin_brick")
            .setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(resinBrick, "resin_brick");
        setFireInfo();
    }

    private static <T extends Block> T add(String name, T block) {
        GameRegistry.registerBlock(block, ItemBlock.class, name);
        ModernBlocks.add(name, block);
        return block;
    }

    private static void setFireInfo() {
        Blocks.fire.setFireInfo(log, 5, 5);
        Blocks.fire.setFireInfo(leaves, 30, 60);
        Blocks.fire.setFireInfo(eyeblossom, 60, 100);
        for (Block plant : new Block[] { moss, carpet, hangingMoss }) Blocks.fire.setFireInfo(plant, 5, 100);
    }
}
