package com.marrybye.retromcrenewed.modules.neiplugins.client.original.lib.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;

public class TextureUtils {

    /** @param index 0 for blocks, 1 for items */
    public static void bindAtlas(int index) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(index == 0 ? TextureMap.locationBlocksTexture : TextureMap.locationItemsTexture);
    }
}
