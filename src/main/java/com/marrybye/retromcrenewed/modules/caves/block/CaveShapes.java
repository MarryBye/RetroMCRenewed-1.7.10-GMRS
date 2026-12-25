package com.marrybye.retromcrenewed.modules.caves.block;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.registry.MergedBlocks;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;

import cpw.mods.fml.common.registry.GameRegistry;

/** Stairs, slabs and walls of the cave stones together with their recipes. */
public final class CaveShapes {

    private static final Shape[] SHAPES_OF_STONE = { Shape.STAIRS, Shape.SLAB, Shape.DOUBLE_SLAB, Shape.WALL };
    private static final List<ItemStack[]> SHAPES = new ArrayList<>();

    private CaveShapes() {}

    /** {@code sulfur_bricks} give {@code sulfur_brick}. */
    private static String getMaterialName(ItemStack base) {
        String name = base.getUnlocalizedName();
        name = name.substring(name.lastIndexOf('.') + 1);
        return name.endsWith("bricks") ? name.substring(0, name.length() - 1) : name;
    }

    /** Registers the shapes of the blocks of a family. */
    static void register(String family, ItemStack... bases) {
        ShapeMaterial[] materials = new ShapeMaterial[bases.length];
        for (int i = 0; i < bases.length; i++) {
            ShapeMaterial material = ShapeMaterials
                .add(getMaterialName(bases[i]), Block.getBlockFromItem(bases[i].getItem()), bases[i].getItemDamage());
            for (Shape shape : SHAPES_OF_STONE) {
                material.add(shape);
                MergedBlocks.add(material, shape);
            }
            materials[i] = material;
            SHAPES.add(
                new ItemStack[] { bases[i], material.getStack(Shape.STAIRS, 4), material.getStack(Shape.SLAB, 6),
                    material.getStack(Shape.WALL, 6) });
        }
        // Slabs and walls of a family used to share a block.
        for (Shape shape : new Shape[] { Shape.SLAB, Shape.DOUBLE_SLAB, Shape.WALL }) {
            MergedBlocks.add(family + shape.suffix, family + shape.suffix, shape, materials);
        }
    }

    static ItemStack slabOf(ItemStack base) {
        for (ItemStack[] shape : SHAPES) {
            if (shape[0].isItemEqual(base)) {
                return new ItemStack(shape[2].getItem(), 1, shape[2].getItemDamage());
            }
        }
        throw new IllegalArgumentException(base.getUnlocalizedName());
    }

    static void addRecipes() {
        for (ItemStack[] shape : SHAPES) {
            GameRegistry.addRecipe(shape[1].copy(), "#  ", "## ", "###", '#', shape[0]);
            GameRegistry.addRecipe(shape[2].copy(), "###", '#', shape[0]);
            GameRegistry.addRecipe(shape[3].copy(), "###", "###", '#', shape[0]);
        }
    }
}
