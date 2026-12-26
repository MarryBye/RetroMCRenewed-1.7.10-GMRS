package com.marrybye.retromcrenewed.modules.music.client;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** The music of 26.4. */
public class MusicClientModule extends Module {

    public MusicClientModule() {
        super("music");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        MusicConfig.FILE.load(event.getModConfigurationDirectory());
        MbUiRegistry.register(new OptionScreen(MusicConfig.FILE, UiIcons.NOTEBLOCK));
    }
}
