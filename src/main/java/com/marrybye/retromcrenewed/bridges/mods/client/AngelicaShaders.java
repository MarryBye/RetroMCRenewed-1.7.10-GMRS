package com.marrybye.retromcrenewed.bridges.mods.client;

import java.lang.reflect.Method;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;

import com.marrybye.retromcrenewed.common.client.render.ShaderHooks;
import com.marrybye.retromcrenewed.common.util.ModuleLogger;

/**
 * Shader packs of Angelica draw the water of waterlogged blocks and plants like any other water, and may move whole
 * blocks into another pass.
 */
final class AngelicaShaders extends ShaderHooks {

    private static final ModuleLogger LOG = new ModuleLogger("angelica", () -> false);

    private static Object settings;
    private static Method getLayers;
    private static Method getPass;

    static {
        try {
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

    private static void turnOff(Throwable e) {
        settings = null;
        LOG.error("Cannot ask Angelica for the layers of shader packs", e);
    }

    /** Complementary, for example, moves panes of glass. */
    @Override
    public boolean isMovedToTranslucent(Block block) {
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

    private static final long RETRY_INTERVAL_NANOS = 500_000_000L;
    private static volatile boolean initialized;
    private static volatile boolean available;
    private static volatile long lastCheckNanos;
    private static volatile Class<?> stateAwareClass;
    private static volatile Method getOverrideMethod;
    private static volatile Method setOverrideMethod;
    private static volatile short waterMaterialId = -1;

    private static void refreshState() {
        long now = System.nanoTime();
        if (initialized && now - lastCheckNanos < RETRY_INTERVAL_NANOS) return;
        synchronized (AngelicaShaders.class) {
            now = System.nanoTime();
            if (initialized && now - lastCheckNanos < RETRY_INTERVAL_NANOS) return;
            lastCheckNanos = now;
            initialized = true;
            try {
                Class<?> matClass = Class.forName("com.gtnewhorizons.angelica.rendering.BlockMaterialAttribute");
                Method blockMatId = matClass.getMethod("blockMaterialId", Block.class, int.class);
                int id = ((Number) blockMatId.invoke(null, Blocks.water, 0)).intValue();
                if (id < 0) {
                    id = ((Number) blockMatId.invoke(null, Blocks.flowing_water, 0)).intValue();
                }
                if (id < 0) {
                    available = false;
                    return;
                }
                Class<?> tessClass = Class.forName("com.gtnewhorizons.angelica.rendering.StateAwareTessellator");
                Method getter = tessClass.getMethod("angelica$getShaderOverrideBlockId");
                Method setter = tessClass.getMethod("angelica$setShaderOverrideBlockId", short.class);
                stateAwareClass = tessClass;
                getOverrideMethod = getter;
                setOverrideMethod = setter;
                waterMaterialId = (short) id;
                available = true;
            } catch (Throwable ignored) {
                available = false;
            }
        }
    }

    @Override
    public short beginWater(Tessellator tessellator) {
        refreshState();
        if (!available || tessellator == null) return -1;
        try {
            Class<?> tessClass = stateAwareClass;
            if (tessClass == null || !tessClass.isInstance(tessellator)) {
                return -1;
            }
            short previous = ((Number) getOverrideMethod.invoke(tessellator)).shortValue();
            setOverrideMethod.invoke(tessellator, waterMaterialId);
            return previous;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    @Override
    public void endWater(Tessellator tessellator, short previous) {
        if (!available || tessellator == null) return;
        try {
            Class<?> tessClass = stateAwareClass;
            if (tessClass != null && tessClass.isInstance(tessellator)) {
                setOverrideMethod.invoke(tessellator, previous);
            }
        } catch (Throwable ignored) {
            // Angelica not present or incompatible.
        }
    }
}
