package com.marrybye.retromcrenewed.modules.textures.client;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.client.render.BedItemRenderer;

/** The bed of 1.7.10 as an item, which 26.4 has no picture for. */
final class RedBedRenderer extends BedItemRenderer {

    static final String FOOT = "red_bed_foot";
    static final String HEAD = "red_bed_head";

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return TexturesConfig.modernTextures && super.handleRenderType(item, type);
    }

    @Override
    protected String getModel(ItemStack item, boolean head) {
        return head ? HEAD : FOOT;
    }
}
