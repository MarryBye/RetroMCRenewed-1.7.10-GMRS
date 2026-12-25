package com.marrybye.retromcrenewed.modules.building.block;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import net.minecraft.block.BlockBush;
import net.minecraft.block.IGrowable;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Bush with thorns. Berries can be picked from the third of its four stages on. */
public class BlockSweetBerryBush extends BlockBush implements IGrowable {

    private static final int RIPE = 3;
    private static final int BONE_MEAL = 15;
    private static final DamageSource THORNS = new DamageSource(RetroMCRenewed.MODID + ".sweetBerryBush");

    private static final Set<Class<? extends Entity>> IMMUNE = new HashSet<>();

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockSweetBerryBush() {
        this.setStepSound(new ModernSound("sweet_berry_bush", soundTypeGrass));
        this.disableStats();
        ModernBlocks.setup(this, "sweet_berry_bush", null);
    }

    /** Mobs that thorns neither hurt nor stop. */
    public static void addImmune(Class<? extends Entity> mob) {
        IMMUNE.add(mob);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int age = world.getBlockMetadata(x, y, z);
        float margin = age == 0 ? 0.1875F : age < RIPE ? 0.0625F : 0.0F;
        this.setBlockBounds(margin, 0.0F, margin, 1.0F - margin, age == 0 ? 0.5F : 1.0F, 1.0F - margin);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        super.updateTick(world, x, y, z, random);
        int age = world.getBlockMetadata(x, y, z);
        if (world.getBlock(x, y, z) == this && age < RIPE
            && random.nextInt(5) == 0
            && world.getBlockLightValue(x, y + 1, z) >= 9) {
            world.setBlockMetadataWithNotify(x, y, z, age + 1, 2);
        }
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!(entity instanceof EntityLivingBase) || IMMUNE.contains(entity.getClass())) {
            return;
        }
        double movedX = Math.abs(entity.posX - entity.lastTickPosX);
        double movedZ = Math.abs(entity.posZ - entity.lastTickPosZ);
        entity.motionX *= 0.8D;
        entity.motionY *= 0.75D;
        entity.motionZ *= 0.8D;
        entity.fallDistance = 0.0F;
        if (!world.isRemote && world.getBlockMetadata(x, y, z) > 0 && (movedX >= 0.003D || movedZ >= 0.003D)) {
            entity.attackEntityFrom(THORNS, 1.0F);
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        int age = world.getBlockMetadata(x, y, z);
        ItemStack held = player.getHeldItem();
        boolean isBoneMeal = held != null && held.getItem() == Items.dye && held.getItemDamage() == BONE_MEAL;
        if (age < 2 || age < RIPE && isBoneMeal) {
            return false;
        }
        if (!world.isRemote) {
            this.dropBlockAsItem(world, x, y, z, this.getBerries(world.rand, age, 0));
            world.setBlockMetadataWithNotify(x, y, z, 1, 2);
            world.playSoundEffect(
                x + 0.5D,
                y + 0.5D,
                z + 0.5D,
                RetroMCRenewed.MODID + ":block.sweet_berry_bush.pick_berries",
                1.0F,
                0.8F + world.rand.nextFloat() * 0.4F);
        }
        return true;
    }

    private ItemStack getBerries(Random random, int age, int fortune) {
        int count = (age >= RIPE ? 2 : 1) + random.nextInt(2 + fortune);
        return new ItemStack(ModernBlocks.getItem("sweet_berries"), count);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
        if (meta >= 2) {
            drops.add(this.getBerries(world.rand, meta, fortune));
        }
        return drops;
    }

    /** Whether bone meal can be used. */
    @Override
    public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
        return world.getBlockMetadata(x, y, z) < RIPE;
    }

    /** Whether bone meal succeeds. */
    @Override
    public boolean func_149852_a(World world, Random random, int x, int y, int z) {
        return true;
    }

    /** Growth by bone meal. */
    @Override
    public void func_149853_b(World world, Random random, int x, int y, int z) {
        world.setBlockMetadataWithNotify(x, y, z, Math.min(RIPE, world.getBlockMetadata(x, y, z) + 1), 2);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Item getItem(World world, int x, int y, int z) {
        return ModernBlocks.getItem("sweet_berries");
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return 0;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return this.icons[Math.min(RIPE, meta)];
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.icons = new IIcon[RIPE + 1];
        for (int i = 0; i <= RIPE; ++i) {
            this.icons[i] = register.registerIcon(this.getTextureName() + "_stage" + i);
        }
    }
}
