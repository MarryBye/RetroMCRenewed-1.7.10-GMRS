package com.marrybye.retromcrenewed.modules.variants.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;

/** Everything that is made of the stones and planks of other mods, by the mod, the material and the shape. */
final class ChippedTab extends CreativeTabs {

    private static final Shape[] SHAPES = { Shape.CUBE, Shape.STRIPPED_LOG, Shape.STAIRS, Shape.SLAB, Shape.WALL,
        Shape.FENCE, Shape.FENCE_GATE, Shape.DOOR, Shape.TRAPDOOR, Shape.BUTTON, Shape.PRESSURE_PLATE, Shape.SIGN,
        Shape.HANGING_SIGN };

    ChippedTab() {
        super("retromc_chipped");
        this.setBackgroundImageName("item_search.png");
        // It does not fit beside the search field.
        this.setNoTitle();
    }

    static boolean isNeeded() {
        for (ShapeMaterial material : ShapeMaterials.getAll()) if (material.isForeign()) return true;
        return false;
    }

    @Override
    public Item getTabIconItem() {
        return Item.getItemFromBlock(Blocks.stonebrick);
    }

    /** The chiseled one. */
    @Override
    public int func_151243_f() {
        return 3;
    }

    @Override
    public boolean hasSearchBar() {
        return true;
    }

    @Override
    public void displayAllReleventItems(List list) {
        List<ShapeMaterial> materials = new ArrayList<>();
        for (ShapeMaterial material : ShapeMaterials.getAll()) if (material.isForeign()) materials.add(material);
        materials.sort(
            Comparator.comparing(ChippedTab::getMod, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(material -> material.kind)
                .thenComparing(
                    material -> material.getFull(1)
                        .getDisplayName(),
                    String.CASE_INSENSITIVE_ORDER));
        for (ShapeMaterial material : materials) {
            int first = list.size();
            for (Shape shape : SHAPES) {
                add(list, material, shape);
                for (ShapeMaterial patterned : material.getPatterns()) add(list, patterned, shape);
            }
            // In front of them what they are made of.
            if (list.size() > first) list.add(first, material.getFull(1));
        }
    }

    private static void add(List<ItemStack> list, ShapeMaterial material, Shape shape) {
        if (material.has(shape)) list.add(material.getStack(shape, 1));
    }

    private static String getMod(ShapeMaterial material) {
        String name = Block.blockRegistry.getNameForObject(material.getBlock());
        String id = name.substring(0, name.indexOf(':'));
        ModContainer mod = Loader.instance()
            .getIndexedModList()
            .get(id);
        return mod == null ? id : mod.getName();
    }
}
