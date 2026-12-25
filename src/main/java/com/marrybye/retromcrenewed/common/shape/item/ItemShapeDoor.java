package com.marrybye.retromcrenewed.common.shape.item;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemDoor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeBlocks;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;

/** Places doors of all materials. */
public class ItemShapeDoor extends ItemShapePart {

    public ItemShapeDoor() {
        super(Shape.DOOR, CreativeTabs.tabRedstone);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (side != 1) return false;
        ++y;
        ShapeMaterial material = getMaterial(stack);
        Block door = ShapeBlocks.getBlock(material.kind, Shape.DOOR);
        if (!player.canPlayerEdit(x, y, z, side, stack) || !player.canPlayerEdit(x, y + 1, z, side, stack)
            || !door.canPlaceBlockAt(world, x, y, z)) {
            return false;
        }
        int direction = MathHelper.floor_double((player.rotationYaw + 180.0F) * 4.0F / 360.0F - 0.5D) & 3;
        ItemDoor.placeDoorBlock(world, x, y, z, direction, door);
        ShapeBlocks.setMaterial(world, x, y, z, material);
        ShapeBlocks.setMaterial(world, x, y + 1, z, material);
        Block.SoundType sound = material.getSound();
        world.playSoundEffect(
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            sound.func_150496_b(),
            (sound.getVolume() + 1.0F) / 2.0F,
            sound.getPitch() * 0.8F);
        --stack.stackSize;
        return true;
    }
}
