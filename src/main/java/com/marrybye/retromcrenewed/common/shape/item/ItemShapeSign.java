package com.marrybye.retromcrenewed.common.shape.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.Facing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeBlocks;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;

/** Places signs of all materials on the ground or on a wall. */
public class ItemShapeSign extends ItemShapePart {

    public ItemShapeSign() {
        super(Shape.SIGN, CreativeTabs.tabDecorations);
        this.setMaxStackSize(16);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (side == 0 || !world.getBlock(x, y, z)
            .getMaterial()
            .isSolid()) {
            return false;
        }
        x += Facing.offsetsXForSide[side];
        y += Facing.offsetsYForSide[side];
        z += Facing.offsetsZForSide[side];
        ShapeMaterial material = getMaterial(stack);
        if (!player.canPlayerEdit(x, y, z, side, stack) || !ShapeBlocks.getBlock(material.kind, Shape.SIGN)
            .canPlaceBlockAt(world, x, y, z)) {
            return false;
        }
        if (world.isRemote) return true;
        if (side == 1) {
            int rotation = MathHelper.floor_double((player.rotationYaw + 180.0F) * 16.0F / 360.0F + 0.5D) & 15;
            ShapeBlocks.place(world, x, y, z, material, Shape.SIGN, rotation, 3);
        } else {
            ShapeBlocks.place(world, x, y, z, material, Shape.WALL_SIGN, side, 3);
        }
        playPlaceSound(world, x, y, z);
        --stack.stackSize;
        if (world.getTileEntity(x, y, z) instanceof TileEntitySign sign) player.func_146100_a(sign);
        return true;
    }
}
