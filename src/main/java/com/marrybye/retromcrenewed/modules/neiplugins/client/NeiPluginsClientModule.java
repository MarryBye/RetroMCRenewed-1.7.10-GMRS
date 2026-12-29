package com.marrybye.retromcrenewed.modules.neiplugins.client;

import java.util.concurrent.Callable;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.emi.client.platform.EmiAgnos;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.guihook.GuiContainerManager;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * Nearly every mod of 1.7.10 with machines has a plugin for Not Enough Items. EMI shows what these plugins tell, so
 * that
 * no mod needs to be supported by itself.
 */
public class NeiPluginsClientModule extends Module {

    public NeiPluginsClientModule() {
        super("neiplugins");
    }

    /** For plugins whose class is not called {@code NEI...Config}. */
    public static void addPlugin(String mod, Callable<?> plugin) {
        NeiMods.add(mod, plugin);
    }

    /** For a mod that has nothing which EMI does not show already. */
    public static void skip(String mod) {
        NeiMods.skip(mod);
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        NeiPluginsConfig.FILE.load(event.getModConfigurationDirectory());
        MbUiRegistry.register(OptionGroup.INTERFACE, new OptionScreen(NeiPluginsConfig.FILE, UiIcons.BUILD));
        if (!NeiPluginsConfig.enabled || Loader.isModLoaded("NotEnoughItems")) return;
        EmiAgnos.addPlugin(new NeiPlugin(), "neiplugins");
        NeiTooltips.register();
        GuiContainerManager.addDrawHandler(new NeiPanels());
    }
}
