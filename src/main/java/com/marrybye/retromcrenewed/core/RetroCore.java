package com.marrybye.retromcrenewed.core;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.IEarlyMixinLoader;
import com.marrybye.retromcrenewed.core.mixin.EarlyMixins;

import cpw.mods.fml.relauncher.FMLLaunchHandler;
import cpw.mods.fml.relauncher.IFMLLoadingPlugin;

/** Loads the mixins into the game and into Forge. It must not touch any class of the game or of a module. */
@IFMLLoadingPlugin.Name("RetroMC Renewed")
@IFMLLoadingPlugin.MCVersion("1.7.10")
public class RetroCore implements IFMLLoadingPlugin, IEarlyMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins.retromcrenewed.early.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedCoreMods) {
        return EarlyMixins.select(
            FMLLaunchHandler.side()
                .isClient(),
            loadedCoreMods);
    }

    @Override
    public String[] getASMTransformerClass() {
        return new String[] { BaublesFallback.class.getName() };
    }

    @Override
    public String getModContainerClass() {
        return BaublesFallback.isInstalled() ? null : "com.marrybye.retromcrenewed.core.BaublesFallback$Container";
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {}

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
