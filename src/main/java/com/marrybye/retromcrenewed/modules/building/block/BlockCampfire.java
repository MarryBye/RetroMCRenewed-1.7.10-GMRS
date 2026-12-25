package com.marrybye.retromcrenewed.modules.building.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFlintAndSteel;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.client.model.BlockModels;
import com.marrybye.retromcrenewed.common.client.model.IModelBlock;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Campfire that cooks four pieces of food. Metadata: direction (south, west, north, east), 4 when it is out. */
public class BlockCampfire extends BlockContainer implements IModelBlock {

    static final int OUT = 4;
    private static final int SMOKE_HEIGHT = 5;

    private final String name;
    private final int light;
    private final int damage;
    private final ItemStack drop;

    public BlockCampfire(String name, int light, int damage, ItemStack drop) {
        super(Material.wood);
        this.name = name;
        this.light = light;
        this.damage = damage;
        this.drop = drop;
        this.setHardness(2.0F);
        this.setStepSound(soundTypeWood);
        this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.4375F, 1.0F);
        ModernBlocks.setup(this, name, CreativeTabs.tabDecorations);
    }

    static boolean isLit(int meta) {
        return (meta & OUT) == 0;
    }

    private static boolean isLit(World world, int x, int y, int z) {
        return world.getBlock(x, y, z) instanceof BlockCampfire && isLit(world.getBlockMetadata(x, y, z));
    }

    /** Whether the smoke of a campfire below reaches the block. */
    public static boolean isInSmoke(World world, int x, int y, int z) {
        for (int i = 1; i <= SMOKE_HEIGHT; i++) {
            if (isLit(world, x, y - i, z)) return true;
            if (world.getBlock(x, y - i, z)
                .getMaterial()
                .blocksMovement()) return isLit(world, x, y - i - 1, z);
        }
        return false;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityCampfire();
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return world.getBlock(x, y, z) == this && isLit(world.getBlockMetadata(x, y, z)) ? this.light : 0;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int direction = MathHelper.floor_double(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, direction, 2);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        ItemStack held = player.getHeldItem();
        if (held == null) {
            return false;
        }
        boolean lit = isLit(world.getBlockMetadata(x, y, z));
        if (lit && held.getItem() instanceof ItemSpade) {
            if (!world.isRemote) {
                held.damageItem(1, player);
                extinguish(world, x, y, z);
            }
            return true;
        }
        if (!lit && held.getItem() instanceof ItemFlintAndSteel) {
            if (!world.isRemote) {
                held.damageItem(1, player);
                ignite(world, x, y, z);
                world.playSoundEffect(
                    x + 0.5D,
                    y + 0.5D,
                    z + 0.5D,
                    "fire.ignite",
                    1.0F,
                    world.rand.nextFloat() * 0.4F + 0.8F);
            }
            return true;
        }
        if (TileEntityCampfire.getResult(held) == null) {
            return false;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!world.isRemote && tile instanceof TileEntityCampfire
            && ((TileEntityCampfire) tile).add(held)
            && !player.capabilities.isCreativeMode) {
            --held.stackSize;
        }
        return true;
    }

    private static void ignite(World world, int x, int y, int z) {
        world.setBlockMetadataWithNotify(x, y, z, world.getBlockMetadata(x, y, z) & ~OUT, 3);
        world.func_147451_t(x, y, z);
    }

    /** Puts the fire out and drops the food. */
    static void extinguish(World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityCampfire) {
            ((TileEntityCampfire) tile).dropAll();
        }
        world.setBlockMetadataWithNotify(x, y, z, world.getBlockMetadata(x, y, z) | OUT, 3);
        world.func_147451_t(x, y, z);
        world.playSoundEffect(
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            "random.fizz",
            0.5F,
            2.6F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.8F);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (world.isRemote) {
            return;
        }
        boolean lit = isLit(world.getBlockMetadata(x, y, z));
        if (lit && entity instanceof EntityLivingBase) {
            entity.attackEntityFrom(DamageSource.inFire, this.damage);
        } else if (!lit && entity instanceof EntityArrow && entity.isBurning()) {
            ignite(world, x, y, z);
        }
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!world.isRemote && tile instanceof TileEntityCampfire) {
            ((TileEntityCampfire) tile).dropAll();
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    static void drop(World world, int x, int y, int z, ItemStack stack) {
        world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, stack));
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return this.drop.getItem();
    }

    @Override
    public int damageDropped(int meta) {
        return this.drop.getItemDamage();
    }

    @Override
    public int quantityDropped(Random random) {
        return this.drop.stackSize;
    }

    @Override
    protected boolean canSilkHarvest() {
        return true;
    }

    @Override
    protected ItemStack createStackedBlock(int meta) {
        return new ItemStack(this);
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return 0;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Item getItem(World world, int x, int y, int z) {
        return Item.getItemFromBlock(this);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        if (!isLit(world.getBlockMetadata(x, y, z))) {
            return;
        }
        if (random.nextInt(10) == 0) {
            world.playSound(
                x + 0.5D,
                y + 0.5D,
                z + 0.5D,
                "fire.fire",
                0.5F + random.nextFloat(),
                random.nextFloat() * 0.7F + 0.6F,
                false);
        }
        // The soul fire has no sparks.
        if (this.damage == 1 && random.nextInt(5) == 0) {
            world.spawnParticle(
                "lava",
                x + 0.5D,
                y + 0.5D,
                z + 0.5D,
                random.nextFloat() / 2.0F,
                5.0E-5D,
                random.nextFloat() / 2.0F);
        }
    }

    @Override
    public String getModel(int meta) {
        return isLit(meta) ? this.name : "campfire_off";
    }

    @Override
    public int getModelRotation(int meta) {
        return meta & 3;
    }

    @Override
    public int getRenderType() {
        return ModernBlocks.modelRenderId;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public String getItemIconName() {
        return this.getTextureName();
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon(RetroMCRenewed.MODID + ":campfire_log");
        BlockModels.load(register, this.name);
        BlockModels.load(register, "campfire_off");
    }
}
