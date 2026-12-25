package com.marrybye.retromcrenewed.modules.accessories;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.GameRegistry;

/**
 * The light of a lantern on the belt. The server never puts it into the world: it only counts it when a monster wants
 * to
 * spawn. How it looks is up to each client, which either has Angelica or puts this shining air into its own copy of the
 * world. The metadata is the light.
 */
public class CarriedLight extends BlockAir {

    private static final int MAX_LIGHT = 15;

    public static CarriedLight block;

    static void init() {
        block = new CarriedLight();
        block.setBlockName("retromcrenewed.carried_light")
            .setTickRandomly(true);
        GameRegistry.registerBlock(block, null, "carried_light");
    }

    /** Of the lantern of a player, or 0. */
    public static int getLight(EntityPlayer player) {
        ItemStack lantern = PlayerAccessories.get(player)
            .get(WornSlot.LANTERN);
        return lantern == null || !player.isEntityAlive() ? 0
            : Math.min(
                MAX_LIGHT,
                Block.getBlockFromItem(lantern.getItem())
                    .getLightValue());
    }

    /** The light that lanterns give this place. Like that of blocks it loses one with every step. */
    static int getLight(World world, int x, int y, int z) {
        int light = 0;
        for (Object entity : world.playerEntities) {
            EntityPlayer player = (EntityPlayer) entity;
            int distance = Math.abs(MathHelper.floor_double(player.posX) - x)
                + Math.abs(MathHelper.floor_double(player.posY + 1) - y)
                + Math.abs(MathHelper.floor_double(player.posZ) - z);
            if (distance < MAX_LIGHT - light) light = Math.max(light, getLight(player) - distance);
        }
        return light;
    }

    /** Removes those that older versions of the mod left in worlds. */
    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        world.setBlock(x, y, z, Blocks.air, 0, 2);
    }

    @Override
    public boolean isAir(IBlockAccess world, int x, int y, int z) {
        return true;
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return world.getBlockMetadata(x, y, z);
    }
}
