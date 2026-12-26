package com.marrybye.retromcrenewed.mixins.early.common.client;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;

import com.marrybye.retromcrenewed.common.client.shape.ShapeIcons;
import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.ShapeBlocks;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeButton;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeCube;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeDoor;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeFence;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeFenceGate;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeLog;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapePressurePlate;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeSign;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeSlab;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeStairs;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeTrapdoor;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeWall;

/** The textures of the blocks with a material in the tile entity. */
@Mixin({ BlockShapeButton.class, BlockShapeCube.class, BlockShapeDoor.class, BlockShapeFence.class,
    BlockShapeFenceGate.class, BlockShapeLog.class, BlockShapePressurePlate.class, BlockShapeSign.class,
    BlockShapeSlab.class, BlockShapeStairs.class, BlockShapeTrapdoor.class, BlockShapeWall.class })
public abstract class ShapeBlockMixin extends Block implements IShapeBlock {

    private ShapeBlockMixin() {
        super(null);
    }

    @Override
    public void registerBlockIcons(IIconRegister register) {}

    @Override
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
        return ShapeIcons.get(this, world, x, y, z, side);
    }

    /** Only items come here, so this is their damage. */
    @Override
    public IIcon getIcon(int side, int damage) {
        return ShapeIcons.get(getShape(), ShapeMaterials.byNumber(damage), side);
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        ShapeBlocks.list(item, tab, getKind(), getShape(), list);
    }
}
