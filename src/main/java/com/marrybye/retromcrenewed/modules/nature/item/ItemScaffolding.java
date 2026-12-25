package com.marrybye.retromcrenewed.modules.nature.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.Facing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;
import com.marrybye.retromcrenewed.modules.nature.block.BlockScaffolding;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** ScaffoldingBlockItem of 26.4: used on scaffolding it builds on at its end. */
public class ItemScaffolding extends ItemBlock {

    /** Any side: the place itself was found already. */
    private static final int UP = 1;

    public ItemScaffolding(Block block) {
        super(block);
    }

    private static int[] move(int[] place, int side) {
        return new int[] { place[0] + Facing.offsetsXForSide[side], place[1] + Facing.offsetsYForSide[side],
            place[2] + Facing.offsetsZForSide[side] };
    }

    private static boolean isScaffolding(World world, int[] place) {
        return world.getBlock(place[0], place[1], place[2]) == NatureBlocks.scaffolding;
    }

    private static boolean isReplaceable(World world, int[] place) {
        return world.getBlock(place[0], place[1], place[2])
            .isReplaceable(world, place[0], place[1], place[2]);
    }

    /** {@code updatePlacementContext}: where the next one goes, or null. */
    private static int[] findPlace(World world, int x, int y, int z, int side, EntityPlayer player) {
        int[] place = { x, y, z };
        if (!isScaffolding(world, place) && !isReplaceable(world, place)) place = move(place, side);
        if (!isScaffolding(world, place)) return isReplaceable(world, place)
            && BlockScaffolding.getDistance(world, place[0], place[1], place[2]) < BlockScaffolding.MAX_DISTANCE ? place
                : null;
        int direction = UP;
        if (player.isSneaking()) {
            Vec3 eyes = Vec3
                .createVectorHelper(player.posX, player.boundingBox.minY + player.getEyeHeight(), player.posZ);
            direction = BlockScaffolding.contains(eyes, x, y, z) ? Facing.oppositeSide[side] : side;
        } else if (side == UP)
            direction = Direction.directionToFacing[MathHelper.floor_double(player.rotationYaw / 90 + 0.5D) & 3];
        place = move(place, direction);
        for (int distance = 0; distance < BlockScaffolding.MAX_DISTANCE;) {
            if (place[1] < 0 || place[1] > 255) return null;
            if (!isScaffolding(world, place)) return isReplaceable(world, place) ? place : null;
            place = move(place, direction);
            if (direction > 1) distance++;
        }
        return null;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        int[] place = findPlace(world, x, y, z, side, player);
        if (place == null) return false;
        Block block = this.field_150939_a;
        int px = place[0];
        int py = place[1];
        int pz = place[2];
        if (!player.canPlayerEdit(px, py, pz, side, stack)
            || !world.canPlaceEntityOnSide(block, px, py, pz, false, side, player, stack)) return false;
        int meta = block.onBlockPlaced(world, px, py, pz, side, hitX, hitY, hitZ, 0);
        if (!this.placeBlockAt(stack, player, world, px, py, pz, side, hitX, hitY, hitZ, meta)) return true;
        world.playSoundEffect(
            px + 0.5D,
            py + 0.5D,
            pz + 0.5D,
            block.stepSound.func_150496_b(),
            (block.stepSound.getVolume() + 1) / 2,
            block.stepSound.getPitch() * 0.8F);
        stack.stackSize--;
        return true;
    }

    /** Whether the client asks the server at all. */
    @Override
    @SideOnly(Side.CLIENT)
    public boolean func_150936_a(World world, int x, int y, int z, int side, EntityPlayer player, ItemStack stack) {
        return findPlace(world, x, y, z, side, player) != null;
    }
}
