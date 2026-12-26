package com.marrybye.retromcrenewed.common.shape.item;

import java.util.regex.Pattern;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;

/** Names of items made of any material. */
final class ShapeNames {

    private static final String PREFIX = RetroMCRenewed.MODID + ".shape.";

    /** Fir Wood Planks give a Fir Door, not a Fir Wood Planks Door. */
    private static final Pattern PLANKS = Pattern.compile("( Wood(en)?)? Planks?$", Pattern.CASE_INSENSITIVE);

    private ShapeNames() {}

    /** Without the ending {@code .name}. */
    static String getKey(ShapeMaterial material, Shape shape) {
        String kind = shape == Shape.DOOR || shape == Shape.SIGN || shape == Shape.HANGING_SIGN ? "item." : "tile.";
        return kind + RetroMCRenewed.MODID
            + "."
            + material.getName(shape)
                .replace(':', '.');
    }

    /** The name of 26.4 if there is one, otherwise it is put together. */
    static String get(ShapeMaterial material, Shape shape) {
        String key = getKey(material, shape) + ".name";
        if (StatCollector.canTranslate(key)) return StatCollector.translateToLocal(key);
        ShapeMaterial origin = material.origin;
        Block block = origin.getBlock();
        ItemStack full = new ItemStack(block, 1, origin.getMeta());
        String name = full.getItem() != null ? full.getDisplayName() : block.getLocalizedName();
        if (material.isForeign() && material.kind.isWooden()) name = PLANKS.matcher(name)
            .replaceFirst("");
        if (material.pattern != null) {
            name = StatCollector.translateToLocalFormatted(PREFIX + "pattern." + material.pattern.id, name);
        }
        return shape == Shape.CUBE ? name
            : StatCollector.translateToLocalFormatted(PREFIX + shape.suffix.substring(1), name);
    }
}
