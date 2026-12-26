package com.marrybye.retromcrenewed.modules.copper;

import java.util.function.IntFunction;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.item.ItemBlockVariants;
import com.marrybye.retromcrenewed.common.registry.MergedBlocks;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopper;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperBars;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperBulb;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperChain;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperChest;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperDoor;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperGrate;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperLantern;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperSlab;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperStairs;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperTorch;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperTrapdoor;
import com.marrybye.retromcrenewed.modules.copper.block.BlockLightningRod;
import com.marrybye.retromcrenewed.modules.copper.block.TileEntityCopperChest;
import com.marrybye.retromcrenewed.modules.copper.block.TileEntityLightningRod;
import com.marrybye.retromcrenewed.modules.copper.item.ItemCopperDoor;
import com.marrybye.retromcrenewed.modules.copper.item.ItemCopperFlat;
import com.marrybye.retromcrenewed.modules.copper.item.ItemCopperSlab;

import cpw.mods.fml.common.registry.GameRegistry;

public final class CopperBlocks {

    public static CopperFamily full;
    public static CopperFamily cut;
    public static CopperFamily chiseled;
    public static CopperFamily grate;
    public static CopperFamily bulb;
    public static CopperFamily slab;
    public static CopperFamily stairs;
    public static CopperFamily door;
    public static CopperFamily trapdoor;
    public static CopperFamily bars;
    public static CopperFamily chain;
    public static CopperFamily lantern;
    public static CopperFamily chest;
    public static CopperFamily rod;
    /** In the order of the states. */
    public static Block[] chests;
    public static Block torch;

    private CopperBlocks() {}

    static void init() {
        full = variants("copper", new BlockCopper("copper", "copper"));
        Block cutCopper = new BlockCopper("cut_copper", "copper");
        cut = variants("cut_copper", cutCopper);
        chiseled = variants("chiseled_copper", new BlockCopper("chiseled_copper", "copper"));
        grate = variants("copper_grate", new BlockCopperGrate());
        bulb = halves("copper_bulb", new BlockCopperBulb(false), new BlockCopperBulb(true), ItemBlockVariants.class);
        slab = slabs(cutCopper);
        stairs = each("cut_copper_stairs", state -> new BlockCopperStairs(cutCopper, state));
        trapdoor = each(BlockCopperTrapdoor.KIND, BlockCopperTrapdoor::new);
        bars = bars();
        rod = each(BlockLightningRod.KIND, BlockLightningRod::new);
        chests = new Block[CopperFamily.STATES];
        chest = each(BlockCopperChest.KIND, state -> chests[state] = new BlockCopperChest(state));
        door = doors();
        chain = halves(
            BlockCopperChain.KIND,
            new BlockCopperChain(false),
            new BlockCopperChain(true),
            ItemCopperFlat.class);
        Block lanterns = new BlockCopperLantern();
        GameRegistry.registerBlock(lanterns, ItemCopperFlat.class, BlockCopperLantern.KIND);
        lantern = new CopperFamily(lanterns);
        torch = new BlockCopperTorch();
        ModernBlocks.register("copper_torch", torch);
        GameRegistry.registerTileEntity(TileEntityCopperChest.class, "RMC_CopperChest");
        GameRegistry.registerTileEntity(TileEntityLightningRod.class, "RMC_LightningRod");
    }

    /** Everything that can be waxed as an item. */
    static CopperFamily[] all() {
        return new CopperFamily[] { full, cut, chiseled, grate, bulb, slab, stairs, door, trapdoor, bars, chain,
            lantern, chest, rod };
    }

    private static CopperFamily variants(String kind, Block block) {
        GameRegistry.registerBlock(block, ItemBlockVariants.class, CopperFamily.getName(kind, 0));
        return new CopperFamily(block);
    }

    private static CopperFamily halves(String kind, Block block, Block waxed, Class<? extends ItemBlockVariants> item) {
        GameRegistry.registerBlock(block, item, kind);
        GameRegistry.registerBlock(waxed, item, CopperFamily.getName(kind, CopperFamily.WAXED));
        return new CopperFamily(block, waxed);
    }

    private static CopperFamily each(String kind, IntFunction<Block> factory) {
        Block[] blocks = new Block[CopperFamily.STATES];
        for (int state = 0; state < blocks.length; state++) {
            blocks[state] = factory.apply(state);
            ModernBlocks.register(CopperFamily.getName(kind, state), blocks[state]);
        }
        return new CopperFamily(blocks);
    }

    private static CopperFamily bars() {
        BlockCopperBars block = new BlockCopperBars();
        GameRegistry.registerBlock(block, ItemBlockVariants.class, BlockCopperBars.KIND);
        for (int state = 0; state < CopperFamily.STATES; state++) {
            ModernBlocks.addVariant(block.getVariantName(state), block, state);
            if (state > 0) MergedBlocks.add(block.getVariantName(state), block, state, 0);
        }
        return new CopperFamily(block);
    }

    private static CopperFamily doors() {
        Block[] blocks = new Block[CopperFamily.STATES];
        for (int state = 0; state < blocks.length; state++) blocks[state] = new BlockCopperDoor(state);
        ItemCopperDoor item = new ItemCopperDoor(blocks);
        for (int state = 0; state < blocks.length; state++) ModernBlocks.registerWithItem(
            CopperFamily.getName(BlockCopperDoor.KIND, state),
            blocks[state],
            new ItemStack(item, 1, state));
        return new CopperFamily(blocks);
    }

    private static CopperFamily slabs(Block cutCopper) {
        BlockCopperSlab single = new BlockCopperSlab(cutCopper, false);
        BlockCopperSlab both = new BlockCopperSlab(cutCopper, true);
        both.setSingle(single);
        GameRegistry.registerBlock(single, ItemCopperSlab.class, "cut_copper_slab", single, both, Boolean.FALSE);
        GameRegistry.registerBlock(both, ItemCopperSlab.class, "cut_copper_double_slab", single, both, Boolean.TRUE);
        new CopperFamily(both);
        return new CopperFamily(single);
    }
}
