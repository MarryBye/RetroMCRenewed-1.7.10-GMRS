package com.marrybye.retromcrenewed.modules.music.client;

import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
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
        MinecraftForge.EVENT_BUS.register(new LowPass());
        MbUiRegistry.register(OptionGroup.INTERFACE, new OptionScreen(MusicConfig.FILE, UiIcons.NOTEBLOCK));
    }
}
