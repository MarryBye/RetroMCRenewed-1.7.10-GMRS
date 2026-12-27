package com.marrybye.retromcrenewed.modules.animals.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.block.IPistonBlock;
import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.client.model.BlockModels;
import com.marrybye.retromcrenewed.common.client.model.IModelBlock;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** HoneyBlock of 26.4: slows down who walks on it, and who falls along its side slides. */
public class BlockHoney extends Block implements IModelBlock, IPistonBlock {

    private static final String SLIDE = "retromcrenewed:block.honey_block.slide";
    private static final double WIDTH = 0.4375D;
    private static final double HEIGHT = 0.9375D;
    private static final double SLIDE_SPEED = 0.05D;

    /** Mined by hand, and without fire. */
    private static final Material HONEY = new Material(MapColor.adobeColor);

    public BlockHoney() {
        super(HONEY);
        this.setHardness(0);
        this.setStepSound(new ModernSound("honey_block"));
        this.setLightOpacity(1);
        this.setBlockName("retromcrenewed.honey_block");
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return AxisAlignedBB.getBoundingBox(x + 0.0625D, y, z + 0.0625D, x + HEIGHT, y + HEIGHT, z + HEIGHT);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        double feet = entity.boundingBox.minY;
        if (entity.onGround) {
            if (feet >= y + HEIGHT - 1.0E-3D) {
                entity.motionX *= 0.4D;
                entity.motionZ *= 0.4D;
            }
            return;
        }
        if (feet > y + HEIGHT - 1.0E-7D || entity.motionY >= -0.08D) return;
        double distance = WIDTH + entity.width / 2;
        if (Math.abs(x + 0.5D - entity.posX) + 1.0E-7D <= distance
            && Math.abs(z + 0.5D - entity.posZ) + 1.0E-7D <= distance) return;
        // 26.4 gets here after gravity and drag and undoes them, 1.7.10 adds them only afterwards.
        double fall = entity.motionY;
        if (fall < -0.13D) {
            entity.motionX *= -SLIDE_SPEED / fall;
            entity.motionZ *= -SLIDE_SPEED / fall;
        }
        entity.motionY = -SLIDE_SPEED;
        entity.fallDistance = 0;
        if (!(entity instanceof EntityLivingBase || entity instanceof EntityMinecart
            || entity instanceof EntityBoat
            || entity instanceof EntityTNTPrimed)) return;
        if (world.rand.nextInt(5) == 0) entity.playSound(SLIDE, 1, 1);
        if (world.isRemote && world.rand.nextInt(5) == 0) this.showParticles(entity, 5);
    }

    private void showParticles(Entity entity, int count) {
        for (int i = 0; i < count; i++) entity.worldObj.spawnParticle(
            "blockcrack_" + getIdFromBlock(this) + "_0",
            entity.posX,
            entity.boundingBox.minY,
            entity.posZ,
            0,
            0,
            0);
    }

    /** It takes most of the damage. */
    @Override
    public void onFallenUpon(World world, int x, int y, int z, Entity entity, float distance) {
        entity.playSound(SLIDE, 1, 1);
        if (world.isRemote) this.showParticles(entity, 10);
        // The damage is the distance above 3 blocks.
        entity.fallDistance = (distance - 3) * 0.2F + 3;
    }

    public static boolean isStandingOn(Entity entity) {
        return entity.worldObj.getBlock(
            MathHelper.floor_double(entity.posX),
            MathHelper.floor_double(entity.boundingBox.minY - 1.0E-3D),
            MathHelper.floor_double(entity.posZ)) instanceof BlockHoney;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        return world.getBlock(x, y, z) != this && super.shouldSideBeRendered(world, x, y, z, side);
    }

    @Override
    public int getRenderType() {
        return ModernBlocks.modelRenderId;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderBlockPass() {
        return 1;
    }

    @Override
    public String getModel(int meta) {
        return "honey_block";
    }

    @Override
    public int getModelRotation(int meta) {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon("retromcrenewed:honey_block_top");
        BlockModels.load(register, "honey_block");
    }

    @Override
    public Kind getPistonKind() {
        return Kind.CARRYING;
    }
}
