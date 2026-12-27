package com.marrybye.retromcrenewed.modules.building.block;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.IPistonBlock;
import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.client.model.BlockModels;
import com.marrybye.retromcrenewed.common.client.model.IModelBlock;
import com.marrybye.retromcrenewed.common.item.IVariantNames;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Terracotta with a pattern that is turned to the player. Metadata: south, west, north, east in the lower bits, one of
 * four colours in the upper ones.
 */
public class BlockGlazedTerracotta extends Block implements IModelBlock, IPistonBlock, IVariantNames {

    /** Four in a row of {@link ModernBlocks#COLORS}. */
    private final int firstColor;

    public BlockGlazedTerracotta(int firstColor) {
        super(Material.rock);
        this.firstColor = firstColor;
        this.setHardness(1.4F);
        this.setStepSound(soundTypePiston);
        ModernBlocks.setup(this, getVariantName(0), CreativeTabs.tabBlock);
    }

    /** The pattern looks at the player. */
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int looking = MathHelper.floor_double(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, stack.getItemDamage() & 12 | looking + 2 & 3, 2);
    }

    @Override
    public String getVariantName(int meta) {
        return ModernBlocks.COLORS[this.firstColor + (meta >> 2 & 3)] + "_glazed_terracotta";
    }

    @Override
    public int damageDropped(int meta) {
        return meta & 12;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int meta = 0; meta < 16; meta += 4) list.add(new ItemStack(item, 1, meta));
    }

    @Override
    public String getModel(int meta) {
        return getVariantName(meta);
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
    public void registerBlockIcons(IIconRegister register) {
        super.registerBlockIcons(register);
        for (int meta = 0; meta < 16; meta += 4) BlockModels.load(register, getVariantName(meta));
    }

    @Override
    public Kind getPistonKind() {
        return Kind.ONLY_PUSHED;
    }
}
