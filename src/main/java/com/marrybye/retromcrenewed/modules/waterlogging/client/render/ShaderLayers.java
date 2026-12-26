package com.marrybye.retromcrenewed.modules.waterlogging.client.render;

import java.lang.reflect.Method;
import java.util.Map;

import net.minecraft.block.Block;

import com.marrybye.retromcrenewed.common.util.ModuleLogger;

import cpw.mods.fml.common.Loader;

/** Shader packs of Angelica may move whole blocks into another pass, as Complementary does with panes of glass. */
public final class ShaderLayers {

    private static final ModuleLogger LOG = new ModuleLogger("waterlogging", () -> false);

    private static Object settings;
    private static Method getLayers;
    private static Method getPass;

    static {
        if (Loader.isModLoaded("angelica")) try {
            Class<?> type = Class.forName("net.coderbot.iris.block_rendering.BlockRenderingSettings");
            getPass = Class.forName("com.gtnewhorizons.angelica.rendering.celeritas.BlockRenderLayer")
                .getMethod("toVanillaPass");
            getLayers = type.getMethod("getBlockTypeIds");
            settings = type.getField("INSTANCE")
                .get(null);
        } catch (ReflectiveOperationException | LinkageError e) {
            turnOff(e);
        }
    }

    private ShaderLayers() {}

    private static void turnOff(Throwable e) {
        settings = null;
        LOG.error("Cannot ask Angelica for the layers of shader packs", e);
    }

    /** Whether the block itself is only drawn in the translucent pass because of a shader pack. */
    public static boolean isMovedToTranslucent(Block block) {
        if (settings == null) return false;
        try {
            Map<?, ?> layers = (Map<?, ?>) getLayers.invoke(settings);
            Object layer = layers == null ? null : layers.get(block);
            return layer != null && (Integer) getPass.invoke(layer) == 1;
        } catch (ReflectiveOperationException e) {
            turnOff(e);
            return false;
        }
    }
}
