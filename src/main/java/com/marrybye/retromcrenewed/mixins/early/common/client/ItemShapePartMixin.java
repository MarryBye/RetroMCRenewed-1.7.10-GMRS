package com.marrybye.retromcrenewed.mixins.early.common.client;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.marrybye.retromcrenewed.common.client.shape.ShapeIcons;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;
import com.marrybye.retromcrenewed.common.shape.item.ItemShapePart;

@Mixin(ItemShapePart.class)
public abstract class ItemShapePartMixin extends Item {

    @Final
    @Shadow(remap = false)
    private Shape shape;

    @Override
    public IIcon getIconFromDamage(int damage) {
        return ShapeIcons.getItem(this.shape, ShapeMaterials.byNumber(damage));
    }

    /** {@link ShapeIcons} does it. */
    @Override
    public void registerIcons(IIconRegister register) {}
}
