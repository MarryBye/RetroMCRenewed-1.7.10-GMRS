package com.marrybye.retromcrenewed.modules.emisupport.client;

import java.util.Collections;
import java.util.Set;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.emi.client.platform.EmiAgnos;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiReloadManager;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.OrePlace;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.VanillaInfo;
import com.marrybye.retromcrenewed.modules.survey.KnownOres;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * Tells EMI about the content of this mod, so that the modules with that content do not have to know EMI. Every kind of
 * support is a class of its own with an option.
 */
public class EmiSupportClientModule extends Module {

    private Set<String> ores = Collections.emptySet();

    public EmiSupportClientModule() {
        super("emisupport");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        EmiSupportConfig.FILE.load(event.getModConfigurationDirectory());
        MbUiRegistry.register(
            OptionGroup.INTERFACE,
            new OptionScreen(EmiSupportConfig.FILE, UiIcons.BUILD)
                .onSave(() -> { if (EmiReloadManager.isLoaded()) EmiReloadManager.reload(); }));
        KnownOres.addListener(this::onOresCounted);
        VanillaInfo.describe();
        EmiAgnos.addPlugin(new SupportPlugin(), "retromcrenewed");
    }

    /** Lines grow by themselves, but new pages need a reload. */
    private void onOresCounted() {
        Set<String> names = OrePlace.getKnownNames();
        if (names.equals(this.ores)) return;
        this.ores = names;
        if (EmiSupportConfig.ores && EmiReloadManager.isLoaded()) EmiReloadManager.reload();
    }
}
