package com.marrybye.retromcrenewed.modules.nature.item;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.modules.nature.block.BlockLight;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The damage is what is missing from full light, so that a new item gives all of it. */
public class ItemLight extends ItemBlock {

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemLight(Block block) {
        super(block);
        this.setHasSubtypes(true);
    }

    @Override
    public int getMetadata(int damage) {
        return BlockLight.MAX - (damage & BlockLight.MAX);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.icons = new IIcon[BlockLight.MAX + 1];
        for (int level = 0; level < this.icons.length; level++)
            this.icons[level] = register.registerIcon(String.format("retromcrenewed:light_%02d", level));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.icons[this.getMetadata(damage)];
    }
}
