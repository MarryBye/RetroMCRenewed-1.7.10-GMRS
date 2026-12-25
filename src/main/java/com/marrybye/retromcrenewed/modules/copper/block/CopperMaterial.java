package com.marrybye.retromcrenewed.modules.copper.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;

/** What opens by hand although it is of metal: 1.7.10 keeps doors of its iron closed. */
final class CopperMaterial extends Material {

    static final Material DOOR = new CopperMaterial();
    static final Material TRAPDOOR = new CopperMaterial().setRequiresTool();

    private CopperMaterial() {
        super(MapColor.adobeColor);
    }
}
