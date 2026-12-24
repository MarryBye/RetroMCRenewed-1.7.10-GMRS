package com.marrybye.retromcrenewed.modules.menu.client;

import net.minecraft.client.gui.GuiMainMenu;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Backgrounds of newer versions for the main menu. */
public class MenuClientModule extends Module {

    public MenuClientModule() {
        super("menu");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        MenuConfig.FILE.load(event.getModConfigurationDirectory());
        MinecraftForge.EVENT_BUS.register(this);
        MbUiRegistry.register(new OptionScreen(MenuConfig.FILE, UiIcons.HOME));
    }

    /** After the other mods, whose buttons keep their places. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    @SuppressWarnings("unchecked")
    public void onInit(GuiScreenEvent.InitGuiEvent.Post event) {
        if (event.gui instanceof GuiMainMenu && MenuConfig.backgroundButton) {
            event.buttonList.add(BackgroundButton.create(event.buttonList, event.gui.width, event.gui.height));
        }
    }

    @SubscribeEvent
    public void onPress(GuiScreenEvent.ActionPerformedEvent.Pre event) {
        if (event.button instanceof BackgroundButton button) {
            button.press();
            event.setCanceled(true);
        }
    }
}
