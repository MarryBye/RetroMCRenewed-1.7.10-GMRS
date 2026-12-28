package com.marrybye.retromcrenewed.modules.building;

import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemSoup;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.BlockCubes;
import com.marrybye.retromcrenewed.common.block.BlockPillar;
import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.block.ModernBlocks.Variant;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.block.ToolWork;
import com.marrybye.retromcrenewed.common.item.ItemBlockVariants;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.common.recipe.Compostables;
import com.marrybye.retromcrenewed.common.registry.MergedBlocks;
import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;
import com.marrybye.retromcrenewed.modules.building.block.BlockBeetroots;
import com.marrybye.retromcrenewed.modules.building.block.BlockCampfire;
import com.marrybye.retromcrenewed.modules.building.block.BlockConcrete;
import com.marrybye.retromcrenewed.modules.building.block.BlockConcretePowder;
import com.marrybye.retromcrenewed.modules.building.block.BlockDirtPath;
import com.marrybye.retromcrenewed.modules.building.block.BlockGlazedTerracotta;
import com.marrybye.retromcrenewed.modules.building.block.BlockIronTrapdoor;
import com.marrybye.retromcrenewed.modules.building.block.BlockLantern;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernBed;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernFence;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernFenceGate;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernSlab;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernStone;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernWall;
import com.marrybye.retromcrenewed.modules.building.block.BlockRedSandstone;
import com.marrybye.retromcrenewed.modules.building.block.BlockStrawBed;
import com.marrybye.retromcrenewed.modules.building.block.BlockSweetBerryBush;
import com.marrybye.retromcrenewed.modules.building.block.BlockWoodPillar;
import com.marrybye.retromcrenewed.modules.building.block.TileEntityBed;
import com.marrybye.retromcrenewed.modules.building.block.TileEntityCampfire;
import com.marrybye.retromcrenewed.modules.building.entity.EntityCushion;
import com.marrybye.retromcrenewed.modules.building.item.ItemCushion;
import com.marrybye.retromcrenewed.modules.building.item.ItemModernBed;
import com.marrybye.retromcrenewed.modules.building.item.ItemModernSlab;
import com.marrybye.retromcrenewed.modules.building.item.ItemStrawBed;
import com.marrybye.retromcrenewed.modules.building.item.ItemSweetBerries;

import cpw.mods.fml.common.registry.GameRegistry;

/** The blocks of 26.4 that its villages are made of and that 1.7.10 does not have. */
public final class BuildingBlocks {

    public static final String[] STONES = { "granite", "polished_granite", "diorite", "polished_diorite", "andesite",
        "polished_andesite" };
    public static final String[] SLABS = { "granite", "polished_granite", "diorite", "polished_diorite", "andesite",
        "polished_andesite", "smooth_sandstone", "mossy_cobblestone" };
    public static final String[] WALLS = { "sandstone", "granite", "diorite", "andesite" };
    /** Number of woods whose logs are in the first of the two log blocks. */
    public static final int FIRST_LOGS = 4;
    private static final int BONE_MEAL = 15;
    public static final int RED_SAND = 1;
    /** Colours of glazed terracotta in one block. */
    private static final int GLAZED_COLORS = 4;
    /** Metadata of cut sandstone, which 1.7.10 calls smooth. */
    public static final int CUT = 2;

    private BuildingBlocks() {}

