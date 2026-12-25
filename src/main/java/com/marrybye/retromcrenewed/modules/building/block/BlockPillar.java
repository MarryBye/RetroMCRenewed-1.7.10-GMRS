package com.marrybye.retromcrenewed.modules.building.block;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.item.IVariantNames;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Up to four blocks with an axis, such as trunks or basalt. Metadata as in logs: the variant and the axis. */
public class BlockPillar extends BlockRotatedPillar implements IVariantNames {

    private static final int LEAVES = 4;

    /** Name, side and end of each variant. */
    private final String[][] variants;
    private final boolean wood;
    @SideOnly(Side.CLIENT)
    private IIcon[] sides;
    @SideOnly(Side.CLIENT)
    private IIcon[] ends;

    /**
     * @param resistance that of 26.4
     * @param variants   the name and the textures of the side and the end of each; a stripped trunk comes after the one
     *                   that it is made of
     */
    public BlockPillar(Material material, float hardness, float resistance, String tool, SoundType sound,
        String[]... variants) {
        super(material);
        this.variants = variants;
        this.wood = tool.equals("axe");
        this.setHardness(hardness);
        this.setResistance(resistance * 5 / 3);
        this.setHarvestLevel(tool, 0);
        this.setStepSound(sound);
        ModernBlocks.setup(this, variants[0][0], CreativeTabs.tabBlock);
    }

    @Override
    public String getVariantName(int meta) {
        return this.variants[(meta & 3) % this.variants.length][0];
    }

    public int getVariantCount() {
        return this.variants.length;
    }

    /** What an axe makes of the metadata, or -1. */
    public int getStripped(int meta) {
        return this.wood && (meta & 1) == 0 ? meta | 1 : -1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int meta = 0; meta < this.variants.length; meta++) list.add(new ItemStack(item, 1, meta));
    }

    @Override
    public boolean isWood(IBlockAccess world, int x, int y, int z) {
        return this.wood;
    }

    @Override
    public boolean canSustainLeaves(IBlockAccess world, int x, int y, int z) {
        return this.wood;
    }

    /** As logs of 1.7.10: leaves around look whether they still have wood. */
    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        super.breakBlock(world, x, y, z, block, meta);
        if (!this.wood || !world.checkChunksExist(
            x - LEAVES - 1,
            y - LEAVES - 1,
            z - LEAVES - 1,
            x + LEAVES + 1,
            y + LEAVES + 1,
            z + LEAVES + 1)) return;
        for (int dx = -LEAVES; dx <= LEAVES; dx++)
            for (int dy = -LEAVES; dy <= LEAVES; dy++) for (int dz = -LEAVES; dz <= LEAVES; dz++) {
                Block leaves = world.getBlock(x + dx, y + dy, z + dz);
                if (leaves.isLeaves(world, x + dx, y + dy, z + dz))
                    leaves.beginLeavesDecay(world, x + dx, y + dy, z + dz);
            }
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected IIcon getSideIcon(int meta) {
        return this.sides[(meta & 3) % this.sides.length];
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected IIcon getTopIcon(int meta) {
        return this.ends[(meta & 3) % this.ends.length];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.sides = new IIcon[this.variants.length];
        this.ends = new IIcon[this.variants.length];
        for (int i = 0; i < this.variants.length; i++) {
            this.sides[i] = register.registerIcon(RetroMCRenewed.MODID + ":" + this.variants[i][1]);
            this.ends[i] = register.registerIcon(RetroMCRenewed.MODID + ":" + this.variants[i][2]);
        }
        this.blockIcon = this.sides[0];
    }
}
