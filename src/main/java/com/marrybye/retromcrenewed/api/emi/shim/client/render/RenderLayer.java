package com.marrybye.retromcrenewed.api.emi.shim.client.render;

import com.marrybye.retromcrenewed.api.emi.shim.render.RenderSystem;

public enum RenderLayer {

    SOLID,
    CUTOUT,
    TRANSLUCENT,
    GLINT;

    public void startDrawing() {
        switch (this) {
            case SOLID, CUTOUT -> RenderSystem.disableBlend();
            case TRANSLUCENT -> {
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
            }
            case GLINT -> RenderSystem.enableBlend();
        }
    }

    public void endDrawing() {}
}
