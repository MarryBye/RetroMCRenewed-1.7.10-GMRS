package com.marrybye.retromcrenewed.modules.copper.item;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.common.item.IVariantNames;
import com.marrybye.retromcrenewed.common.item.ItemBlockVariants;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Chains and lanterns, which are pictures in the hand. */
public class ItemCopperFlat extends ItemBlockVariants {

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemCopperFlat(Block block) {
        super(block);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getSpriteNumber() {
        return 1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.icons = new IIcon[4];
        for (int i = 0; i < 4; i++) this.icons[i] = register.registerIcon(
            "retromcrenewed:" + ((IVariantNames) this.field_150939_a).getVariantName(i)
                .replace("waxed_", ""));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.icons[damage & 3];
    }
}
