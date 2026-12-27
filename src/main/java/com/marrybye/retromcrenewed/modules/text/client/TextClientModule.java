package com.marrybye.retromcrenewed.modules.text.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.client.text.ModernFont;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.mixins.early.text.client.GuiScreenBookAccessor;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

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
        MinecraftForge.EVENT_BUS.register(this);
        applyOptions();
        MbUiRegistry.register(
            OptionGroup.INTERFACE,
            new OptionScreen(TextConfig.FILE, UiIcons.LANGUAGE).onSave(TextClientModule::applyOptions));
    }

    /** Mods that have a screen of their own for books keep it. */
    @SubscribeEvent
    public void onOpen(GuiOpenEvent event) {
        if (!TextConfig.textSelection || event.gui == null) return;
        if (event.gui.getClass() == GuiScreenBook.class) {
            GuiScreenBookAccessor book = (GuiScreenBookAccessor) event.gui;
            event.gui = new BookScreen(book.text$getOwner(), book.text$getStack(), book.text$isEditable());
        }
    }

    private static void applyOptions() {
        ModernFont.setEnabled(TextConfig.modernFont);
        // The game only asks for the small font when the language changes.
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.fontRenderer != null) minecraft.fontRenderer.setUnicodeFlag(minecraft.func_152349_b());
    }
}
