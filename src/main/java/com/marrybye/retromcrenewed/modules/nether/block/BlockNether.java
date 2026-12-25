package com.marrybye.retromcrenewed.modules.nether.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.ModernSound;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A full block with the hardness and the blast resistance of 26.4. */
public class BlockNether extends Block {

    /** Blast resistance of 26.4 in the units of 1.7.10. */
    private static final float RESISTANCE = 5F / 3;

    private final String name;
    private String bottom;
    private String side;
    private String top;
    @SideOnly(Side.CLIENT)
    private IIcon bottomIcon;
    @SideOnly(Side.CLIENT)
    private IIcon topIcon;

    public BlockNether(String name, Material material, float hardness, float resistance) {
        super(material);
        this.name = name;
        this.bottom = this.side = this.top = name;
        this.setBlockName(RetroMCRenewed.MODID + "." + name);
        this.setHardness(hardness);
        this.setResistance(resistance * RESISTANCE);
        if (material == Material.rock) this.setHarvestLevel("pickaxe", 0);
        this.setStepSound(material == Material.rock ? soundTypeStone : new ModernSound(name));
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    public BlockNether tool(String tool, int level) {
        this.setHarvestLevel(tool, level);
        return this;
    }

    /** By the name of the events of 26.4. */
    public BlockNether sound(String sound) {
        this.setStepSound(new ModernSound(sound));
        return this;
    }

    public BlockNether light(int light) {
        this.setLightLevel(light / 15F);
        return this;
    }

    public BlockNether textures(String bottom, String side, String top) {
        this.bottom = bottom;
        this.side = side;
        this.top = top;
        return this;
    }

    public String getName() {
        return this.name;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = this.register(register, this.side);
        this.bottomIcon = this.register(register, this.bottom);
        this.topIcon = this.register(register, this.top);
    }

    @SideOnly(Side.CLIENT)
    private IIcon register(IIconRegister register, String texture) {
        return register.registerIcon(texture.contains(":") ? texture : RetroMCRenewed.MODID + ":" + texture);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return side == 0 ? this.bottomIcon : side == 1 ? this.topIcon : this.blockIcon;
    }
}
