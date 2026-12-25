package com.marrybye.retromcrenewed.modules.chests.client;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;

import com.marrybye.retromcrenewed.common.client.render.ChestSkinRenderer;
import com.marrybye.retromcrenewed.modules.chests.ChestTier;
import com.marrybye.retromcrenewed.modules.chests.block.TileEntityMetalChest;

final class MetalChestRenderer extends ChestSkinRenderer {

    private static final Skin[] SKINS = new Skin[ChestTier.values().length];
    static {
        for (ChestTier tier : ChestTier.values()) SKINS[tier.ordinal()] = new Skin(tier.getName());
    }

    @Override
    protected Skin getSkin(TileEntityChest chest) {
        return SKINS[((TileEntityMetalChest) chest).getTier()
            .ordinal()];
    }

    @Override
    protected Skin getSkin(ItemStack stack) {
        return SKINS[ChestTier.get(stack.getItemDamage())
            .ordinal()];
    }
}
