package com.marrybye.retromcrenewed.common.shape.item;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeBlocks;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A door or a sign, which is an item of its own as in 1.7.10. The damage is the number of the material. */
public abstract class ItemShapePart extends Item {

    private final Shape shape;

    ItemShapePart(Shape shape, CreativeTabs tab) {
        this.shape = shape;
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setUnlocalizedName(RetroMCRenewed.MODID + ".shape" + shape.suffix);
        this.setCreativeTab(tab);
    }

    static ShapeMaterial getMaterial(ItemStack stack) {
        return ShapeMaterials.byNumber(stack.getItemDamage());
    }

    static void playPlaceSound(World world, int x, int y, int z) {
        Block.SoundType sound = world.getBlock(x, y, z).stepSound;
        world.playSoundEffect(
            x + 0.5F,
            y + 0.5F,
            z + 0.5F,
            sound.func_150496_b(),
            (sound.getVolume() + 1.0F) / 2.0F,
            sound.getPitch() * 0.8F);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return ShapeNames.get(getMaterial(stack), this.shape);
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return ShapeNames.getKey(getMaterial(stack), this.shape);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List<ItemStack> list) {
        ShapeBlocks.list(item, tab, null, this.shape, list);
    }
}
