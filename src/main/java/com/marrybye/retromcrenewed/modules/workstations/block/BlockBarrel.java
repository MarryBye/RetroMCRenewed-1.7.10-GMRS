package com.marrybye.retromcrenewed.modules.workstations.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationGuis;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The lower three bits of the metadata are the side of the lid, with up and down swapped, the fourth is set while it is
 * open.
 */
public class BlockBarrel extends BlockContainer {

    private static final int OPEN = 8;
    private static final int RECHECK_TICKS = 5;

    @SideOnly(Side.CLIENT)
    private IIcon topIcon;
    @SideOnly(Side.CLIENT)
    private IIcon openIcon;
    @SideOnly(Side.CLIENT)
    private IIcon bottomIcon;
    @SideOnly(Side.CLIENT)
    private IIcon sideIcon;

    public BlockBarrel() {
        super(Material.wood);
        this.setHardness(2.5F);
        this.setResistance(2.5F);
        this.setStepSound(soundTypeWood);
        this.setBlockName("retromcrenewed.barrel");
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityBarrel();
    }

    /** The lid turns to the player. */
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        world.setBlockMetadataWithNotify(
            x,
            y,
            z,
            swapVertical(BlockPistonBase.determineOrientation(world, x, y, z, placer)),
            2);
    }

    private static int swapVertical(int side) {
        return side < 2 ? 1 - side : side;
    }

    /** BarrelBlockEntity.updateBlockState and playSound of 26.4. */
    static void setOpen(World world, int x, int y, int z, boolean open) {
        int meta = world.getBlockMetadata(x, y, z);
        if ((meta & OPEN) != 0 == open) return;
        world.setBlockMetadataWithNotify(x, y, z, meta ^ OPEN, 2);
        if (open) world.scheduleBlockUpdate(x, y, z, world.getBlock(x, y, z), RECHECK_TICKS);
        ForgeDirection lid = ForgeDirection.getOrientation(swapVertical(meta & 7));
        world.playSoundEffect(
            x + 0.5D + lid.offsetX / 2.0D,
            y + 0.5D + lid.offsetY / 2.0D,
            z + 0.5D + lid.offsetZ / 2.0D,
            open ? "retromcrenewed:block.barrel.open" : "retromcrenewed:block.barrel.close",
            0.5F,
            world.rand.nextFloat() * 0.1F + 0.9F);
    }

    /** Closes a barrel after a crash, when nobody looks into it any more. */
    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.getTileEntity(x, y, z) instanceof TileEntityBarrel barrel) barrel.recheckOpen();
        if ((world.getBlockMetadata(x, y, z) & OPEN) != 0) world.scheduleBlockUpdate(x, y, z, this, RECHECK_TICKS);
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return Container.calcRedstoneFromInventory((TileEntityBarrel) world.getTileEntity(x, y, z));
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!world.isRemote) {
            player.openGui(RetroMCRenewed.instance, WorkstationGuis.GUI_BARREL, world, x, y, z);
        }
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityBarrel) {
            ((TileEntityBarrel) tile).dropContents();
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        // meta 0..5 stores the side the barrel was placed against (top, bottom, four walls).
        int orientation = meta & 7;
        IIcon topIcon = (meta & OPEN) != 0 ? this.openIcon : this.topIcon;
        if (orientation == 0) {
            if (side == 1) return topIcon;
            if (side == 0) return this.bottomIcon;
            return this.sideIcon;
        }
        if (orientation == 1) {
            if (side == 0) return topIcon;
            if (side == 1) return this.bottomIcon;
            return this.sideIcon;
        }
        if (side == orientation) {
            return topIcon;
        }
        if (side == opposite(orientation)) {
            return this.bottomIcon;
        }
        return this.sideIcon;
    }

    private static int opposite(int side) {
        switch (side) {
            case 0:
                return 1;
            case 1:
                return 0;
            case 2:
                return 3;
            case 3:
                return 2;
            case 4:
                return 5;
            default:
                return 4;
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.topIcon = register.registerIcon("retromcrenewed:barrel_top");
        this.openIcon = register.registerIcon("retromcrenewed:barrel_top_open");
        this.bottomIcon = register.registerIcon("retromcrenewed:barrel_bottom");
        this.sideIcon = register.registerIcon("retromcrenewed:barrel_side");
    }
}