    public static void init() {
        if (!BuildingConfig.enableModernBlocks) {
            return;
        }
        registerWoods();
        registerStones();
        registerBeds();
        registerCampingGear();
        for (int first = 0; first < ModernBlocks.COLORS.length; first += GLAZED_COLORS) {
            BlockGlazedTerracotta block = new BlockGlazedTerracotta(first);
            GameRegistry.registerBlock(block, ItemBlockVariants.class, block.getVariantName(0));
            for (int meta = 0; meta < 16; meta += 4) {
                ModernBlocks.addVariant(block.getVariantName(meta), block, meta);
                if (meta > 0) MergedBlocks.add(block.getVariantName(meta), block, meta, 3);
            }
        }
        registerColored("concrete", new BlockConcrete(), ItemBlockVariants.class);
        registerColored("concrete_powder", new BlockConcretePowder(), BlockConcretePowder.ItemPowder.class);
        ModernBlocks.register("dirt_path", new BlockDirtPath());
        // Blocks of the ocean that villages use as well.
        ModernBlocks.add("blue_ice", ModernItems.getBlock("blue_ice"));
        ModernBlocks.register("lantern", new BlockLantern("lantern", 15));
        ModernBlocks.register("campfire", new BlockCampfire("campfire", 15, 1, new ItemStack(Items.coal, 2, 1)));
        GameRegistry.registerTileEntity(TileEntityCampfire.class, "vtb_campfire");
        ModernBlocks.add("sea_pickle", ModernItems.getBlock("sea_pickle"));
        registerPlants();
        setFireInfo();
        ModernRecipes.init();
        MinecraftForge.EVENT_BUS.register(new ModernToolHandler());
        ToolWork.addStripped(ModernToolHandler::strip);
        MinecraftForge.EVENT_BUS.register(new BouncyBeds());
        BuildingModule.LOG.debug(
            "Registered {} blocks of newer versions",
            ModernBlocks.getAll()
                .size());
    }

    /** A block whose metadata is the colour. */
    private static void registerColored(String name, Block block, Class<? extends ItemBlock> item) {
        GameRegistry.registerBlock(block, item, name);
        for (int color = 0; color < ModernBlocks.COLORS.length; color++) {
            ModernBlocks.addVariant(ModernBlocks.COLORS[color] + "_" + name, block, color);
            MergedBlocks.add(ModernBlocks.COLORS[color] + "_" + name, block, color, 0);
        }
    }

    private static void registerBeds() {
        BlockModernBed block = new BlockModernBed();
        ItemModernBed item = new ItemModernBed(block);
        GameRegistry.registerBlock(block, null, "bed");
        GameRegistry.registerItem(item, "item_bed");
        String tile = RetroMCRenewed.MODID + ":bed";
        GameRegistry.registerTileEntity(TileEntityBed.class, tile);
        for (int color = 0; color < ModernBlocks.COLORS.length; ++color) {
            if (color == ModernBlocks.RED) continue;
            int paint = color;
            String name = BlockModernBed.getName(color);
            ModernBlocks.add(name, new Variant(block, 0) {

                @Override
                public void finish(World world, int x, int y, int z) {
                    BlockModernBed.paint(world, x, y, z, paint);
                }
            });
            ModernBlocks.addItem(name, new ItemStack(item, 1, color));
            MergedBlocks.addColored(name, "item_" + name, block, item, tile, color);
        }
    }

    /** Stairs and slabs of wool, cushions and beds of straw. */
    private static void registerCampingGear() {
        ItemCushion cushion = new ItemCushion();
        GameRegistry.registerItem(cushion, "cushion");
        for (int color = 0; color < ModernBlocks.COLORS.length; color++) {
            String wool = ModernBlocks.COLORS[color] + "_wool";
            BuildingParts.addStairs(wool, new Variant(Blocks.wool, color));
            BuildingParts.addSlab(wool, new Variant(Blocks.wool, color));
            ModernBlocks.addItem(ModernBlocks.COLORS[color] + "_cushion", new ItemStack(cushion, 1, color));
        }
        ModEntityRegistry.register(EntityCushion.class, "cushion", 160, Integer.MAX_VALUE, false);
        BlockStrawBed bed = new BlockStrawBed();
        GameRegistry.registerBlock(bed, null, "straw_bed");
        ModernBlocks.add("straw_bed", bed);
        Item bedItem = new ItemStrawBed(bed);
        GameRegistry.registerItem(bedItem, "item_straw_bed");
        ModernBlocks.addItem("straw_bed", new ItemStack(bedItem));
        Blocks.fire.setFireInfo(bed, 30, 60);
        Compostables.add(bedItem, 0.85F);
    }

