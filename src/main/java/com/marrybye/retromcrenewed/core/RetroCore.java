package com.marrybye.retromcrenewed.core;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.launchwrapper.Launch;

import com.gtnewhorizon.gtnhmixins.IEarlyMixinLoader;
import com.marrybye.retromcrenewed.bridges.mods.options.AngelicaOptions;
import com.marrybye.retromcrenewed.bridges.mods.options.ModOptions;
import com.marrybye.retromcrenewed.core.mixin.EarlyMixins;

import cpw.mods.fml.relauncher.FMLLaunchHandler;
import cpw.mods.fml.relauncher.IFMLLoadingPlugin;

/** Loads the mixins into the game and into Forge. It must not touch any class of the game or of a module. */
@IFMLLoadingPlugin.Name("RetroMC Renewed")
@IFMLLoadingPlugin.MCVersion("1.7.10")
public class RetroCore implements IFMLLoadingPlugin, IEarlyMixinLoader {

    /**
     * FML would register the transformer when it is our turn. The core mod of Thaumcraft can be earlier, and
     * {@link BaublesFallback} has to change it before it starts. If FML finds it after us, it is protected from
     * transformers again, so {@link #getASMTransformerClass} repeats this when all core mods are known.
     */
    public RetroCore() {
        Launch.classLoader.registerTransformer(ApiFallback.class.getName());
        Launch.classLoader.registerTransformer(BaublesFallback.class.getName());
        reachDownloaders();
        ModOptions.prepare();
        AngelicaOptions.drawsTexts();
    }

    private static void reachDownloaders() {
        if (!BaublesFallback.isInstalled()) BaublesFallback.reachDownloaders();
    }

    @Override
    public String getMixinConfig() {
        return "mixins.retromcrenewed.early.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedCoreMods) {
        ModOptions.turnOff();
        Set<String> loaded = new HashSet<>(loadedCoreMods);
        if (AngelicaOptions.drawsTexts()) loaded.add(EarlyMixins.FONT_OF_ANGELICA);
        return EarlyMixins.select(
            FMLLaunchHandler.side()
                .isClient(),
            loaded);
    }

    @Override
    public String[] getASMTransformerClass() {
        reachDownloaders();
        return null;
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
