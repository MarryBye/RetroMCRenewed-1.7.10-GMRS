package com.marrybye.retromcrenewed.modules.hud.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.GuiIngameForge;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** What the game shows over the world, and the effects next to the inventory. */
public class HudClientModule extends Module {

    public HudClientModule() {
        super("hud");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        HudConfig.FILE.load(event.getModConfigurationDirectory());
        MinecraftForge.EVENT_BUS.register(this);
        MbUiRegistry.register(OptionGroup.INTERFACE, new OptionScreen(HudConfig.FILE, UiIcons.LAYERS));
    }

    /** Forge has just decided what to draw. Mods that replace the food bar still have the last word. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onOverlayStart(RenderGameOverlayEvent.Pre event) {
        if (event.type == RenderGameOverlayEvent.ElementType.ALL && HudConfig.foodWhileRiding
            && Minecraft.getMinecraft().thePlayer.isRiding()) GuiIngameForge.renderFood = true;
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type == RenderGameOverlayEvent.ElementType.TEXT) {
            EffectIconsOverlay.render(event.resolution.getScaledWidth());
        }
    }
}