    private static void setFireInfo() {
        for (Map.Entry<String, Variant> entry : ModernBlocks.getAll()
            .entrySet()) {
            String name = entry.getKey();
            Block block = entry.getValue().block;
            if (block instanceof BlockWoodPillar) {
                Blocks.fire.setFireInfo(block, 5, 5);
            } else if (block instanceof BlockModernFence || block instanceof BlockModernFenceGate) {
                Blocks.fire.setFireInfo(block, 5, 20);
            } else if ("sweet_berry_bush".equals(name)) {
                Blocks.fire.setFireInfo(block, 60, 100);
            }
        }
    }

    private static void registerWoods() {
        for (int i = 1; i < ModernBlocks.WOODS.length; ++i) {
            String wood = ModernBlocks.WOODS[i];
            BuildingParts.registerWood(ShapeMaterials.add(wood, Blocks.planks, i));
        }
        registerPillars("stripped_", "_log");
        registerPillars("stripped_", "_wood");
        registerPillars("", "_wood");
    }

    private static void registerPillars(String prefix, String suffix) {
        for (int part = 0; part < 2; ++part) {
            int from = part * FIRST_LOGS;
            int to = part == 0 ? FIRST_LOGS : ModernBlocks.WOODS.length;
            String[] names = new String[to - from];
            for (int i = from; i < to; ++i) {
                names[i - from] = prefix + ModernBlocks.WOODS[i] + suffix;
            }
            registerVariants(
                prefix + suffix.substring(1) + (part == 0 ? "" : "2"),
                new BlockWoodPillar(names, from, prefix.isEmpty(), "_log".equals(suffix)),
                ItemBlockVariants.class,
                names);
        }
    }

    private static void registerStones() {
        registerVariants("stone", new BlockModernStone(STONES), ItemBlockVariants.class, STONES);
        for (String name : new String[] { "smooth_stone", "smooth_sandstone" }) {
            ModernBlocks.addCube(
                BlockCubes.add(
                    name,
                    2,
                    6,
                    Block.soundTypePiston,
                    name.equals("smooth_stone") ? "stone_slab_top" : "sandstone_top"));
        }
        for (String name : SLABS) {
            Variant full = "mossy_cobblestone".equals(name) ? new Variant(Blocks.mossy_cobblestone, 0)
                : ModernBlocks.find(name);
            if (full != null) {
                BuildingParts.addShapes(ShapeMaterials.add(name, full.block, full.meta), Shape.STAIRS);
            }
        }
        BlockModernSlab single = new BlockModernSlab(false);
        BlockModernSlab full = new BlockModernSlab(true);
        single.setOther(full);
        full.setOther(single);
        GameRegistry.registerBlock(single, ItemModernSlab.class, "stone_slab", single, full, Boolean.FALSE);
        GameRegistry.registerBlock(full, ItemModernSlab.class, "double_stone_slab", single, full, Boolean.TRUE);
        for (int i = 0; i < SLABS.length; ++i) {
            ModernBlocks.addVariant(SLABS[i] + "_slab", single, i);
            ModernBlocks.addVariant("double_" + SLABS[i] + "_slab", full, i);
        }
        String[] names = new String[WALLS.length];
        for (int i = 0; i < names.length; ++i) {
            names[i] = WALLS[i] + "_wall";
        }
        BuildingParts.addStone("mossy_stone_brick", new Variant(Blocks.stonebrick, 1));
        for (Block brick : new Block[] { Blocks.stonebrick, Blocks.brick_block }) {
            BuildingParts.addWall(brick == Blocks.stonebrick ? "stone_brick" : "brick", new Variant(brick, 0));
        }
        registerRedSandstone();
        BuildingParts.addWall("prismarine", new Variant(ModernItems.getBlock("prismarine"), 0));
        ModernBlocks.register("iron_trapdoor", new BlockIronTrapdoor());
        ModernRecipes.addSquare(new ItemStack(Items.iron_ingot), "iron_trapdoor", 1);
        Block bone = ModernBlocks.registerPillar(
            new BlockPillar(
                Material.rock,
                2,
                2,
                "pickaxe",
                new ModernSound("bone_block"),
                new String[] { "bone_block", "bone_block_side", "bone_block_top" }));
        GameRegistry
            .addShapedRecipe(new ItemStack(bone), "###", "###", "###", '#', new ItemStack(Items.dye, 1, BONE_MEAL));
        GameRegistry.addShapelessRecipe(new ItemStack(Items.dye, 9, BONE_MEAL), bone);
        registerVariants("stone_wall", new BlockModernWall(names), ItemBlockVariants.class, names);
    }

