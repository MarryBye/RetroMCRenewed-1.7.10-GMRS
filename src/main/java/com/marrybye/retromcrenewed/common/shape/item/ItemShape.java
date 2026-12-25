package com.marrybye.retromcrenewed.common.shape.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.ShapeBlocks;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;

/** The damage is the number of the material. */
public class ItemShape extends ItemBlock {

    public ItemShape(Block block) {
        super(block);
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, int metadata) {
        if (!super.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, metadata)) return false;
        ShapeBlocks.setMaterial(world, x, y, z, ShapeMaterials.byNumber(stack.getItemDamage()));
        return true;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return ShapeNames
            .get(ShapeMaterials.byNumber(stack.getItemDamage()), ((IShapeBlock) this.field_150939_a).getShape());
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return ShapeNames
            .getKey(ShapeMaterials.byNumber(stack.getItemDamage()), ((IShapeBlock) this.field_150939_a).getShape());
    }
}
