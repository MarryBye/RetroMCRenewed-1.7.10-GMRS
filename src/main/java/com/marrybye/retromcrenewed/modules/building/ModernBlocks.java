package com.marrybye.retromcrenewed.modules.building;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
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
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.item.ItemBlockVariants;
import com.marrybye.retromcrenewed.modules.building.block.BlockBeetroots;
import com.marrybye.retromcrenewed.modules.building.block.BlockCampfire;
import com.marrybye.retromcrenewed.modules.building.block.BlockDirtPath;
import com.marrybye.retromcrenewed.modules.building.block.BlockGlazedTerracotta;
import com.marrybye.retromcrenewed.modules.building.block.BlockIronTrapdoor;
import com.marrybye.retromcrenewed.modules.building.block.BlockLantern;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernBed;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernFence;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernFenceGate;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernSlab;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernStairs;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernStone;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernWall;
import com.marrybye.retromcrenewed.modules.building.block.BlockPillar;
import com.marrybye.retromcrenewed.modules.building.block.BlockPlainWall;
import com.marrybye.retromcrenewed.modules.building.block.BlockRedSandstone;
import com.marrybye.retromcrenewed.modules.building.block.BlockSmoothStone;
import com.marrybye.retromcrenewed.modules.building.block.BlockSweetBerryBush;
import com.marrybye.retromcrenewed.modules.building.block.BlockWoodPillar;
import com.marrybye.retromcrenewed.modules.building.block.TileEntityCampfire;
import com.marrybye.retromcrenewed.modules.building.block.TileEntityModernSign;
import com.marrybye.retromcrenewed.modules.building.item.ItemModernBed;
import com.marrybye.retromcrenewed.modules.building.item.ItemModernSlab;
import com.marrybye.retromcrenewed.modules.building.item.ItemSweetBerries;
import com.marrybye.retromcrenewed.modules.ocean.OceanBlocks;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockComposter;

import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Blocks of 26.4 that its villages are made of and that 1.7.10 does not have. They are known by their names of 26.4.
 */
public final class ModernBlocks {

    /** A block together with the metadata of its variant. */
    public static final class Variant {

        public final Block block;
        public final int meta;

        public Variant(Block block, int meta) {
            this.block = block;
            this.meta = meta;
        }

        /** The same variant with more metadata bits, such as an axis. */
        public Variant withBits(int bits) {
            return new Variant(this.block, this.meta | bits);
        }

        public ItemStack toStack(int count) {
            return new ItemStack(this.block, count, this.meta);
        }
    }

    /** Woods in the order of the plank metadata. */
    public static final String[] WOODS = { "oak", "spruce", "birch", "jungle", "acacia", "dark_oak" };
    /** Dyes in the order of the wool metadata. */
    public static final String[] COLORS = { "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink",
        "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black" };
    static final String[] STONES = { "granite", "polished_granite", "diorite", "polished_diorite", "andesite",
        "polished_andesite" };
    public static final String[] SLABS = { "granite", "polished_granite", "diorite", "polished_diorite", "andesite",
        "polished_andesite", "smooth_sandstone", "mossy_cobblestone" };
    public static final String[] WALLS = { "sandstone", "granite", "diorite", "andesite" };
    /** Number of woods whose logs are in the first of the two log blocks. */
    static final int FIRST_LOGS = 4;
    private static final int RED = 14;
    /** Render type of the blocks with model files, the client sets it. */
    public static int modelRenderId;

    private static final Map<String, Variant> OWN = new LinkedHashMap<String, Variant>();
    /** Items of blocks that have no item of their own, and items without a block. */
    private static final Map<String, Item> ITEMS = new HashMap<String, Item>();

    private static final int BONE_MEAL = 15;
    static final int RED_SAND = 1;
    /** Metadata of cut sandstone, which 1.7.10 calls smooth. */
    static final int CUT = 2;

    private ModernBlocks() {}

    /** The block with a name of 26.4, or null when the config turns these blocks off. */
    public static Variant find(String name) {
        return OWN.get(name);
    }

    /** The block of {@link #find} without its metadata. */
    public static Block findBlock(String name) {
        Variant variant = find(name);
        return variant != null ? variant.block : null;
    }

    /** The double slab of {@link #find}. */
    public static Variant findDoubleSlab(String name) {
        Variant slab = find(name);
        return slab != null && slab.block instanceof BlockModernSlab modern ? new Variant(modern.getOther(), slab.meta)
            : null;
    }

    /** Whether the mod itself has the block or item. */
    public static boolean isOwn(String name) {
        return OWN.containsKey(name) || ITEMS.containsKey(name);
    }

