package com.marrybye.retromcrenewed.common.shape.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeBlocks;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Two slabs of the same material become a full block. */
public class ItemShapeSlab extends ItemShape {

    private static final int UPPER = 8;

    public ItemShapeSlab(Block block) {
        super(block);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (stack.stackSize == 0) return false;
        if (this.closes(stack, world, x, y, z, side)) return this.close(stack, player, world, x, y, z, side);
        int nextX = x + Facing.offsetsXForSide[side];
        int nextY = y + Facing.offsetsYForSide[side];
        int nextZ = z + Facing.offsetsZForSide[side];
        if (this.isSame(stack, world, nextX, nextY, nextZ)) {
            return this.close(stack, player, world, nextX, nextY, nextZ, side);
        }
        return super.onItemUse(stack, player, world, x, y, z, side, hitX, hitY, hitZ);
    }

    private boolean isSame(ItemStack stack, World world, int x, int y, int z) {
        return world.getBlock(x, y, z) == this.field_150939_a && ShapeBlocks.getMaterial(world, x, y, z)
            .getNumber() == stack.getItemDamage();
    }

    /** Whether the open side of the slab was clicked. */
    private boolean closes(ItemStack stack, World world, int x, int y, int z, int side) {
        boolean upper = (world.getBlockMetadata(x, y, z) & UPPER) != 0;
        return side == (upper ? 0 : 1) && this.isSame(stack, world, x, y, z);
    }

    private boolean close(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side) {
        if (!player.canPlayerEdit(x, y, z, side, stack)) return false;
        ShapeMaterial material = ShapeMaterials.byNumber(stack.getItemDamage());
        Block full = ShapeBlocks.getBlock(((IShapeBlock) this.field_150939_a).getKind(), Shape.DOUBLE_SLAB);
        if (world.checkNoEntityCollision(full.getCollisionBoundingBoxFromPool(world, x, y, z))
            && ShapeBlocks.place(world, x, y, z, material, Shape.DOUBLE_SLAB, 0, 3)) {
            Block.SoundType sound = material.getSound();
            world.playSoundEffect(
                x + 0.5D,
                y + 0.5D,
                z + 0.5D,
                sound.func_150496_b(),
                (sound.getVolume() + 1.0F) / 2.0F,
                sound.getPitch() * 0.8F);
            --stack.stackSize;
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean func_150936_a(World world, int x, int y, int z, int side, EntityPlayer player, ItemStack stack) {
        return this.closes(stack, world, x, y, z, side) || this.isSame(
            stack,
            world,
            x + Facing.offsetsXForSide[side],
            y + Facing.offsetsYForSide[side],
            z + Facing.offsetsZForSide[side]) || super.func_150936_a(world, x, y, z, side, player, stack);
    }
}
