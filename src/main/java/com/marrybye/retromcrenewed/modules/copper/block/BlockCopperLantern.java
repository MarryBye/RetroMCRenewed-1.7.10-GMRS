package com.marrybye.retromcrenewed.modules.copper.block;

import java.util.List;
import java.util.Random;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.client.model.BlockModels;
import com.marrybye.retromcrenewed.common.item.IVariantNames;
import com.marrybye.retromcrenewed.modules.building.block.BlockLantern;
import com.marrybye.retromcrenewed.modules.copper.CopperFamily;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The state, and 8 when it hangs. */
public class BlockCopperLantern extends BlockLantern implements IVariantNames {

    public static final String KIND = "copper_lantern";

    public BlockCopperLantern() {
        super(KIND, 15, 8);
        this.setStepSound(new ModernSound("lantern"));
        this.setTickRandomly(true);
    }

    @Override
    public String getVariantName(int meta) {
        return CopperFamily.getName(KIND, meta & 7);
    }

    @Override
    public String getModel(int meta) {
        return CopperFamily.getTexture(KIND, meta & 3) + (this.isHanging(meta) ? "_hanging" : "");
    }

    @Override
    public int damageDropped(int meta) {
        return meta & 7;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        CopperFamily.age(world, x, y, z);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int i = 0; i < CopperFamily.STATES; i++) list.add(new ItemStack(item, 1, i));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon("retromcrenewed:" + KIND);
        for (int i = 0; i < 4; i++) {
            BlockModels.load(register, this.getModel(i));
            BlockModels.load(register, this.getModel(i | 8));
        }
    }
}
