package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.nature.NatureModule;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** LightBlock of 26.4: light without a source, its strength is the metadata. Seen only by who holds one. */
public class BlockLight extends Block {

    public static final int MAX = 15;

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    private static final class Nothing extends Material {

        Nothing() {
            super(MapColor.airColor);
            this.setReplaceable();
        }

        @Override
        public boolean isSolid() {
            return false;
        }

        @Override
        public boolean getCanBlockGrass() {
            return false;
        }

        @Override
        public boolean blocksMovement() {
            return false;
        }
    }

    public BlockLight() {
        super(new Nothing());
        this.setBlockUnbreakable();
        this.setResistance(6000000);
        this.setLightOpacity(0);
        ModernBlocks.setup(this, "light", null);
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return world.getBlockMetadata(x, y, z);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!player.capabilities.isCreativeMode) return false;
        if (world.isRemote) return true;
        world.setBlockMetadataWithNotify(x, y, z, world.getBlockMetadata(x, y, z) + 1 & MAX, 2);
        world.func_147451_t(x, y, z);
        return true;
    }

    @Override
    public MovingObjectPosition collisionRayTrace(World world, int x, int y, int z, Vec3 from, Vec3 to) {
        return NatureModule.get()
            .holds(this) ? super.collisionRayTrace(world, x, y, z, from, to) : null;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public int damageDropped(int meta) {
        return MAX - meta;
    }

    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        NatureModule.get()
            .showMarker(world, x, y, z, this);
    }

    @Override
    public int getRenderType() {
        return -1;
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
    @SideOnly(Side.CLIENT)
    public String getItemIconName() {
        return "retromcrenewed:light_15";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.icons = new IIcon[MAX + 1];
        for (int level = 0; level <= MAX; level++)
            this.icons[level] = register.registerIcon(String.format("retromcrenewed:light_%02d", level));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.icons[meta];
    }
}
