package com.marrybye.retromcrenewed.modules.pale.block;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.item.IVariantNames;
import com.marrybye.retromcrenewed.common.item.ItemBlockVariants;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ItemEyeblossom extends ItemBlockVariants {

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemEyeblossom(Block block) {
        super(block);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        super.registerIcons(register);
        this.icons = new IIcon[2];
        for (int meta = 0; meta < this.icons.length; meta++) this.icons[meta] = register
            .registerIcon(RetroMCRenewed.MODID + ":" + ((IVariantNames) this.field_150939_a).getVariantName(meta));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.icons[damage & 1];
    }
}
