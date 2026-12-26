package com.marrybye.retromcrenewed.mixins.early.building;

import net.minecraft.block.Block;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;

@Mixin(ItemShears.class)
public class ItemShearsMixin {

    /** Stairs and slabs of wool are cut as fast as wool: the tag shears_major_breaking_speed. */
    @ModifyReturnValue(method = "func_150893_a", at = @At("RETURN"))
    private float building$cutWool(float speed, ItemStack shears, Block block) {
        return block instanceof IShapeBlock shape && shape.getKind() == ShapeKind.WOOL ? Math.max(speed, 5F) : speed;
    }
}
