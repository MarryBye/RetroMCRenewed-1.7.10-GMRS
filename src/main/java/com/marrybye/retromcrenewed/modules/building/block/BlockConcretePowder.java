package com.marrybye.retromcrenewed.modules.building.block;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.item.IVariantNames;
import com.marrybye.retromcrenewed.common.item.ItemBlockVariants;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** ConcretePowderBlock of 26.4: falls like sand and becomes concrete when it touches water. */
public class BlockConcretePowder extends BlockFalling implements IVariantNames {

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockConcretePowder() {
        super(Material.sand);
        this.setHardness(0.5F);
        this.setHarvestLevel("shovel", 0);
        this.setStepSound(soundTypeSand);
        this.setBlockName(RetroMCRenewed.MODID + ".concrete_powder");
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    private static boolean isWater(World world, int x, int y, int z) {
        return world.getBlock(x, y, z)
            .getMaterial() == Material.water;
    }

    /** {@code touchesLiquid}: water below it does nothing. */
    private static boolean touchesWater(World world, int x, int y, int z) {
        for (int side = 1; side < 6; side++) if (isWater(
            world,
            x + Facing.offsetsXForSide[side],
            y + Facing.offsetsYForSide[side],
            z + Facing.offsetsZForSide[side])) return true;
        return false;
    }

    private static boolean harden(World world, int x, int y, int z, int color) {
        Block concrete = ModernBlocks.findBlock("white_concrete");
        return concrete != null && world.setBlock(x, y, z, concrete, color, 3);
    }

    private static boolean hardenInWater(World world, int x, int y, int z) {
        return !world.isRemote && touchesWater(world, x, y, z)
            && harden(world, x, y, z, world.getBlockMetadata(x, y, z));
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        if (!hardenInWater(world, x, y, z)) super.onBlockAdded(world, x, y, z);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!hardenInWater(world, x, y, z)) super.onNeighborBlockChange(world, x, y, z, neighbor);
    }

    /**
     * {@code FallingBlockEntity.tick}: powder that falls into water stops at its surface. 1.7.10 would let it sink.
     *
     * @return whether the entity is gone
     */
    public static boolean hardenFalling(EntityFallingBlock entity) {
        World world = entity.worldObj;
        if (world.isRemote || !(entity.func_145805_f() instanceof BlockConcretePowder)) return false;
        int x = MathHelper.floor_double(entity.posX);
        int z = MathHelper.floor_double(entity.posZ);
        int to = MathHelper.floor_double(entity.posY);
        for (int y = MathHelper.floor_double(entity.prevPosY); y >= to; y--) {
            if (!isWater(world, x, y, z)) continue;
            harden(world, x, y, z, entity.field_145814_a);
            entity.setDead();
            return true;
        }
        return false;
    }

    @Override
    public String getVariantName(int meta) {
        return DyeColors.getName(meta) + "_concrete_powder";
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    public MapColor getMapColor(int meta) {
        return MapColor.getMapColorForBlockColored(meta);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int color = 0; color < DyeColors.COUNT; color++) list.add(new ItemStack(item, 1, color));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.icons = new IIcon[DyeColors.COUNT];
        for (int color = 0; color < this.icons.length; color++)
            this.icons[color] = register.registerIcon(RetroMCRenewed.MODID + ":" + this.getVariantName(color));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.icons[meta & 15];
    }

    /** Placed into water it is concrete at once. */
    public static class ItemPowder extends ItemBlockVariants {

        public ItemPowder(Block block) {
            super(block);
        }

        @Override
        public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
            float hitX, float hitY, float hitZ, int meta) {
            return isWater(world, x, y, z) ? harden(world, x, y, z, meta)
                : super.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, meta);
        }
    }
}
