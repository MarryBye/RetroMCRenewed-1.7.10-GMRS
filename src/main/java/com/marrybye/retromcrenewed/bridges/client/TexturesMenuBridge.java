package com.marrybye.retromcrenewed.bridges.client;

import com.marrybye.retromcrenewed.bridges.IBridge;
import com.marrybye.retromcrenewed.modules.menu.client.PanoramaRenderer;
import com.marrybye.retromcrenewed.modules.textures.client.ModernMenu;

/** The panorama of the title screen is behind all menus. */
public final class TexturesMenuBridge implements IBridge {

    @Override
    public void connect() {
        ModernMenu.setPanorama(PanoramaRenderer::render);
    }
}
