package com.marrybye.retromcrenewed.modules.workstations.block;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.IScreenBlock;
import com.marrybye.retromcrenewed.common.item.IVariantNames;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationGuis;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The sawmill does with wood what the stonecutter of 26.4 does with stone, and shares its id. */
public class BlockStonecutter extends Block implements IScreenBlock, IVariantNames {

    public static final int SAWMILL = 4;

    public static int renderId = -1;

    @SideOnly(Side.CLIENT)
    private IIcon[] topIcon;
    @SideOnly(Side.CLIENT)
    private IIcon[] sideIcon;
    @SideOnly(Side.CLIENT)
    private IIcon[] bottomIcon;
    @SideOnly(Side.CLIENT)
    public IIcon sawIcon;

    public BlockStonecutter() {
        super(Material.rock);
        this.setHardness(3.5F);
        this.setResistance(3.5F);
        this.setStepSound(soundTypeStone);
        this.setBlockName("retromcrenewed.stonecutter");
        this.setCreativeTab(CreativeTabs.tabDecorations);
        this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 9.0F / 16.0F, 1.0F);
        this.setLightOpacity(0);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
        int code = MathHelper.floor_double((double) (player.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, stack.getItemDamage() & SAWMILL | code, 2);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!world.isRemote) {
            player.openGui(RetroMCRenewed.instance, WorkstationGuis.GUI_STONECUTTER, world, x, y, z);
        }
        return true;
    }

    @Override
    public int damageDropped(int meta) {
        return meta & SAWMILL;
    }

    public static boolean isSawmill(int meta) {
        return (meta & SAWMILL) != 0;
    }

    @Override
    public String getVariantName(int meta) {
        return isSawmill(meta) ? "sawmill" : "stonecutter";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        list.add(new ItemStack(item, 1, 0));
        list.add(new ItemStack(item, 1, SAWMILL));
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

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        int kind = isSawmill(meta) ? 1 : 0;
        if (side == 1) {
            return this.topIcon[kind];
        }
        if (side == 0) {
            return this.bottomIcon[kind];
        }
        return this.sideIcon[kind];
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.topIcon = new IIcon[2];
        this.sideIcon = new IIcon[2];
        this.bottomIcon = new IIcon[2];
        for (int kind = 0; kind < 2; kind++) {
            String name = "retromcrenewed:" + getVariantName(kind * SAWMILL);
            this.topIcon[kind] = register.registerIcon(name + "_top");
            this.sideIcon[kind] = register.registerIcon(name + "_side");
            this.bottomIcon[kind] = register.registerIcon(name + "_bottom");
        }
        this.sawIcon = register.registerIcon("retromcrenewed:stonecutter_saw");
    }
}
