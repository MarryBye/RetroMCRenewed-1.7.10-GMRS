package com.marrybye.retromcrenewed.modules.hud.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.GuiIngameForge;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.client.gui.ControlHint;
import com.marrybye.retromcrenewed.common.client.gui.UseHints;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadAction;
import com.marrybye.retromcrenewed.common.entity.GameModes;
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

    /** Above the hearts, the armour and the name of the held item. */
    private static final int HINT_ABOVE_HOTBAR = 88;

    public HudClientModule() {
        super("hud");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        HudConfig.FILE.load(event.getModConfigurationDirectory());
        MinecraftForge.EVENT_BUS.register(this);
        UseHints.add(HudClientModule::findUse);
        MbUiRegistry.register(OptionGroup.INTERFACE, new OptionScreen(HudConfig.FILE, UiIcons.LAYERS));
    }

    /** Forge has just decided what to draw. Mods that replace the food bar still have the last word. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onOverlayStart(RenderGameOverlayEvent.Pre event) {
        if (event.type == RenderGameOverlayEvent.ElementType.ALL && HudConfig.foodWhileRiding
            && Minecraft.getMinecraft().thePlayer.isRiding()) GuiIngameForge.renderFood = true;
    }

    private static String findUse(Minecraft mc, MovingObjectPosition target) {
        if (target == null) return null;
        String action = target.entityHit != null ? UseActions.ofEntity(mc.thePlayer, target.entityHit)
            : UseActions.ofBlock(mc.thePlayer, mc.theWorld, target.blockX, target.blockY, target.blockZ);
        return action == null ? null : StatCollector.translateToLocal("retromcrenewed.use." + action);
    }

    @SubscribeEvent
    public void onHotbar(RenderGameOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.type != RenderGameOverlayEvent.ElementType.HOTBAR || mc.currentScreen != null
            || GameModes.isSpectator(mc.thePlayer)
            || mc.thePlayer.isUsingItem()) return;
        String text = UseHints.find(mc, HudConfig.useHints);
        if (text != null) ControlHint.draw(
            GamepadAction.USE,
            text,
            event.resolution.getScaledWidth() / 2,
            event.resolution.getScaledHeight() - HINT_ABOVE_HOTBAR);
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type == RenderGameOverlayEvent.ElementType.TEXT) {
            EffectIconsOverlay.render(event.resolution.getScaledWidth());
        }
    }
}
