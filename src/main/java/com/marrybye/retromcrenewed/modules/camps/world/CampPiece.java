package com.marrybye.retromcrenewed.modules.camps.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.inventory.IInventory;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;

import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.building.entity.EntityCushion;
import com.marrybye.retromcrenewed.modules.copper.CopperBlocks;
import com.marrybye.retromcrenewed.modules.copper.CopperFamily;
import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;
import com.marrybye.retromcrenewed.modules.nature.block.BlockSegments;
import com.marrybye.retromcrenewed.modules.pale.PaleBlocks;
import com.marrybye.retromcrenewed.modules.pale.block.BlockCreakingHeart;
import com.marrybye.retromcrenewed.modules.village.world.JigsawLayout;
import com.marrybye.retromcrenewed.modules.village.world.TemplateBlock;
import com.marrybye.retromcrenewed.modules.village.world.VillagePiece;

/** One template or tree of a camp. Must keep its public empty constructor for loading. */
public class CampPiece extends VillagePiece {

    /** Metadata of chests by direction: south, west, north, east. */
    private static final int[] WALL = { 3, 4, 2, 5 };
    private static final String[] HORIZONTAL = { "north", "east", "south", "west" };
    private static final int HANGING = 8;
    /** Leaves with this bit do not decay. */
    private static final int PERSISTENT = 4;

    private String biome;
    private boolean tree;

    public CampPiece() {}

    CampPiece(JigsawLayout.Part part, int offsetY, CampBiome biome) {
        super(part.element, part.x, part.y + offsetY, part.z, part.rotation, move(part.box, offsetY));
        this.biome = biome.id;
        this.tree = part.element.feature;
    }

    private static StructureBoundingBox move(StructureBoundingBox box, int offsetY) {
        StructureBoundingBox moved = new StructureBoundingBox(box);
        moved.offset(0, offsetY, 0);
        return moved;
    }

    boolean isTree() {
        return this.tree;
    }

    @Override
    protected void func_143012_a(NBTTagCompound tag) {
        super.func_143012_a(tag);
        tag.setString("Biome", this.biome);
        tag.setBoolean("Tree", this.tree);
    }

    @Override
    protected void func_143011_b(NBTTagCompound tag) {
        super.func_143011_b(tag);
        this.biome = tag.getString("Biome");
        this.tree = tag.getBoolean("Tree");
    }

    @Override
    protected String getLootFolder() {
        return "chests/";
    }

    @Override
    protected void fillChest(IInventory chest, Random random, String table) {
        super.fillChest(chest, random, table);
        CampMaps.add(chest, random, table, this.biome);
    }

    @Override
    protected boolean placeFeature(World world, Random random, String name, int x, int y, int z) {
        CampTrees.grow(name, world, random, x, y, z);
        return true;
    }

    @Override
    protected boolean placeOwn(World world, int x, int y, int z, TemplateBlock block, int rotation) {
        switch (block.name) {
            case "oxidized_copper_chest":
                set(world, x, y, z, CopperBlocks.chests[CopperFamily.OXIDIZED], WALL[block.getFacing(0, rotation)]);
                return true;
            case "oxidized_copper_lantern": {
                Block lantern = Block.getBlockFromItem(
                    CopperBlocks.lantern.getStack(CopperFamily.OXIDIZED, 1)
                        .getItem());
                set(world, x, y, z, lantern, CopperFamily.OXIDIZED | (block.is("hanging", "true") ? HANGING : 0));
                return true;
            }
            case "oxidized_copper_golem_statue":
                // This mod has no copper golems.
                return true;
            case "powder_snow":
                set(world, x, y, z, ModernItems.getBlock("powder_snow"), 0);
                return true;
            case "leaf_litter":
                return this.placeSegments(world, x, y, z, block, NatureBlocks.leafLitter, "segment_amount", rotation);
            case "pink_petals":
                return this.placeSegments(world, x, y, z, block, NatureBlocks.pinkPetals, "flower_amount", rotation);
            case "wildflowers":
                return this.placeSegments(world, x, y, z, block, NatureBlocks.wildflowers, "flower_amount", rotation);
            case "cherry_leaves":
                set(world, x, y, z, NatureBlocks.cherryLeaves, PERSISTENT);
                return true;
            case "pale_oak_leaves":
                set(world, x, y, z, PaleBlocks.leaves, PERSISTENT);
                return true;
            case "pale_moss_carpet":
                set(world, x, y, z, PaleBlocks.carpet, getCarpet(block, rotation));
                return true;
            case "creaking_heart":
                set(world, x, y, z, PaleBlocks.creakingHeart, BlockCreakingHeart.DORMANT);
                return true;
            case "red_poplar_leaves":
            case "orange_poplar_leaves":
            case "yellow_poplar_leaves":
                set(world, x, y, z, NatureBlocks.poplarLeaves, PERSISTENT | CampTrees.getPoplarColor(block.name));
                return true;
            default:
                return false;
        }
    }

    /** Metadata of a pale moss carpet: 0, or the sides of the part above it. */
    private static int getCarpet(TemplateBlock block, int rotation) {
        int sides = 0;
        if (block.is("bottom", "true")) return sides;
        for (int side = 0; side < HORIZONTAL.length; side++)
            if (!block.is(HORIZONTAL[side], "none")) sides |= 1 << (side + rotation & 3);
        return sides;
    }

    private boolean placeSegments(World world, int x, int y, int z, TemplateBlock block, Block segments, String amount,
        int rotation) {
        // Segments count their directions from the north, templates from the south.
        int direction = block.getFacing(0, rotation) + 2 & 3;
        set(world, x, y, z, segments, BlockSegments.getMeta(direction, block.getInt(amount)));
        return true;
    }

    private static void set(World world, int x, int y, int z, Block block, int meta) {
        world.setBlock(x, y, z, block, meta, 2);
    }

    /** The only entities of the templates are cushions. */
    @Override
    protected void spawnResident(World world, double x, double y, double z, NBTTagCompound tag) {
        if (!"minecraft:cushion".equals(tag.getString("id"))) return;
        float yaw = tag.getTagList("Rotation", 5)
            .func_150308_e(0) + this.getRotation() * 90;
        int color = DyeColors.byName(tag.getString("color"));
        world.spawnEntityInWorld(new EntityCushion(world, x, y, z, yaw, color));
    }
}
