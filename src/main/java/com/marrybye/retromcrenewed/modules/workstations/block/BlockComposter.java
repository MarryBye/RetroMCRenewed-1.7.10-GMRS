package com.marrybye.retromcrenewed.modules.workstations.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.recipe.Compostables;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * 1.14 composter: levels 0..7 fill with compostable items, level 8 is ready to harvest bone meal.
 */
public class BlockComposter extends Block {

    public static int renderId = -1;

    @SideOnly(Side.CLIENT)
    public IIcon topIcon;
    @SideOnly(Side.CLIENT)
    public IIcon sideIcon;
    @SideOnly(Side.CLIENT)
    public IIcon bottomIcon;
    @SideOnly(Side.CLIENT)
    public IIcon readyIcon;
    @SideOnly(Side.CLIENT)
    public IIcon compostIcon;

    public BlockComposter() {
        super(Material.wood);
        this.setHardness(2.0F);
        this.setResistance(2.0F);
        this.setStepSound(soundTypeWood);
        this.setBlockName("retromcrenewed.composter");
        this.setCreativeTab(CreativeTabs.tabDecorations);
        this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        int meta = world.getBlockMetadata(x, y, z);
        if (meta >= 8) {
            if (!world.isRemote) {
                world.setBlockMetadataWithNotify(x, y, z, 0, 2);
                EntityItem item = new EntityItem(world, x + 0.5D, y + 1.0D, z + 0.5D, new ItemStack(Items.dye, 1, 15));
                world.spawnEntityInWorld(item);
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.pop", 0.6F, 1.0F);
            }
            return true;
        }
        ItemStack held = player.getHeldItem();
        if (held == null) {
            return false;
        }
        float chance = Compostables.getChance(held);
        if (chance <= 0.0F) {
            return false;
        }
        if (!world.isRemote) {
            if (world.rand.nextFloat() < chance) {
                world.setBlockMetadataWithNotify(x, y, z, meta + 1, 2);
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "dig.wood", 0.7F, 1.1F);
            } else {
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "dig.wood", 0.5F, 0.9F);
            }
            if (!player.capabilities.isCreativeMode) {
                held.stackSize--;
                if (held.stackSize <= 0) {
                    player.setCurrentItemOrArmor(0, null);
                }
            }
        }
        return true;
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return world.getBlockMetadata(x, y, z);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (meta >= 8 && !world.isRemote) {
            EntityItem item = new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, new ItemStack(Items.dye, 1, 15));
            world.spawnEntityInWorld(item);
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public int getRenderType() {
        return renderId;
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
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        return true;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        if (side == 1) {
            return meta >= 8 ? this.readyIcon : this.topIcon;
        }
        if (side == 0) {
            return this.bottomIcon;
        }
        return this.sideIcon;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.topIcon = register.registerIcon("retromcrenewed:composter_top");
        this.sideIcon = register.registerIcon("retromcrenewed:composter_side");
        this.bottomIcon = register.registerIcon("retromcrenewed:composter_bottom");
        this.readyIcon = register.registerIcon("retromcrenewed:composter_ready");
        this.compostIcon = register.registerIcon("retromcrenewed:composter_compost");
    }
}
