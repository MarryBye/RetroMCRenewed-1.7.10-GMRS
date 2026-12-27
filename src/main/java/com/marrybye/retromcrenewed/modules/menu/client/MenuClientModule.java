package com.marrybye.retromcrenewed.modules.menu.client;

import net.minecraft.client.gui.GuiMainMenu;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadConfig;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadController;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.menu.client.screen.ModernScreens;
import com.marrybye.retromcrenewed.modules.menu.client.screen.NewWorldRules;
import com.marrybye.retromcrenewed.modules.menu.client.screen.WorldIcons;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Backgrounds of newer versions for the main menu, and the other menus arranged as in 26.4. */
public class MenuClientModule extends Module {

    public MenuClientModule() {
        super("menu");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        MenuConfig.FILE.load(event.getModConfigurationDirectory());
        KeyBindingExt.load(event.getModConfigurationDirectory());
        GamepadConfig.load(event.getModConfigurationDirectory());
        MinecraftForge.EVENT_BUS.register(this);
        ModernScreens screens = new ModernScreens();
        MinecraftForge.EVENT_BUS.register(screens);
        FMLCommonHandler.instance()
            .bus()
            .register(screens);
        GamepadController gamepad = new GamepadController();
        MinecraftForge.EVENT_BUS.register(gamepad);
        FMLCommonHandler.instance()
            .bus()
            .register(gamepad);
        MinecraftForge.EVENT_BUS.register(new NewWorldRules());
        MinecraftForge.EVENT_BUS.register(new WorldIcons());
        MbUiRegistry.register(OptionGroup.INTERFACE, new OptionScreen(MenuConfig.FILE, UiIcons.HOME));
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
