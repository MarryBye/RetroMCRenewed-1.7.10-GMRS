package com.marrybye.retromcrenewed.modules.village.world;

import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;

import com.marrybye.retromcrenewed.common.world.structure.GroundPad;
import com.marrybye.retromcrenewed.common.world.structure.Orientation;
import com.marrybye.retromcrenewed.common.world.structure.VillageGround;

/** One template or decoration of a modern village. Must keep its public empty constructor for loading. */
public class VillagePiece extends StructureComponent {

    /** Name of the template or feature. */
    private String name;
    private boolean feature;
    private String rules;
    private boolean rigid;
    private int x;
    private int y;
    private int z;
    private int rotation;

    public VillagePiece() {}

    protected VillagePiece(TemplatePool.Element element, int x, int y, int z, int rotation, StructureBoundingBox box) {
        super(0);
        this.name = element.name;
        this.feature = element.feature;
        this.rules = element.rules;
        this.rigid = element.rigid;
        this.x = x;
        this.y = y;
        this.z = z;
        this.rotation = rotation;
        this.boundingBox = box;
    }

    @Override
    protected void func_143012_a(NBTTagCompound tag) {
        tag.setString("Name", this.name);
        tag.setBoolean("Feature", this.feature);
        tag.setString("Rules", this.rules);
        tag.setBoolean("Rigid", this.rigid);
        tag.setIntArray("Pos", new int[] { this.x, this.y, this.z });
        tag.setByte("Rot", (byte) this.rotation);
    }

    @Override
    protected void func_143011_b(NBTTagCompound tag) {
        this.name = tag.getString("Name");
        this.feature = tag.getBoolean("Feature");
        this.rules = tag.getString("Rules");
        this.rigid = tag.getBoolean("Rigid");
        int[] pos = tag.getIntArray("Pos");
        if (pos.length == 3) {
            this.x = pos[0];
            this.y = pos[1];
            this.z = pos[2];
        }
        this.rotation = tag.getByte("Rot") & 3;
    }

    /** Whether the air of the templates replaces what is there. */
    protected boolean placesAir() {
        return false;
    }

    protected String getLootFolder() {
        return "village/";
    }

    /** Where the structure begins, for rules that depend on the height. */
    protected int getStartHeight() {
        return this.y;
    }

    /** @param table name of the loot table without its folder */
    protected void fillChest(IInventory chest, Random random, String table) {
        VillageLoot.fillFrom(chest, random, this.getLootFolder() + table);
    }

    /** Blocks that only a structure further up knows. Returns whether it has placed one. */
    protected boolean placeOwn(World world, int x, int y, int z, TemplateBlock block, int rotation) {
        return false;
    }

    /** The same for the features of its pools, at their height in the plan. */
    protected boolean placeFeature(World world, Random random, String name, int x, int y, int z) {
        return false;
    }

    protected int getRotation() {
        return this.rotation;
    }

    protected void spawnResident(World world, double x, double y, double z, NBTTagCompound tag) {
        VillageResidents.spawn(world, x, y, z, tag);
    }

    @Override
    public boolean addComponentParts(World world, Random random, StructureBoundingBox area) {
        boolean needsGround = this.feature || !this.rigid;
        this.place(
            world,
            random,
            area,
            needsGround ? new VillageGround(world, area, Collections.<GroundPad>emptyList()) : null);
        return true;
    }

