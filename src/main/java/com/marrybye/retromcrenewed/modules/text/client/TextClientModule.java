package com.marrybye.retromcrenewed.modules.text.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** The font of 26.4, which has letters of full size for many more languages, and the selection of text in fields. */
public class TextClientModule extends Module {

    public TextClientModule() {
        super("text");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        TextConfig.FILE.load(event.getModConfigurationDirectory());
        ((IReloadableResourceManager) Minecraft.getMinecraft()
            .getResourceManager()).registerReloadListener(ModernFont.INSTANCE);
        updateUnicodeFlag();
        MbUiRegistry
            .register(new OptionScreen(TextConfig.FILE, UiIcons.LANGUAGE).onSave(TextClientModule::updateUnicodeFlag));
    }

    /** The game only asks for the small font when the language changes. */
    private static void updateUnicodeFlag() {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.fontRenderer != null) minecraft.fontRenderer.setUnicodeFlag(minecraft.func_152349_b());
    }
}
