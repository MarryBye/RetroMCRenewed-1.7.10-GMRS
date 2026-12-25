package com.marrybye.retromcrenewed.modules.accessories;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.GameRegistry;

/** Air that shines around a player with a lantern on the belt. Its metadata is the light. */
public class CarriedLight extends BlockAir {

    private static final int INTERVAL = 4;
    private static final int MAX_LIGHT = 15;

    private static CarriedLight block;

    static void init() {
        block = new CarriedLight();
        block.setBlockName("retromcrenewed.carried_light")
            .setTickRandomly(true);
        GameRegistry.registerBlock(block, null, "carried_light");
    }

    /** Moves the light of a player. The game itself never updates blocks of air in time. */
    static void tick(EntityPlayer player) {
        if (player.ticksExisted % INTERVAL == 0) move(player, getLight(player));
    }

    /** Before the player leaves the world. */
    static void putOut(EntityPlayer player) {
        move(player, 0);
    }

    private static void move(EntityPlayer player, int light) {
        PlayerAccessories accessories = PlayerAccessories.get(player);
        World world = player.worldObj;
        ChunkCoordinates old = accessories.light;
        ChunkCoordinates place = light <= 0 ? null : getPlace(player);
        boolean isSame = world == accessories.lightWorld && old != null && old.equals(place);
        if (isSame && world.getBlock(old.posX, old.posY, old.posZ) == block
            && world.getBlockMetadata(old.posX, old.posY, old.posZ) == light) return;
        // The new one first, so that it never gets dark between them.
        accessories.light = null;
        if (place != null && world.getBlock(place.posX, place.posY, place.posZ)
            .getMaterial() == Material.air) {
            world.setBlock(place.posX, place.posY, place.posZ, block, light, 2);
            accessories.light = place;
        }
        World oldWorld = accessories.lightWorld;
        accessories.lightWorld = world;
        if (old != null && !isSame && oldWorld != null && oldWorld.getBlock(old.posX, old.posY, old.posZ) == block)
            oldWorld.setBlock(old.posX, old.posY, old.posZ, Blocks.air, 0, 2);
    }

    private static ChunkCoordinates getPlace(EntityPlayer player) {
        return new ChunkCoordinates(
            MathHelper.floor_double(player.posX),
            MathHelper.floor_double(player.posY + 1),
            MathHelper.floor_double(player.posZ));
    }

    private static int getLight(EntityPlayer player) {
        ItemStack lantern = AccessoriesConfig.lanternLight ? PlayerAccessories.get(player)
            .get(WornSlot.LANTERN) : null;
        return lantern == null || !player.isEntityAlive() ? 0
            : Math.min(
                MAX_LIGHT,
                Block.getBlockFromItem(lantern.getItem())
                    .getLightValue());
    }

    /** Random ticks remove those that were left when the game was not closed properly. */
    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        ChunkCoordinates place = new ChunkCoordinates(x, y, z);
        for (Object player : world.playerEntities) {
            if (place.equals(PlayerAccessories.get((EntityPlayer) player).light)) return;
        }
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