    void place(World world, Random random, StructureBoundingBox area, VillageGround ground) {
        if (this.feature) {
            if (area.isVecInside(this.x, this.y, this.z)) {
                if (!this.placeFeature(world, random, this.name, this.x, this.y, this.z)) VillageFeatures
                    .place(this.name, world, random, this.x, ground.getHeight(this.x, this.z) + 1, this.z);
            }
            return;
        }
        StructureTemplate template = StructureTemplate.get(this.name);
        BlockRules blockRules = BlockRules.get(this.rules);
        for (StructureTemplate.Entry entry : template.entries) {
            int blockX = this.x + Orientation.transformX(entry.x, entry.z, Orientation.MIRROR_NONE, this.rotation);
            int blockZ = this.z + Orientation.transformZ(entry.x, entry.z, Orientation.MIRROR_NONE, this.rotation);
            if (area.isVecInside(blockX, area.minY, blockZ)) {
                int blockY = entry.y + (this.rigid ? this.y : ground.getHeight(blockX, blockZ));
                if (area.isVecInside(blockX, blockY, blockZ)) {
                    this.placeBlock(world, random, blockX, blockY, blockZ, entry, blockRules);
                }
            } else if (this.rigid && entry.block.needsSupport()
                && isNextTo(area, blockX, blockZ)
                && world.isAirBlock(blockX, this.y + entry.y, blockZ)) {
                    // Fell off when its area was built, because the wall that holds it was still missing.
                    this.placeBlock(world, random, blockX, this.y + entry.y, blockZ, entry, blockRules);
                }
        }
        this.placeResidents(world, area, template.residents);
    }

    private static boolean isNextTo(StructureBoundingBox area, int blockX, int blockZ) {
        return blockX >= area.minX - 1 && blockX <= area.maxX + 1 && blockZ >= area.minZ - 1 && blockZ <= area.maxZ + 1;
    }

    private void placeBlock(World world, Random random, int blockX, int blockY, int blockZ,
        StructureTemplate.Entry entry, BlockRules blockRules) {
        TemplateBlock block = entry.block;
        if (block.isJigsaw() && entry.tile != null) {
            block = TemplateBlock.parse(getFinalState(entry.tile));
        }
        if (block.isAir() && !this.placesAir() || block.isVoid() || block.isMarker()) {
            return;
        }
        Block current = world.getBlock(blockX, blockY, blockZ);
        TemplateBlock changed = blockRules
            .apply(block, current, blockX, blockY, blockZ, blockY - this.getStartHeight());
        if (changed.isAir()) {
            if (this.placesAir()) {
                world.setBlock(blockX, blockY, blockZ, Blocks.air, 0, 2);
            }
            return;
        }
        if (!this.placeOwn(world, blockX, blockY, blockZ, changed, this.rotation)) {
            world.restoringBlockSnapshots = true;
            try {
                // Without drops of blocks that have no support yet.
                changed.place(
                    world,
                    blockX,
                    blockY,
                    blockZ,
                    Orientation.MIRROR_NONE,
                    this.rotation,
                    changed == entry.block ? entry.tile : null);
            } finally {
                world.restoringBlockSnapshots = false;
            }
        }
        // Chests of our own as well: the copper ones of camps hold the maps to large structures.
        if (changed == entry.block && entry.tile != null) {
            TileEntity tile = world.getTileEntity(blockX, blockY, blockZ);
            String table = entry.tile.getString("LootTable");
            if (tile instanceof IInventory && !table.isEmpty()) {
                this.fillChest((IInventory) tile, random, table.substring(table.lastIndexOf('/') + 1));
            }
        }
    }

    private static String getFinalState(NBTTagCompound jigsaw) {
        return jigsaw.hasKey("final_state") ? jigsaw.getString("final_state") : "minecraft:air";
    }

    private void placeResidents(World world, StructureBoundingBox area, List<StructureTemplate.Resident> residents) {
        for (StructureTemplate.Resident resident : residents) {
            double entityX = this.x + this.turnX(resident.x, resident.z);
            double entityZ = this.z + this.turnZ(resident.x, resident.z);
            if (area.isVecInside(
                MathHelper.floor_double(entityX),
                MathHelper.floor_double(this.y + resident.y),
                MathHelper.floor_double(entityZ))) {
                this.spawnResident(world, entityX, this.y + resident.y, entityZ, resident.tag);
            }
        }
    }

    /** Positions in blocks turn around the middle of the first block. */
    private double turnX(double posX, double posZ) {
        switch (this.rotation) {
            case 1:
                return 1.0D - posZ;
            case 2:
                return 1.0D - posX;
            case 3:
                return posZ;
            default:
                return posX;
        }
    }

    private double turnZ(double posX, double posZ) {
        switch (this.rotation) {
            case 1:
                return posX;
            case 2:
                return 1.0D - posZ;
            case 3:
                return 1.0D - posX;
            default:
                return posZ;
        }
    }
}
