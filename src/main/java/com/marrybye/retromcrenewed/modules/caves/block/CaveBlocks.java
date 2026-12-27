package com.marrybye.retromcrenewed.modules.caves.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.block.BeeFlowers;
import com.marrybye.retromcrenewed.common.block.BlockCubes;

import cpw.mods.fml.common.registry.GameRegistry;

/** Blocks of the cave update: dripstone, lush, ice and hot caves. */
public final class CaveBlocks {

    public static Block dripstoneBlock;
    public static Block pointedDripstone;
    public static Block calcite;
    public static Block scorchedStone;
    public static Block mossBlock;
    public static Block mossCarpet;
    public static Block rootedDirt;
    public static Block hangingRoots;
    public static Block azalea;
    public static Block azaleaLeaves;
    public static Block sporeBlossom;
    public static Block caveVines;
    public static Block bigDripleaf;
    public static Block bigDripleafStem;
    public static Block smallDripleaf;
    public static Block icicle;
    public static Block iceCrystal;
    public static Block brittleIce;
    public static Block frostedIce;
    public static Block redDripstoneBlock;
    public static Block pointedRedDripstone;
    public static Block emberCrystal;
    public static Block brittleCrust;
    public static Block sulfur;
    public static ItemStack polishedSulfur;
    public static ItemStack sulfurBricks;
    public static ItemStack chiseledSulfur;
    public static Block potentSulfur;
    public static Block sulfurSpike;
    public static Block sulfurCrystal;
    public static Block cinnabar;
    public static ItemStack polishedCinnabar;
    public static ItemStack cinnabarBricks;
    public static ItemStack chiseledCinnabar;
    public static Block tuff;
    public static ItemStack packedIceBricks;
    public static ItemStack chiseledPackedIce;
    public static Block snowBricks;
    public static ItemStack scorchedStoneBricks;
    public static ItemStack chiseledScorchedStone;

    private CaveBlocks() {}

    public static void init() {
        dripstoneBlock = register(
            new BlockCaveStone("dripstone_block", CaveSound.DRIPSTONE_BLOCK, 1.5F, 1.0F),
            "dripstone_block",
            ItemBlock.class);
        pointedDripstone = decoration(new BlockPointedDripstone(false), "pointed_dripstone", ItemBlockSpeleothem.class);
        calcite = register(new BlockCaveStone("calcite", CaveSound.CALCITE, 0.75F, 0.75F), "calcite", ItemBlock.class);
        // Strength and recoloured texture of the 26.4 smooth basalt.
        scorchedStone = register(
            new BlockCaveStone("scorched_stone", Block.soundTypeStone, 1.25F, 4.2F),
            "scorched_stone",
            ItemBlock.class);
        mossBlock = register(new BlockMoss(), "moss_block", ItemBlock.class);
        mossCarpet = decoration(new BlockMossCarpet(), "moss_carpet", ItemBlock.class);
        rootedDirt = register(new BlockRootedDirt(), "rooted_dirt", ItemBlock.class);
        hangingRoots = decoration(new BlockHangingRoots(), "hanging_roots", ItemBlock.class);
        azalea = decoration(new BlockAzalea(), "azalea", ItemBlockVariants.class);
        azaleaLeaves = decoration(new BlockAzaleaLeaves(), "azalea_leaves", ItemBlockVariants.class);
        sporeBlossom = decoration(new BlockSporeBlossom(), "spore_blossom", ItemBlock.class);
        BeeFlowers.add(sporeBlossom);
        BeeFlowers.add(azalea, BeeFlowers.FLOWERING);
        BeeFlowers.add(azaleaLeaves, BeeFlowers.FLOWERING);
        bigDripleaf = decoration(new BlockBigDripleaf(), "big_dripleaf", ItemBlock.class);
        smallDripleaf = decoration(new BlockSmallDripleaf(), "small_dripleaf", ItemBlock.class);
        icicle = decoration(new BlockIcicle(), "icicle", ItemBlockSpeleothem.class);
        iceCrystal = decoration(new BlockIceCrystal("ice_crystal", 4), "ice_crystal", ItemBlock.class);
        brittleIce = register(new BlockBrittleIce(true), "brittle_ice", ItemBlock.class);
        frostedIce = new BlockFrostedIce();
        GameRegistry.registerBlock(frostedIce, null, "frosted_ice");
        redDripstoneBlock = register(
            new BlockCaveStone("red_dripstone_block", CaveSound.DRIPSTONE_BLOCK, 1.5F, 1.0F),
            "red_dripstone_block",
            ItemBlock.class);
        pointedRedDripstone = decoration(
            new BlockPointedDripstone(true),
            "pointed_red_dripstone",
            ItemBlockSpeleothem.class);
        emberCrystal = decoration(new BlockIceCrystal("ember_crystal", 9), "ember_crystal", ItemBlock.class);
        brittleCrust = register(new BlockBrittleIce(false), "brittle_crust", ItemBlock.class);
        bigDripleafStem = new BlockDripleafStem().setBlockName("big_dripleaf");
        GameRegistry.registerBlock(bigDripleafStem, null, "big_dripleaf_stem");
        caveVines = new BlockCaveVines().setBlockName("cave_vines");
        GameRegistry.registerBlock(caveVines, null, "cave_vines");
        initSulfur();
        initBricks();
    }

