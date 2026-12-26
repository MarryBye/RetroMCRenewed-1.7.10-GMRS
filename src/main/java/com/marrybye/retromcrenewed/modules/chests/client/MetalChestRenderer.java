package com.marrybye.retromcrenewed.modules.chests.client;

import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;

import com.marrybye.retromcrenewed.common.client.render.ChestSkinRenderer;
import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.modules.chests.block.TileEntityMetalChest;

public final class MetalChestRenderer extends ChestSkinRenderer {

    private static final Skin[] SKINS = new Skin[ChestTier.values().length];
    static {
        for (ChestTier tier : ChestTier.values()) SKINS[tier.ordinal()] = new Skin(tier.getName());
    }

    /** Without a world. */
    public static void draw(ChestTier tier) {
        TileEntityMetalChest chest = new TileEntityMetalChest();
        chest.setTier(tier);
        TileEntityRendererDispatcher.instance.renderTileEntityAt(chest, 0, 0, 0, 0);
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
