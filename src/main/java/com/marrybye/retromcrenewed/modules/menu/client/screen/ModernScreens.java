package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiCreateWorld;
import net.minecraft.client.gui.GuiLanguage;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiRenameWorld;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenResourcePacks;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;

import org.lwjgl.input.Keyboard;

import com.marrybye.retromcrenewed.modules.menu.client.MenuConfig;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Gives the screens of 1.7.10 the arrangement of 26.4. Screens with which other mods replace them stay as they are. */
public final class ModernScreens {

    /** After other mods have added their buttons. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    @SuppressWarnings("unchecked")
    public void onInit(GuiScreenEvent.InitGuiEvent.Post event) {
        IModernScreen screen = (IModernScreen) event.gui;
        ScreenAddon old = screen.menu$getAddon();
        screen.menu$setAddon(MenuConfig.modernScreens ? create(event.gui, event.buttonList, old) : null);
    }

    private static ScreenAddon create(GuiScreen screen, List<GuiButton> buttons, ScreenAddon old) {
        Class<?> type = screen.getClass();
        if (type == GuiCreateWorld.class) return new CreateWorldAddon((GuiCreateWorld) screen, buttons, old);
        if (type == GuiSelectWorld.class) return new SelectWorldAddon((GuiSelectWorld) screen, buttons, old);
        if (type == GuiRenameWorld.class) return new EditWorldAddon((GuiRenameWorld) screen, buttons);
        if (type == GuiMultiplayer.class) return new MultiplayerAddon((GuiMultiplayer) screen, buttons);
        if (type == GuiScreenResourcePacks.class) {
            return new ResourcePacksAddon((GuiScreenResourcePacks) screen, buttons, old);
        }
        if (type == GuiOptions.class) return new OptionsAddon(screen, buttons);
        if (type == GuiVideoSettings.class) return VideoSettingsAddon.create((GuiVideoSettings) screen, buttons, old);
        if (type == GuiControls.class) return new KeyBindsAddon((GuiControls) screen, buttons, old);
        if (type == GuiLanguage.class) return new LanguageAddon((GuiLanguage) screen, buttons, old);
        return null;
    }

    public static ScreenAddon of(GuiScreen screen) {
        return screen == null ? null : ((IModernScreen) screen).menu$getAddon();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDraw(GuiScreenEvent.DrawScreenEvent.Pre event) {
        ScreenAddon addon = of(event.gui);
        if (addon != null && addon.draw(event.mouseX, event.mouseY)) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDrawPost(GuiScreenEvent.DrawScreenEvent.Post event) {
        ScreenAddon addon = of(event.gui);
        if (addon != null) addon.drawAfter(event.mouseX, event.mouseY);
    }

    @SubscribeEvent
    public void onPress(GuiScreenEvent.ActionPerformedEvent.Pre event) {
        ScreenAddon addon = of(event.gui);
        if (addon != null && event.button.enabled && addon.press(event.button)) {
            event.button.func_146113_a(
                Minecraft.getMinecraft()
                    .getSoundHandler());
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        ScreenAddon addon = of(Minecraft.getMinecraft().currentScreen);
        if (addon != null) addon.tick();
    }

    /** The search fields need repeated keys, the next screen may not. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onOpen(GuiOpenEvent event) {
        event.gui = Angelica.replace(event.gui);
        if (of(Minecraft.getMinecraft().currentScreen) != null) {
            Keyboard.enableRepeatEvents(false);
        }
    }
}
