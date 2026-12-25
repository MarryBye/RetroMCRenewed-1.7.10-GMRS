package com.marrybye.retromcrenewed.common.shape.block;

import java.util.Random;

import net.minecraft.block.BlockDoor;
import net.minecraft.item.Item;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeBlocks;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockShapeDoor extends BlockDoor implements IShapeBlock {

    private final ShapeKind kind;

    public BlockShapeDoor(ShapeKind kind) {
        super(kind.material);
        this.kind = kind;
        this.disableStats();
    }

    @Override
    public ShapeKind getKind() {
        return this.kind;
    }

    @Override
    public Shape getShape() {
        return Shape.DOOR;
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return (meta & 8) != 0 ? null : ShapeBlocks.getItem(this.kind, Shape.DOOR);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return ShapeBlocks.getItem(this.kind, Shape.DOOR);
    }
}
