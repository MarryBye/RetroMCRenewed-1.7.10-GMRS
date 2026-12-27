package com.marrybye.retromcrenewed.common.client.render;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.Tessellator;

/** What a mod with shader packs has to know about blocks. The bridge to it replaces this. */
public class ShaderHooks {

    private static ShaderHooks instance = new ShaderHooks();

    public static ShaderHooks get() {
        return instance;
    }

    public static void set(ShaderHooks hooks) {
        instance = hooks;
    }

    /** What follows is water, whatever block it belongs to. @return what {@link #endWater} needs */
    public short beginWater(Tessellator tessellator) {
        return -1;
    }

    public void endWater(Tessellator tessellator, short previous) {}

    /** Whether the block itself is only drawn in the translucent pass because of a shader pack. */
    public boolean isMovedToTranslucent(Block block) {
        return false;
    }
}
