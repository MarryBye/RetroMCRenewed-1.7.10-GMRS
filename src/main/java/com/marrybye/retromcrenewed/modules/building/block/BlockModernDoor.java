package com.marrybye.retromcrenewed.modules.building.block;

import java.util.Random;

import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Door that oak has in 1.7.10, of another material. */
public class BlockModernDoor extends BlockDoor {

    private final String name;

    public BlockModernDoor(String wood, ModernBlocks.Variant planks) {
        this(wood + "_door", planks.block.getMaterial(), planks.block.stepSound);
    }

    protected BlockModernDoor(String name, Material material, SoundType sound) {
        super(material);
        this.name = name;
        this.setHardness(3.0F);
        this.setStepSound(sound);
        this.disableStats();
        ModernBlocks.setup(this, this.name, null);
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return (meta & 8) != 0 ? null : ModernBlocks.getItem(this.name);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Item getItem(World world, int x, int y, int z) {
        return ModernBlocks.getItem(this.name);
    }
}