    /** Item of an own block or an own item, or null. */
    public static ItemStack getStack(String name, int count) {
        Item item = ITEMS.get(name);
        if (item != null) {
            return new ItemStack(item, count);
        }
        Variant own = OWN.get(name);
        return own != null && Item.getItemFromBlock(own.block) != null ? own.toStack(count) : null;
    }

    /** Items of the own beds. */
    public static List<Item> getBeds() {
        List<Item> beds = new ArrayList<Item>();
        for (Item item : ITEMS.values()) {
            if (item instanceof ItemModernBed) {
                beds.add(item);
            }
        }
        return beds;
    }

    public static Item getItem(String name) {
        return ITEMS.get(name);
    }

    public static void init() {
        if (!BuildingConfig.enableModernBlocks) {
            return;
        }
        registerWoods();
        registerStones();
        for (int color = 0; color < COLORS.length; ++color) {
            String bed = COLORS[color] + "_bed";
            // The bed of 1.7.10 is the red one.
            if (color != RED) {
                BlockModernBed block = new BlockModernBed(bed);
                registerWithItem(bed, block, new ItemModernBed(block));
            }
            String glazed = COLORS[color] + "_glazed_terracotta";
            register(glazed, new BlockGlazedTerracotta(glazed));
        }
        register("dirt_path", new BlockDirtPath());
        // Blocks of the ocean that villages use as well.
        OWN.put("blue_ice", new Variant(OceanBlocks.blueIce, 0));
        register("lantern", new BlockLantern("lantern", 15));
        register("campfire", new BlockCampfire("campfire", 15, 1, new ItemStack(Items.coal, 2, 1)));
        GameRegistry.registerTileEntity(TileEntityCampfire.class, "vtb_campfire");
        OWN.put("sea_pickle", new Variant(OceanBlocks.seaPickle, 0));
        registerPlants();
        setFireInfo();
        ModernRecipes.init();
        MinecraftForge.EVENT_BUS.register(new ModernToolHandler());
        MinecraftForge.EVENT_BUS.register(new BouncyBeds());
        BuildingModule.LOG.debug("Registered {} blocks of newer versions", OWN.size());
    }

