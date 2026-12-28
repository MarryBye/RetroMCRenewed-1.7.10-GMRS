package com.marrybye.retromcrenewed.modules.trees;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;

/** A tree on its way to the ground. It turns around the foot of its trunk and leaves its drops where it lies. */
public class EntityFallingTree extends Entity implements IEntityAdditionalSpawnData {

    /** A block of the tree, counted from its foot. */
    public static final class Part {

        public final int x;
        public final int y;
        public final int z;
        public final Block block;
        public final int meta;

        Part(int x, int y, int z, Block block, int meta) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.block = block;
            this.meta = meta;
        }
    }

    private static final int COMPOUND = 10;
    private static final float START = 0.03F;
    private static final float FLAT = (float) Math.PI / 2;
    /** The acceleration in blocks per tick, more than real so that nobody has to wait. */
    private static final float GRAVITY = 0.1F;
    private static final float SLOWEST = 0.004F;
    /** A tree with a trunk of thousands of leaves is shown without its last ones. */
    private static final int MAX_PARTS = 6000;
    private static final int SPLINTERS = 60;

    private final List<Part> parts = new ArrayList<>();
    private final List<ItemStack> drops = new ArrayList<>();
    private Block log;
    private int logMeta;
    private int height;
    private float directionX = 1;
    private float directionZ;
    private float angle = START;
    private float lastAngle = START;
    private float speed;
    private boolean hasLanded;

    public EntityFallingTree(World world) {
        super(world);
        this.setSize(1, 1);
        this.noClip = true;
        this.ignoreFrustumCheck = true;
    }

    EntityFallingTree(World world, Tree tree, EntityPlayer player, List<ItemStack> drops) {
        this(world);
        ChunkCoordinates foot = tree.logs.stream()
            .min(Comparator.comparingInt(log -> log.posY))
            .get();
        int top = foot.posY;
        for (ChunkCoordinates log : tree.logs) {
            top = Math.max(top, log.posY);
            // What has been chopped away does not fall.
            if (world.getBlock(log.posX, log.posY, log.posZ) != TreesModule.choppedLog) this.addPart(foot, log);
        }
        for (ChunkCoordinates leaf : tree.leaves) this.addPart(foot, leaf);
        this.height = top - foot.posY + 1;
        this.log = tree.getKind();
        this.logMeta = tree.getKindMeta();
        this.drops.addAll(drops);
        double x = foot.posX + 0.5D - player.posX;
        double z = foot.posZ + 0.5D - player.posZ;
        double length = Math.sqrt(x * x + z * z);
        if (length > 0.01D) {
            this.directionX = (float) (x / length);
            this.directionZ = (float) (z / length);
        }
        this.setPosition(foot.posX + 0.5D, foot.posY, foot.posZ + 0.5D);
    }

    void addDrops(List<ItemStack> more) {
        this.drops.addAll(more);
    }

    private void addPart(ChunkCoordinates foot, ChunkCoordinates at) {
        int x = at.posX - foot.posX;
        int z = at.posZ - foot.posZ;
        if (this.parts.size() >= MAX_PARTS || Math.abs(x) > Byte.MAX_VALUE || Math.abs(z) > Byte.MAX_VALUE) return;
        this.parts.add(
            new Part(
                x,
                Math.max(0, at.posY - foot.posY),
                z,
                this.worldObj.getBlock(at.posX, at.posY, at.posZ),
                this.worldObj.getBlockMetadata(at.posX, at.posY, at.posZ)));
    }

    @Override
    protected void entityInit() {}

    public List<Part> getTreeParts() {
        return this.parts;
    }

    public float getDirectionX() {
        return this.directionX;
    }

    public float getDirectionZ() {
        return this.directionZ;
    }

    public float getAngle(float partialTicks) {
        return this.lastAngle + (this.angle - this.lastAngle) * partialTicks;
    }

    @Override
    public void onUpdate() {
        this.lastAngle = this.angle;
        if (this.hasLanded) return;
        this.speed += Math.max(SLOWEST, GRAVITY / Math.max(1, this.height)) * MathHelper.sin(this.angle);
        this.angle = Math.min(FLAT, this.angle + this.speed);
        if (this.angle < FLAT && !this.touchesGround()) return;
        this.hasLanded = true;
        if (this.worldObj.isRemote) this.showSplinters();
        else this.land();
    }

    private double getTrunkX(double along) {
        return this.posX + this.directionX * MathHelper.sin(this.angle) * along;
    }

    private double getTrunkY(double along) {
        return this.posY + MathHelper.cos(this.angle) * along;
    }

    private double getTrunkZ(double along) {
        return this.posZ + this.directionZ * MathHelper.sin(this.angle) * along;
    }

    private boolean touchesGround() {
        for (int along = 2; along <= this.height; along++) {
            int x = MathHelper.floor_double(this.getTrunkX(along));
            int y = MathHelper.floor_double(this.getTrunkY(along));
            int z = MathHelper.floor_double(this.getTrunkZ(along));
            if (!this.worldObj.blockExists(x, y, z)) continue;
            Block block = this.worldObj.getBlock(x, y, z);
            if (block.getMaterial()
                .blocksMovement() && !block.isLeaves(this.worldObj, x, y, z)) return true;
        }
        return false;
    }

    private void land() {
        this.playSound("dig.wood", 2, 0.5F);
        this.playSound("dig.grass", 2, 0.6F);
        for (ItemStack stack : this.drops) {
            // Large stacks are scattered along the trunk.
            while (stack.stackSize > 0) {
                ItemStack part = stack.splitStack(Math.min(stack.stackSize, 4 + this.rand.nextInt(5)));
                double along = this.rand.nextDouble() * this.height;
                EntityItem item = new EntityItem(
                    this.worldObj,
                    this.getTrunkX(along),
                    this.getTrunkY(along) + 0.5D,
                    this.getTrunkZ(along),
                    part);
                item.delayBeforeCanPickup = 10;
                this.worldObj.spawnEntityInWorld(item);
            }
        }
        this.drops.clear();
        this.setDead();
    }

    private void showSplinters() {
        for (int i = 0; i < SPLINTERS && !this.parts.isEmpty(); i++) {
            Part part = this.parts.get(this.rand.nextInt(this.parts.size()));
            // The height above the foot lies along the fall now, and what was in front is below.
            double forward = part.x * this.directionX + part.z * this.directionZ;
            double beside = part.z * this.directionX - part.x * this.directionZ;
            this.worldObj.spawnParticle(
                "blockdust_" + Block.getIdFromBlock(part.block) + "_" + (part.meta & 15),
                this.getTrunkX(part.y) - beside * this.directionZ,
                Math.max(this.posY + 0.2D, this.getTrunkY(part.y) - forward * MathHelper.sin(this.angle)),
                this.getTrunkZ(part.y) + beside * this.directionX,
                this.rand.nextGaussian() * 0.1D,
                0.15D,
                this.rand.nextGaussian() * 0.1D);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isInRangeToRenderDist(double distance) {
        return true;
    }

    /** Only the drops: after loading the world the tree lies on the ground. */
    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (ItemStack stack : this.drops) list.appendTag(stack.writeToNBT(new NBTTagCompound()));
        tag.setTag("drops", list);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        NBTTagList list = tag.getTagList("drops", COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) {
            ItemStack stack = ItemStack.loadItemStackFromNBT(list.getCompoundTagAt(i));
            if (stack != null) this.drops.add(stack);
        }
        this.angle = FLAT;
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeFloat(this.directionX);
        buffer.writeFloat(this.directionZ);
        buffer.writeFloat(this.angle);
        buffer.writeFloat(this.speed);
        buffer.writeShort(this.height);
        buffer.writeShort(this.parts.size());
        for (Part part : this.parts) {
            buffer.writeByte(part.x);
            buffer.writeByte(part.y);
            buffer.writeByte(part.z);
            buffer.writeShort(Block.getIdFromBlock(part.block) << 4 | part.meta & 15);
        }
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        this.directionX = buffer.readFloat();
        this.directionZ = buffer.readFloat();
        this.angle = this.lastAngle = buffer.readFloat();
        this.speed = buffer.readFloat();
        this.height = buffer.readShort();
        int count = buffer.readShort();
        for (int i = 0; i < count; i++) {
            int x = buffer.readByte();
            int y = buffer.readUnsignedByte();
            int z = buffer.readByte();
            int block = buffer.readUnsignedShort();
            this.parts.add(new Part(x, y, z, Block.getBlockById(block >> 4), block & 15));
        }
    }
}
