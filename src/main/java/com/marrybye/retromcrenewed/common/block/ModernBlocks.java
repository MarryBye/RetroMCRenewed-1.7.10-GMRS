package com.marrybye.retromcrenewed.common.block;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.item.ItemBlockVariants;
import com.marrybye.retromcrenewed.common.registry.MergedBlocks;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeBlocks;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;

import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Blocks of 26.4 that its villages are made of and that 1.7.10 does not have. They are known by their names of 26.4.
 */
public final class ModernBlocks {

    /** A block together with the metadata of its variant. */
    public static class Variant {

        public final Block block;
        public final int meta;
        /** Only for blocks that share an id through their material. */
        private final ShapeMaterial material;
        private final Shape shape;

        public Variant(Block block, int meta) {
            this(block, meta, null, null);
        }

        private Variant(Block block, int meta, ShapeMaterial material, Shape shape) {
            this.block = block;
            this.meta = meta;
            this.material = material;
            this.shape = shape;
        }

        public Variant(ShapeMaterial material, Shape shape) {
            this(ShapeBlocks.getBlock(material.kind, shape), 0, material, shape);
        }

        /** The same variant with more metadata bits, such as an axis. */
        public Variant withBits(int bits) {
            return new Variant(this.block, this.meta | bits, this.material, this.shape);
        }

        public ItemStack toStack(int count) {
            return this.material != null ? this.material.getStack(this.shape, count)
                : new ItemStack(this.block, count, this.meta);
        }

        /** Tells a block that was just placed what it is made of. */
        public void finish(World world, int x, int y, int z) {
            if (this.material != null) ShapeBlocks.setMaterial(world, x, y, z, this.material);
        }
    }

    /** Woods in the order of the plank metadata. */
    public static final String[] WOODS = { "oak", "spruce", "birch", "jungle", "acacia", "dark_oak" };
    /** Dyes in the order of the wool metadata. */
    public static final String[] COLORS = { "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink",
        "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black" };
    /** The bed of 1.7.10 is red. */
    public static final int RED = 14;
    /** Render type of the blocks with model files, the client sets it. */
    public static int modelRenderId;

    private static final Map<String, Variant> OWN = new LinkedHashMap<String, Variant>();
    /** Items of blocks that have no item of their own, and items without a block. */
    private static final Map<String, ItemStack> ITEMS = new HashMap<>();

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
        return slab == null || slab.material == null ? find("double_" + name)
            : new Variant(slab.material, Shape.DOUBLE_SLAB);
    }

    /** Whether the mod itself has the block or item. */
    public static boolean isOwn(String name) {
        return OWN.containsKey(name) || ITEMS.containsKey(name);
    }

    /** Item of an own block or an own item, or null. */
    public static ItemStack getStack(String name, int count) {
        ItemStack item = ITEMS.get(name);
        if (item != null) return new ItemStack(item.getItem(), count, item.getItemDamage());
        Variant own = OWN.get(name);
        return own != null && (own.material != null || Item.getItemFromBlock(own.block) != null) ? own.toStack(count)
            : null;
    }

    public static Item getItem(String name) {
        ItemStack item = ITEMS.get(name);
        return item == null ? null : item.getItem();
    }

    public static void register(String name, Block block) {
        register(name, block, ItemBlock.class);
    }

    public static void register(String name, Block block, Class<? extends ItemBlock> item) {
        GameRegistry.registerBlock(block, item, name);
        OWN.put(name, new Variant(block, 0));
    }

    /** Lets {@link #find} know a stone of {@link BlockCubes}. */
    public static Variant addCube(ItemStack cube) {
        BlockCubes block = (BlockCubes) Block.getBlockFromItem(cube.getItem());
        Variant variant = new Variant(block, cube.getItemDamage());
        OWN.put(block.getVariantName(variant.meta), variant);
        return variant;
    }

    /** Registers all variants of a pillar. The id has the name of the first one. */
    public static Block registerPillar(BlockPillar block) {
        GameRegistry.registerBlock(block, ItemBlockVariants.class, block.getVariantName(0));
        for (int meta = 0; meta < block.getVariantCount(); meta++) {
            addVariant(block.getVariantName(meta), block, meta);
            if (meta > 0) MergedBlocks.add(block.getVariantName(meta), block, meta, 12);
        }
        return block;
    }

    /** Lets {@link #find} know a block that needs more than its metadata. */
    public static void add(String name, Variant variant) {
        OWN.put(name, variant);
    }

    /** An item of a block that shares its item, or one without a block. */
    public static void addItem(String name, ItemStack item) {
        ITEMS.put(name, item);
    }

    public static Map<String, Variant> getAll() {
        return Collections.unmodifiableMap(OWN);
    }

    /** Lets {@link #find} know a block without an item. */
    public static void add(String name, Block block) {
        OWN.put(name, new Variant(block, 0));
    }

    /** Registers a block that is placed by a separate item. */
    public static void registerWithItem(String name, Block block, ItemStack item) {
        GameRegistry.registerBlock(block, null, name);
        OWN.put(name, new Variant(block, 0));
        ITEMS.put(name, item);
    }

    /** A shape of a material under its name of 26.4, which old worlds and commands know as well. */
    public static void addShape(ShapeMaterial material, Shape shape) {
        material.add(shape);
        OWN.put(material.getName(shape), new Variant(material, shape));
        MergedBlocks.add(material, shape);
    }

    public static void addVariant(String name, Block block, int meta) {
        OWN.put(name, new Variant(block, meta));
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