    private static void setFireInfo() {
        for (Map.Entry<String, Variant> entry : OWN.entrySet()) {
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
        for (int i = 1; i < WOODS.length; ++i) {
            String wood = WOODS[i];
            BuildingParts.registerWood(wood, new Variant(Blocks.planks, i));
        }
        GameRegistry.registerTileEntity(TileEntityModernSign.class, "vtb_sign");
        registerPillars("stripped_", "_log");
        registerPillars("stripped_", "_wood");
        registerPillars("", "_wood");
    }

    private static void registerPillars(String prefix, String suffix) {
        for (int part = 0; part < 2; ++part) {
            int from = part * FIRST_LOGS;
            int to = part == 0 ? FIRST_LOGS : WOODS.length;
            String[] names = new String[to - from];
            for (int i = from; i < to; ++i) {
                names[i - from] = prefix + WOODS[i] + suffix;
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
            register(name, new BlockSmoothStone(name));
        }
        for (String name : SLABS) {
            String stairs = name + "_stairs";
            Variant full = "mossy_cobblestone".equals(name) ? new Variant(Blocks.mossy_cobblestone, 0) : find(name);
            if (full != null) {
                register(stairs, new BlockModernStairs(stairs, full));
            }
        }
        BlockModernSlab single = new BlockModernSlab(false);
        BlockModernSlab full = new BlockModernSlab(true);
        single.setOther(full);
        full.setOther(single);
        GameRegistry.registerBlock(single, ItemModernSlab.class, "stone_slab", single, full, Boolean.FALSE);
        GameRegistry.registerBlock(full, ItemModernSlab.class, "double_stone_slab", single, full, Boolean.TRUE);
        for (int i = 0; i < SLABS.length; ++i) {
            addVariant(SLABS[i] + "_slab", single, i);
        }
        String[] names = new String[WALLS.length];
        for (int i = 0; i < names.length; ++i) {
            names[i] = WALLS[i] + "_wall";
        }
        BuildingParts.addStone("mossy_stone_brick", new Variant(Blocks.stonebrick, 1));
        for (Block brick : new Block[] { Blocks.stonebrick, Blocks.brick_block }) {
            String wall = brick == Blocks.stonebrick ? "stone_brick_wall" : "brick_wall";
            register(wall, new BlockPlainWall(wall, new Variant(brick, 0)));
            GameRegistry.addShapedRecipe(getStack(wall, 6), "###", "###", '#', new ItemStack(brick, 1, 0));
        }
        registerRedSandstone();
        BuildingParts.addWall("prismarine", new Variant(OceanBlocks.prismarine, 0));
        register("iron_trapdoor", new BlockIronTrapdoor());
        ModernRecipes.addSquare(new ItemStack(Items.iron_ingot), "iron_trapdoor", 1);
        Block bone = new BlockPillar(
            "bone_block",
            Material.rock,
            "bone_block_side",
            "bone_block_top",
            2,
            2,
            "pickaxe",
            new ModernSound("bone_block"));
        register("bone_block", bone);
        GameRegistry
            .addShapedRecipe(new ItemStack(bone), "###", "###", "###", '#', new ItemStack(Items.dye, 1, BONE_MEAL));
        GameRegistry.addShapelessRecipe(new ItemStack(Items.dye, 9, BONE_MEAL), bone);
        registerVariants("stone_wall", new BlockModernWall(names), ItemBlockVariants.class, names);
    }

    private static void registerRedSandstone() {
        registerVariants("red_sandstone", new BlockRedSandstone(), ItemBlockVariants.class, BlockRedSandstone.NAMES);
        register("smooth_red_sandstone", new BlockSmoothStone("smooth_red_sandstone"));
        BuildingParts.addStone("red_sandstone", find("red_sandstone"));
        BuildingParts.addSlab("cut_red_sandstone", find("cut_red_sandstone"));
        BuildingParts.addSlab("cut_sandstone", new Variant(Blocks.sandstone, CUT));
        BuildingParts.addSlab("smooth_red_sandstone", find("smooth_red_sandstone"));
        BuildingParts.addStairs("smooth_red_sandstone", find("smooth_red_sandstone"));
    }

    private static void registerPlants() {
        BlockBeetroots beetroots = new BlockBeetroots();
        GameRegistry.registerBlock(beetroots, null, "beetroots");
        OWN.put("beetroots", new Variant(beetroots, 0));
        registerItem("beetroot", new ItemFood(1, 0.6F, false), CreativeTabs.tabFood);
        registerItem("beetroot_seeds", new ItemSeeds(beetroots, Blocks.farmland), CreativeTabs.tabMaterials);
        registerItem("beetroot_soup", new ItemSoup(6), CreativeTabs.tabFood);
        BlockComposter.addCompost(ITEMS.get("beetroot_seeds"), 0.3F);
        BlockComposter.addCompost(ITEMS.get("beetroot"), 0.65F);
        BlockSweetBerryBush bush = new BlockSweetBerryBush();
        GameRegistry.registerBlock(bush, null, "sweet_berry_bush");
        OWN.put("sweet_berry_bush", new Variant(bush, 0));
        registerItem("sweet_berries", new ItemSweetBerries(bush), CreativeTabs.tabFood);
        BlockComposter.addCompost(ITEMS.get("sweet_berries"), 0.3F);
        ItemStack pickle = getStack("sea_pickle", 1);
        if (pickle != null) {
            BlockComposter.addCompost(pickle.getItem(), 0.65F);
        }
    }

    public static void register(String name, Block block) {
        register(name, block, ItemBlock.class);
    }

    public static void register(String name, Block block, Class<? extends ItemBlock> item) {
        GameRegistry.registerBlock(block, item, name);
        OWN.put(name, new Variant(block, 0));
    }

    /** Lets {@link #find} know a block without an item. */
    public static void add(String name, Block block) {
        OWN.put(name, new Variant(block, 0));
    }

    /** Registers a block that is placed by a separate item. */
    public static void registerWithItem(String name, Block block, Item item) {
        GameRegistry.registerBlock(block, null, name);
        OWN.put(name, new Variant(block, 0));
        GameRegistry.registerItem(item, "item_" + name);
        ITEMS.put(name, item);
    }

    private static void registerVariants(String id, Block block, Class<? extends ItemBlock> item, String[] names) {
        GameRegistry.registerBlock(block, item, id);
        for (int i = 0; i < names.length; ++i) {
            addVariant(names[i], block, i);
        }
    }

    static void addVariant(String name, Block block, int meta) {
        OWN.put(name, new Variant(block, meta));
    }

    private static void registerItem(String name, Item item, CreativeTabs tab) {
        item.setUnlocalizedName(RetroMCRenewed.MODID + "." + name)
            .setTextureName(RetroMCRenewed.MODID + ":" + name)
            .setCreativeTab(tab);
        GameRegistry.registerItem(item, name);
        ITEMS.put(name, item);
    }

    /** Sets the names every block has and its creative tab, null for blocks that a separate item places. */
    public static <T extends Block> T setup(T block, String name, CreativeTabs tab) {
        block.setBlockName(RetroMCRenewed.MODID + "." + name)
            .setBlockTextureName(RetroMCRenewed.MODID + ":" + name)
            .setCreativeTab(tab);
        return block;
    }

    public static String getKey(String name) {
        return "tile." + RetroMCRenewed.MODID + "." + name;
    }
}
