package com.marrybye.retromcrenewed.bridges.mods.client;

import java.lang.reflect.Method;

import org.apache.logging.log4j.LogManager;

import com.marrybye.retromcrenewed.bridges.IBridge;
import com.marrybye.retromcrenewed.common.client.render.ShaderHooks;
import com.marrybye.retromcrenewed.modules.accessories.client.LanternLights;

/** Shader packs and dynamic lights. Its settings screens belong to the module "menu", its options to the core. */
final class AngelicaBridge implements IBridge {

    private Method areLightsEnabled;

    @Override
    public void connect() {
        ShaderHooks.set(new AngelicaShaders());
        LanternLights.setSmoothLights(this::hasSmoothLights);
        try {
            this.areLightsEnabled = Class.forName("com.gtnewhorizons.angelica.dynamiclights.DynamicLights")
                .getMethod("isEnabled");
        } catch (ReflectiveOperationException e) {
            this.fail(e);
        }
    }

    private boolean hasSmoothLights() {
        try {
            return this.areLightsEnabled != null && (Boolean) this.areLightsEnabled.invoke(null);
        } catch (ReflectiveOperationException e) {
            this.fail(e);
            return false;
        }
    }

    private void fail(Exception e) {
        this.areLightsEnabled = null;
        LogManager.getLogger("RetroMC Renewed")
            .warn("Cannot use the dynamic lights of Angelica", e);
    }
}
