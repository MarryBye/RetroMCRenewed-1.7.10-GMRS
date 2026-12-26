package com.marrybye.retromcrenewed.modules.chests.block;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.BrokenTiles;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.inventory.ContainerWideChest;
import com.marrybye.retromcrenewed.common.item.IVariantNames;
import com.marrybye.retromcrenewed.common.shape.IPlacedSound;
import com.marrybye.retromcrenewed.modules.tweaks.chest.IPairedChest;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Chests of gold, iron, diamond and netherite. 26.4 does not have them; they continue its copper chest. What a chest is
 * made of is in its tile entity, since the metadata is its front.
 */
public class BlockMetalChest extends BlockChest implements IVariantNames, IPairedChest, IPlacedSound {

    /** Tells them from normal, trapped and copper chests. */
    static final int TYPE = 27;
    private static final SoundType NETHERITE_SOUND = new ModernSound("netherite_block");
    private static final float NETHERITE_RESISTANCE = 1200;

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockMetalChest() {
        super(TYPE);
        this.setHardness(3);
        this.setResistance(10);
        this.setHarvestLevel("pickaxe", 1);
        this.setStepSound(soundTypeMetal);
        this.setBlockName("retromcrenewed.metal_chest");
    }

    @Override
    public String getVariantName(int damage) {
        return ChestTier.get(damage)
            .getName() + "_chest";
    }

    private static ChestTier getTier(TileEntity tile) {
        return tile instanceof TileEntityMetalChest chest ? chest.getTier() : ChestTier.GOLD;
    }

    @Override
    public SoundType getSound(IBlockAccess world, int x, int y, int z) {
        return getTier(world.getTileEntity(x, y, z)) == ChestTier.NETHERITE ? NETHERITE_SOUND : this.stepSound;
    }

    @Override
    public float getExplosionResistance(Entity exploder, World world, int x, int y, int z, double explosionX,
        double explosionY, double explosionZ) {
        // As Block.getExplosionResistance counts it.
        if (getTier(world.getTileEntity(x, y, z)) == ChestTier.NETHERITE) return NETHERITE_RESISTANCE;
        return super.getExplosionResistance(exploder, world, x, y, z, explosionX, explosionY, explosionZ);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityMetalChest();
    }

    /** The pair is formed by what follows, so it has to know the tier before. */
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        if (world.getTileEntity(x, y, z) instanceof TileEntityMetalChest chest)
            chest.setTier(ChestTier.get(stack.getItemDamage()));
        super.onBlockPlacedBy(world, x, y, z, placer, stack);
        world.markBlockForUpdate(x, y, z);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        IInventory chest = world.isRemote ? null : this.func_149951_m(world, x, y, z);
        if (chest != null) ContainerWideChest.open(player, chest);
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        BrokenTiles.remember(world, x, y, z);
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(this, 1, getTier(BrokenTiles.find(world, x, y, z)).ordinal()));
        return drops;
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
        return new ItemStack(this, 1, this.getDamageValue(world, x, y, z));
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return getTier(world.getTileEntity(x, y, z)).ordinal();
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings("unchecked")
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (ChestTier tier : ChestTier.values())
            if (tier != ChestTier.COPPER) list.add(new ItemStack(item, 1, tier.ordinal()));
    }

    // Only splinters show the icons.

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.icons = new IIcon[ChestTier.values().length];
        for (ChestTier tier : ChestTier.values()) this.icons[tier.ordinal()] = register.registerIcon(switch (tier) {
            case COPPER -> "retromcrenewed:copper_block";
            case NETHERITE -> "retromcrenewed:netherite_block";
            default -> tier.getName() + "_block";
        });
        this.blockIcon = this.icons[ChestTier.GOLD.ordinal()];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int damage) {
        return this.icons[ChestTier.get(damage)
            .ordinal()];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
        return this.icons[getTier(world.getTileEntity(x, y, z)).ordinal()];
    }
}
