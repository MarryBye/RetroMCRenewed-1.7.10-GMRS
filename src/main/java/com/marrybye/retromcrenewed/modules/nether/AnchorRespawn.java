package com.marrybye.retromcrenewed.modules.nether;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;

import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.nether.block.BlockRespawnAnchor;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** The respawn point in the Nether. 1.7.10 has one for each dimension and never uses that of the Nether. */
public final class AnchorRespawn {

    private static final int NETHER = -1;
    private static final String TAG = "retromcrenewed.anchor";
    /** RESPAWN_OFFSETS of 26.4: beside, then below, then above. */
    private static final int[][] SIDES = { { 0, -1 }, { -1, 0 }, { 0, 1 }, { 1, 0 }, { -1, -1 }, { 1, -1 }, { -1, 1 },
        { 1, 1 } };

    public static boolean worksIn(World world) {
        return world.provider.dimensionId == NETHER;
    }

    private static NBTTagCompound getData(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        if (!data.hasKey(EntityPlayer.PERSISTED_NBT_TAG))
            data.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
        return data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
    }

    /** False if it is the point already. */
    public static boolean set(EntityPlayer player, int x, int y, int z) {
        int[] old = getData(player).getIntArray(TAG);
        if (old.length == 3 && old[0] == x && old[1] == y && old[2] == z) return false;
        getData(player).setIntArray(TAG, new int[] { x, y, z });
        player.addChatMessage(Texts.tr("block.minecraft.set_spawn"));
        return true;
    }

    /** The anchor of a player, or null. */
    public static ChunkCoordinates get(EntityPlayer player) {
        int[] anchor = getData(player).getIntArray(TAG);
        return anchor.length == 3 ? new ChunkCoordinates(anchor[0], anchor[1], anchor[2]) : null;
    }

    /** Where to stand beside a charged anchor, or null; then the point is forgotten. */
    public static ChunkCoordinates findPlace(World nether, EntityPlayer player, ChunkCoordinates anchor) {
        int x = anchor.posX;
        int y = anchor.posY;
        int z = anchor.posZ;
        // The chunks around it are loaded by asking for their blocks.
        if (nether.getBlock(x, y, z) == NetherBlocks.respawnAnchor && nether.getBlockMetadata(x, y, z) > 0) {
            for (int up : new int[] { 0, -1, 1 }) {
                for (int[] side : SIDES) {
                    if (isSafe(nether, x + side[0], y + up, z + side[1]))
                        return new ChunkCoordinates(x + side[0], y + up, z + side[1]);
                }
            }
            if (isSafe(nether, x, y + 1, z)) return new ChunkCoordinates(x, y + 1, z);
        }
        getData(player).removeTag(TAG);
        return null;
    }

    private static boolean isSafe(World world, int x, int y, int z) {
        return World.doesBlockHaveSolidTopSurface(world, x, y - 1, z) && isFree(world, x, y, z)
            && isFree(world, x, y + 1, z);
    }

    private static boolean isFree(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        return !block.getMaterial()
            .isLiquid() && !block.isBurning(world, x, y, z)
            && block.getCollisionBoundingBoxFromPool(world, x, y, z) == null;
    }

    /** One charge for each death. */
    public static void use(World nether, ChunkCoordinates anchor) {
        int charge = nether.getBlockMetadata(anchor.posX, anchor.posY, anchor.posZ);
        nether.setBlockMetadataWithNotify(anchor.posX, anchor.posY, anchor.posZ, charge - 1, 3);
        BlockRespawnAnchor.sound(nether, anchor.posX, anchor.posY, anchor.posZ, "deplete");
    }

    /** The last point counts, so a bed replaces the anchor. */
    @SubscribeEvent
    public void onWakeUp(PlayerWakeUpEvent event) {
        if (event.setSpawn && !event.entityPlayer.worldObj.isRemote) getData(event.entityPlayer).removeTag(TAG);
    }
}
