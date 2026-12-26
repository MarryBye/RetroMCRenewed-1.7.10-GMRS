package com.marrybye.retromcrenewed.common.shape;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.BrokenTiles;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeButton;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeCube;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeDoor;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeFence;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeFenceGate;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeHangingSign;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeLog;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapePressurePlate;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeSign;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeSlab;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeStairs;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeTrapdoor;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeWall;
import com.marrybye.retromcrenewed.common.shape.item.ItemShape;
import com.marrybye.retromcrenewed.common.shape.item.ItemShapeDoor;
import com.marrybye.retromcrenewed.common.shape.item.ItemShapeHangingSign;
import com.marrybye.retromcrenewed.common.shape.item.ItemShapeSign;
import com.marrybye.retromcrenewed.common.shape.item.ItemShapeSlab;

import cpw.mods.fml.common.registry.GameRegistry;

/** One block for every shape and kind of material, and what these blocks have in common. */
public final class ShapeBlocks {

    /** Old name of the tile entity of signs. */
    private static final String SIGN_TILE = "vtb_sign";
    public static final String TILE = "shape_material";
    private static final Map<ShapeKind, Map<Shape, Block>> BLOCKS = new EnumMap<>(ShapeKind.class);
    private static Item door;
    private static Item sign;
    private static Item hangingSign;
    /**
     * Whether the creative search also lists what is made of the blocks of other mods. They have a tab of their own.
     */
    public static boolean showForeign;

    private ShapeBlocks() {}

    public static void register() {
        for (ShapeKind kind : ShapeKind.values()) {
            Map<Shape, Block> blocks = new EnumMap<>(Shape.class);
            BLOCKS.put(kind, blocks);
            for (Shape shape : Shape.values()) {
                if (shape.fits(kind)) blocks.put(shape, create(kind, shape));
            }
            blocks.forEach(
                (shape, block) -> GameRegistry.registerBlock(
                    block,
                    shape == Shape.SLAB ? ItemShapeSlab.class : shape.hasBlockItem() ? ItemShape.class : null,
                    getId(kind, shape)));
        }
        door = new ItemShapeDoor();
        GameRegistry.registerItem(door, "shape_door");
        sign = new ItemShapeSign();
        GameRegistry.registerItem(sign, "shape_sign");
        hangingSign = new ItemShapeHangingSign();
        GameRegistry.registerItem(hangingSign, "shape_hanging_sign");
        GameRegistry.registerTileEntity(TileEntityShape.class, RetroMCRenewed.MODID + ":" + TILE);
        GameRegistry.registerTileEntity(TileEntityShapeSign.class, SIGN_TILE);
        ShapeNetwork.register();
        for (ShapeKind kind : new ShapeKind[] { ShapeKind.WOOD, ShapeKind.FIREPROOF_WOOD }) {
            OreDictionary.registerOre("stairWood", any(kind, Shape.STAIRS));
            OreDictionary.registerOre("slabWood", any(kind, Shape.SLAB));
        }
    }

    private static ItemStack any(ShapeKind kind, Shape shape) {
        return new ItemStack(getBlock(kind, shape), 1, OreDictionary.WILDCARD_VALUE);
    }

    public static String getId(ShapeKind kind, Shape shape) {
        return kind.prefix + "_shape" + (shape == Shape.CUBE ? "_cube" : shape.suffix);
    }

    private static Block create(ShapeKind kind, Shape shape) {
        Block block = switch (shape) {
            case CUBE -> new BlockShapeCube(kind);
            case STAIRS -> new BlockShapeStairs(kind);
            case SLAB, DOUBLE_SLAB -> new BlockShapeSlab(kind, shape == Shape.DOUBLE_SLAB);
            case WALL -> new BlockShapeWall(kind);
            case FENCE -> new BlockShapeFence(kind);
            case FENCE_GATE -> new BlockShapeFenceGate(kind);
            case DOOR -> new BlockShapeDoor(kind);
            case TRAPDOOR -> new BlockShapeTrapdoor(kind);
            case BUTTON -> new BlockShapeButton(kind);
            case PRESSURE_PLATE -> new BlockShapePressurePlate(kind);
            case SIGN, WALL_SIGN -> new BlockShapeSign(kind, shape == Shape.SIGN);
            case HANGING_SIGN -> new BlockShapeHangingSign(kind);
            case STRIPPED_LOG -> new BlockShapeLog(kind);
        };
        block.setBlockName(RetroMCRenewed.MODID + "." + getId(kind, shape))
            .setBlockTextureName("stone")
            .setHardness(shape.hardness > 0 ? shape.hardness : 2)
            .setCreativeTab(shape.hasBlockItem() ? getTab(shape) : null)
            .setHarvestLevel(kind.tool, 0);
        // They have sounds of their own.
        if (shape != Shape.HANGING_SIGN) block.setStepSound(
            kind == ShapeKind.WOOL ? Block.soundTypeCloth
                : kind.isWooden() ? Block.soundTypeWood : Block.soundTypeStone);
        return block;
    }

