package com.marrybye.retromcrenewed.modules.building.block;

import java.util.Random;

import net.minecraft.block.BlockSign;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.IWoodenSign;
import com.marrybye.retromcrenewed.common.client.model.BlockModels;
import com.marrybye.retromcrenewed.common.client.model.IModelBlock;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Sign of a wood other than oak. The renderer of the tile entity draws the board and the text. */
public class BlockModernSign extends BlockSign implements IModelBlock, IWoodenSign {

    /** Models of standing signs, the other directions are quarter turns of them. */
    private static final int TURNED_MODELS = 4;

    /** Quarter turns by the metadata of wall signs. */
    private static final int[] WALL_ROTATION = { 0, 0, 2, 0, 1, 3, 0, 0 };

    private final String name;
    private final String item;
    private final String wallModel;
    private final ModernBlocks.Variant planks;
    public final boolean standing;

    public BlockModernSign(String name, ModernBlocks.Variant planks, boolean standing) {
        super(TileEntityModernSign.class, standing);
        this.name = name;
        this.item = name + "_sign";
        this.wallModel = name + "_wall_sign";
        this.planks = planks;
        this.standing = standing;
        this.setHardness(1.0F);
        this.setStepSound(planks.block.stepSound);
        this.disableStats();
        ModernBlocks.setup(this, this.item, null);
    }

    @Override
    public String getWood() {
        return this.name;
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return ModernBlocks.getItem(this.item);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Item getItem(World world, int x, int y, int z) {
        return ModernBlocks.getItem(this.item);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return this.planks.block.getIcon(side, this.planks.meta);
    }

    @Override
    public String getModel(int meta) {
        return this.standing ? this.item + "_rot_" + meta % TURNED_MODELS : this.wallModel;
    }

    @Override
    public int getModelRotation(int meta) {
        return this.standing ? meta / TURNED_MODELS : WALL_ROTATION[meta & 7];
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        for (int turn = 0; turn < TURNED_MODELS; ++turn) {
            BlockModels.load(register, this.item + "_rot_" + turn);
        }
        BlockModels.load(register, this.wallModel);
    }

    /** That of the planks: wood of the Nether does not burn. */
    @Override
    public Material getMaterial() {
        return this.planks.block.getMaterial();
    }
}