    private static void initSulfur() {
        sulfur = stone("sulfur", CaveSound.SULFUR);
        polishedSulfur = cube("polished_sulfur", CaveSound.SULFUR);
        sulfurBricks = cube("sulfur_bricks", CaveSound.SULFUR);
        chiseledSulfur = cube("chiseled_sulfur", CaveSound.SULFUR);
        potentSulfur = register(new BlockPotentSulfur(), "potent_sulfur", ItemBlock.class);
        sulfurSpike = decoration(new BlockSulfurSpike(), "sulfur_spike", ItemBlockSpeleothem.class);
        sulfurCrystal = decoration(new BlockIceCrystal("sulfur_crystal", 6), "sulfur_crystal", ItemBlock.class);
        cinnabar = stone("cinnabar", CaveSound.CINNABAR);
        polishedCinnabar = cube("polished_cinnabar", CaveSound.CINNABAR);
        cinnabarBricks = cube("cinnabar_bricks", CaveSound.CINNABAR);
        chiseledCinnabar = cube("chiseled_cinnabar", CaveSound.CINNABAR);
        tuff = register(new BlockTuff(), "tuff", ItemBlock.class);
        CaveShapes.register("sulfur", new ItemStack(sulfur), polishedSulfur, sulfurBricks);
        CaveShapes.register("cinnabar", new ItemStack(cinnabar), polishedCinnabar, cinnabarBricks);
    }

    /** Building blocks of the ice caves from 26.4 and their counterparts for the hot caves. */
    private static void initBricks() {
        packedIceBricks = BlockCubes.add("packed_ice_bricks", 0.5F, 0.5F, CaveSound.PACKED_ICE);
        chiseledPackedIce = BlockCubes.add("chiseled_packed_ice", 0.5F, 0.5F, CaveSound.PACKED_ICE);
        snowBricks = register(
            new BlockCaveStone(Material.craftedSnow, "shovel", "snow_bricks", Block.soundTypeSnow, 0.6F, 0.6F),
            "snow_bricks",
            ItemBlock.class);
        scorchedStoneBricks = BlockCubes.add("scorched_stone_bricks", 1.25F, 4.2F, Block.soundTypeStone);
        chiseledScorchedStone = BlockCubes.add("chiseled_scorched_stone", 1.25F, 4.2F, Block.soundTypeStone);
        CaveShapes.register("packed_ice_brick", packedIceBricks);
        CaveShapes.register("snow_brick", new ItemStack(snowBricks));
        CaveShapes.register("scorched_stone", new ItemStack(scorchedStone), scorchedStoneBricks);
    }

    private static ItemStack cube(String name, Block.SoundType sound) {
        return BlockCubes.add(name, 1.5F, 6, sound);
    }

    private static Block stone(String name, Block.SoundType sound) {
        return register(new BlockCaveStone(name, sound, 1.5F, 6.0F), name, ItemBlock.class);
    }

    private static Block register(Block block, String name, Class<? extends ItemBlock> item) {
        block.setBlockName(name)
            .setCreativeTab(CreativeTabs.tabBlock);
        return GameRegistry.registerBlock(block, item, name);
    }

    private static Block decoration(Block block, String name, Class<? extends ItemBlock> item) {
        return register(block, name, item).setCreativeTab(CreativeTabs.tabDecorations);
    }
}
