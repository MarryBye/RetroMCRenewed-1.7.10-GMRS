package com.marrybye.retromcrenewed.modules.copper.block;

import java.util.Random;

import net.minecraft.block.BlockChest;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.inventory.ContainerWideChest;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.copper.CopperBlocks;
import com.marrybye.retromcrenewed.modules.copper.CopperFamily;
import com.marrybye.retromcrenewed.modules.tweaks.TweaksConfig;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** CopperChestBlock of 26.4. Both halves of a double chest always have the same state. */
public class BlockCopperChest extends BlockChest {

    public static final String KIND = "copper_chest";
    /** Tells copper chests from the normal and the trapped ones of 1.7.10. */
    static final int TYPE = 26;
    private static final ForgeDirection[] SIDES = { ForgeDirection.NORTH, ForgeDirection.SOUTH, ForgeDirection.WEST,
        ForgeDirection.EAST };

    private final int state;

    public BlockCopperChest(int state) {
        super(TYPE);
        this.state = state;
        this.setHardness(3);
        this.setResistance(10);
        this.setHarvestLevel("pickaxe", 1);
        this.setStepSound(new ModernSound("copper"));
        this.setTickRandomly(state < CopperFamily.OXIDIZED);
        ModernBlocks.setup(this, CopperFamily.getName(KIND, state), CreativeTabs.tabDecorations);
    }

    public int getAge() {
        return this.state & CopperFamily.OXIDIZED;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityCopperChest();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        IInventory chest = world.isRemote ? null : this.func_149951_m(world, x, y, z);
        if (chest != null) ContainerWideChest.open(player, chest);
        return true;
    }

    private static int countNeighbors(World world, int x, int y, int z) {
        int count = 0;
        for (ForgeDirection side : SIDES)
            if (world.getBlock(x + side.offsetX, y, z + side.offsetZ) instanceof BlockCopperChest) count++;
        return count;
    }

    /** Without our rules for chests they form pairs with every neighbour, so there can be only one. */
    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        if (!super.canPlaceBlockAt(world, x, y, z)) return false;
        if (TweaksConfig.isEnabled() && TweaksConfig.isChestsAllowAdjacent()) return true;
        int neighbors = countNeighbors(world, x, y, z);
        if (neighbors == 0) return true;
        if (neighbors > 1) return false;
        for (ForgeDirection side : SIDES)
            if (world.getBlock(x + side.offsetX, y, z + side.offsetZ) instanceof BlockCopperChest
                && countNeighbors(world, x + side.offsetX, y, z + side.offsetZ) > 0) return false;
        return true;
    }

    /** A pair becomes as new as its newer half, and keeps wax only if both have it. */
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        super.onBlockPlacedBy(world, x, y, z, placer, stack);
        TileEntityCopperChest partner = getPartner(world, x, y, z);
        if (partner == null || !(partner.getBlockType() instanceof BlockCopperChest other) || other == this) return;
        int merged = Math.min(this.getAge(), other.getAge()) | this.state & other.state & CopperFamily.WAXED;
        ((BlockCopperChest) CopperBlocks.chests[merged]).replace(world, x, y, z);
    }

    private static TileEntityCopperChest getPartner(World world, int x, int y, int z) {
        if (!(world.getTileEntity(x, y, z) instanceof TileEntityCopperChest chest)) return null;
        chest.checkForAdjacentChests();
        for (TileEntityChest other : new TileEntityChest[] { chest.adjacentChestXNeg, chest.adjacentChestXPos,
            chest.adjacentChestZNeg, chest.adjacentChestZPos })
            if (other instanceof TileEntityCopperChest partner) return partner;
        return null;
    }

    /** Takes the place of another copper chest and of its other half, with their content. */
    public void replace(World world, int x, int y, int z) {
        TileEntityCopperChest partner = getPartner(world, x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        if (partner != null) {
            // Both halves look the same way, across the line on which they stand.
            boolean alongX = partner.xCoord != x;
            if (alongX != (meta == 2 || meta == 3)) meta = alongX ? 3 : 5;
        }
        NBTTagCompound content = takeContent(world, x, y, z);
        NBTTagCompound partnerContent = partner == null ? null
            : takeContent(world, partner.xCoord, partner.yCoord, partner.zCoord);
        world.setBlock(x, y, z, this, meta, 3);
        if (partner != null) world.setBlock(partner.xCoord, partner.yCoord, partner.zCoord, this, meta, 3);
        this.finish(world, x, y, z, meta, content);
        if (partner != null) this.finish(world, partner.xCoord, partner.yCoord, partner.zCoord, meta, partnerContent);
    }

    /** The chest would drop what is still in it. */
    private static NBTTagCompound takeContent(World world, int x, int y, int z) {
        NBTTagCompound content = new NBTTagCompound();
        if (world.getTileEntity(x, y, z) instanceof TileEntityCopperChest chest) {
            chest.writeToNBT(content);
            for (int i = 0; i < chest.getSizeInventory(); i++) chest.setInventorySlotContents(i, null);
        }
        return content;
    }

    private void finish(World world, int x, int y, int z, int meta, NBTTagCompound content) {
        // Chests of 1.7.10 turn themselves when they are set.
        world.setBlockMetadataWithNotify(x, y, z, meta, 3);
        if (!(world.getTileEntity(x, y, z) instanceof TileEntityCopperChest chest)) return;
        if (content.hasKey("id")) chest.readFromNBT(content);
        chest.updateContainingBlockInfo();
        chest.markDirty();
        world.markBlockForUpdate(x, y, z);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (!(world.getTileEntity(x, y, z) instanceof TileEntityCopperChest chest) || chest.numPlayersUsing > 0) return;
        // One half ticks for both.
        TileEntityCopperChest partner = getPartner(world, x, y, z);
        if (partner == null || partner.numPlayersUsing <= 0 && (partner.xCoord > x || partner.zCoord > z))
            CopperFamily.age(world, x, y, z);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon("retromcrenewed:" + CopperFamily.getTexture("copper", this.state));
    }
}