    /** Where 1.7.10 has the same thing. */
    private static CreativeTabs getTab(Shape shape) {
        return switch (shape) {
            case FENCE -> CreativeTabs.tabDecorations;
            case FENCE_GATE, TRAPDOOR, BUTTON, PRESSURE_PLATE -> CreativeTabs.tabRedstone;
            default -> CreativeTabs.tabBlock;
        };
    }

    public static Block getBlock(ShapeKind kind, Shape shape) {
        return BLOCKS.get(kind)
            .get(shape);
    }

    public static Item getItem(ShapeKind kind, Shape shape) {
        return switch (shape) {
            case DOOR -> door;
            case SIGN -> sign;
            case HANGING_SIGN -> hangingSign;
            default -> Item.getItemFromBlock(getBlock(kind, shape));
        };
    }

    /** What the block at the place is made of. */
    public static ShapeMaterial getMaterial(IBlockAccess world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof IShapeTile tile ? tile.getShapeMaterial()
            : ShapeMaterials.getDefault();
    }

    public static void setMaterial(World world, int x, int y, int z, ShapeMaterial material) {
        if (world.getTileEntity(x, y, z) instanceof IShapeTile tile) tile.setShapeMaterial(material);
    }

    /** Places the block of a shape together with its material. */
    public static boolean place(World world, int x, int y, int z, ShapeMaterial material, Shape shape, int meta,
        int flags) {
        if (!world.setBlock(x, y, z, getBlock(material.kind, shape), meta, flags)) return false;
        setMaterial(world, x, y, z, material);
        return true;
    }

    /**
     * Every item with this shape. The creative tabs show only the full blocks of patterns, the search, which has no
     * tab,
     * shows everything.
     */
    public static void list(Item item, CreativeTabs tab, ShapeKind kind, Shape shape, List<ItemStack> list) {
        for (ShapeMaterial material : ShapeMaterials.getAll()) {
            if (kind != null && material.kind != kind || material.isForeign() && (tab != null || !showForeign))
                continue;
            if (material.has(shape)) list.add(new ItemStack(item, 1, material.getNumber()));
            if (tab != null && shape != Shape.CUBE) continue;
            for (ShapeMaterial patterned : material.getPatterns()) {
                if (patterned.has(shape)) list.add(new ItemStack(item, 1, patterned.getNumber()));
            }
        }
    }

    static void update(TileEntity tile) {
        World world = tile.getWorldObj();
        if (world != null && world.isRemote) world.markBlockForUpdate(tile.xCoord, tile.yCoord, tile.zCoord);
    }

    // What ShapeBlockMixin adds to every block

    public static TileEntity createTile(Shape shape) {
        return shape == Shape.SIGN || shape == Shape.WALL_SIGN || shape == Shape.HANGING_SIGN
            ? new TileEntityShapeSign()
            : new TileEntityShape();
    }

    private static ShapeMaterial getMaterialOfDrop(World world, int x, int y, int z) {
        return BrokenTiles.find(world, x, y, z) instanceof IShapeTile tile ? tile.getShapeMaterial()
            : ShapeMaterials.getDefault();
    }

    public static ArrayList<ItemStack> getDrops(Shape shape, World world, int x, int y, int z, int meta) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        // The upper half of a door drops nothing.
        if (shape == Shape.DOOR && (meta & 8) != 0) return drops;
        drops.add(getMaterialOfDrop(world, x, y, z).getStack(shape, shape == Shape.DOUBLE_SLAB ? 2 : 1));
        return drops;
    }

    public static ItemStack getPicked(Shape shape, World world, int x, int y, int z) {
        return getMaterial(world, x, y, z).getStack(shape, 1);
    }

    public static float getHardness(Shape shape, World world, int x, int y, int z) {
        return getMaterial(world, x, y, z).getHardness(shape);
    }

    public static float getResistance(World world, int x, int y, int z) {
        return getMaterial(world, x, y, z).getResistance();
    }

    /** That of planks or wool. */
    public static int getFlammability(ShapeKind kind, Shape shape) {
        if (kind == ShapeKind.WOOL) return 60;
        return kind == ShapeKind.WOOD && shape.burns() ? 20 : 0;
    }

    public static int getFireSpread(ShapeKind kind, Shape shape) {
        if (kind == ShapeKind.WOOL) return 30;
        return kind == ShapeKind.WOOD && shape.burns() ? 5 : 0;
    }
}
