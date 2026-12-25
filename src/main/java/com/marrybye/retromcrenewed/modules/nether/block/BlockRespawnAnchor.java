package com.marrybye.retromcrenewed.modules.nether.block;

import java.util.Random;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.nether.AnchorRespawn;
import com.marrybye.retromcrenewed.modules.nether.NetherModule;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** RespawnAnchorBlock of 26.4; the charge is the metadata. */
public class BlockRespawnAnchor extends BlockNether {

    private static final int FULL = 4;
    private static final float POWER = 5;

    @SideOnly(Side.CLIENT)
    private IIcon[] sides;
    @SideOnly(Side.CLIENT)
    private IIcon topOff;

    public BlockRespawnAnchor() {
        super("respawn_anchor", Material.rock, 50, 1200);
        this.tool("pickaxe", 3);
        this.textures("respawn_anchor_bottom", "respawn_anchor_side0", "respawn_anchor_top");
    }

    private static int scale(int charge, int maximum) {
        return Math.min(charge, FULL) * maximum / FULL;
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return world.getBlock(x, y, z) == this ? scale(world.getBlockMetadata(x, y, z), 15) : 0;
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return scale(world.getBlockMetadata(x, y, z), 15);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        int charge = world.getBlockMetadata(x, y, z);
        ItemStack held = player.getHeldItem();
        if (held != null && held.getItem() == Item.getItemFromBlock(Blocks.glowstone) && charge < FULL) {
            if (world.isRemote) return true;
            world.setBlockMetadataWithNotify(x, y, z, charge + 1, 3);
            sound(world, x, y, z, "charge");
            if (!player.capabilities.isCreativeMode) --held.stackSize;
            return true;
        }
        if (charge == 0) return false;
        if (world.isRemote) return true;
        if (!AnchorRespawn.worksIn(world)) {
            world.setBlockToAir(x, y, z);
            world.newExplosion(null, x + 0.5D, y + 0.5D, z + 0.5D, POWER, true, true);
        } else if (AnchorRespawn.set(player, x, y, z)) sound(world, x, y, z, "set_spawn");
        return true;
    }

    public static void sound(World world, int x, int y, int z, String event) {
        world.playSoundEffect(
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            RetroMCRenewed.MODID + ":block.respawn_anchor." + event,
            1,
            1);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        if (world.getBlockMetadata(x, y, z) == 0) return;
        if (random.nextInt(100) == 0) world.playSound(
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            RetroMCRenewed.MODID + ":block.respawn_anchor.ambient",
            1,
            1,
            false);
        NetherModule.get()
            .showReversePortal(
                world,
                x + 1 - random.nextDouble(),
                y + 1,
                z + 1 - random.nextDouble(),
                random.nextFloat() * 0.04D);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        super.registerBlockIcons(register);
        this.sides = new IIcon[FULL + 1];
        for (int charge = 0; charge <= FULL; ++charge) {
            this.sides[charge] = register.registerIcon(RetroMCRenewed.MODID + ":respawn_anchor_side" + charge);
        }
        this.topOff = register.registerIcon(RetroMCRenewed.MODID + ":respawn_anchor_top_off");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (side == 1 && meta == 0) return this.topOff;
        return side < 2 ? super.getIcon(side, meta) : this.sides[Math.min(meta, FULL)];
    }
}