    private static void registerRedSandstone() {
        registerVariants("red_sandstone", new BlockRedSandstone(), ItemBlockVariants.class, BlockRedSandstone.NAMES);
        ModernBlocks.addCube(
            BlockCubes
                .add("smooth_red_sandstone", 2, 6, Block.soundTypePiston, RetroMCRenewed.MODID + ":red_sandstone_top"));
        BuildingParts.addStone("red_sandstone", ModernBlocks.find("red_sandstone"));
        BuildingParts.addSlab("cut_red_sandstone", ModernBlocks.find("cut_red_sandstone"));
        BuildingParts.addSlab("cut_sandstone", new Variant(Blocks.sandstone, CUT));
        BuildingParts.addSlab("smooth_red_sandstone", ModernBlocks.find("smooth_red_sandstone"));
        BuildingParts.addStairs("smooth_red_sandstone", ModernBlocks.find("smooth_red_sandstone"));
    }

    private static void registerPlants() {
        BlockBeetroots beetroots = new BlockBeetroots();
        GameRegistry.registerBlock(beetroots, null, "beetroots");
        ModernBlocks.add("beetroots", beetroots);
        registerItem("beetroot", new ItemFood(1, 0.6F, false), CreativeTabs.tabFood);
        registerItem("beetroot_seeds", new ItemSeeds(beetroots, Blocks.farmland), CreativeTabs.tabMaterials);
        registerItem("beetroot_soup", new ItemSoup(6), CreativeTabs.tabFood);
        Compostables.add(ModernBlocks.getItem("beetroot_seeds"), 0.3F);
        Compostables.add(ModernBlocks.getItem("beetroot"), 0.65F);
        BlockSweetBerryBush bush = new BlockSweetBerryBush();
        GameRegistry.registerBlock(bush, null, "sweet_berry_bush");
        ModernBlocks.add("sweet_berry_bush", bush);
        registerItem("sweet_berries", new ItemSweetBerries(bush), CreativeTabs.tabFood);
        Compostables.add(ModernBlocks.getItem("sweet_berries"), 0.3F);
        ItemStack pickle = ModernBlocks.getStack("sea_pickle", 1);
        if (pickle != null) {
            Compostables.add(pickle.getItem(), 0.65F);
        }
    }

    private static void registerVariants(String id, Block block, Class<? extends ItemBlock> item, String[] names) {
        GameRegistry.registerBlock(block, item, id);
        for (int i = 0; i < names.length; ++i) {
            ModernBlocks.addVariant(names[i], block, i);
        }
    }

    private static void registerItem(String name, Item item, CreativeTabs tab) {
        item.setUnlocalizedName(RetroMCRenewed.MODID + "." + name)
            .setTextureName(RetroMCRenewed.MODID + ":" + name)
            .setCreativeTab(tab);
        GameRegistry.registerItem(item, name);
        ModernBlocks.addItem(name, new ItemStack(item));
    }

}
