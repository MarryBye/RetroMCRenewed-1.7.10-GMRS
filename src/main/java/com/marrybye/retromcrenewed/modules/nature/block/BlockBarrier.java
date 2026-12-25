package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.nature.NatureModule;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** An invisible block that nothing passes. */
public class BlockBarrier extends Block {

    private static final int IMMOVABLE = 2;

    public BlockBarrier() {
        super(Material.rock);
        this.setBlockUnbreakable();
        this.setResistance(6000000);
        this.setLightOpacity(0);
        this.disableStats();
        ModernBlocks.setup(this, "barrier", null);
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        NatureModule.get()
            .showMarker(world, x, y, z, this);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean canCreatureSpawn(EnumCreatureType type, IBlockAccess world, int x, int y, int z) {
        return false;
    }

    @Override
    public int getMobilityFlag() {
        return IMMOVABLE;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getAmbientOcclusionLightValue() {
        return 1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean addHitEffects(World world, MovingObjectPosition target, EffectRenderer renderer) {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean addDestroyEffects(World world, int x, int y, int z, int meta, EffectRenderer renderer) {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getItemIconName() {
        return "retromcrenewed:barrier";
    }
}
