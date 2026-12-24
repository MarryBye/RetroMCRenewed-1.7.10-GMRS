package com.marrybye.retromcrenewed.modules.commands.client;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderBlockOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;

import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.modules.commands.spectator.Spectators;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** What the own player sees and does in spectator mode. */
public final class ClientSpectators extends Spectators {

    private static final float SPEED_STEP = 0.005F;
    private static final float MAX_SPEED = 0.2F;

    public static boolean isSpectator() {
        return Minecraft.getMinecraft().playerController != null && GameModes.isSpectator(GameModeKeys.getMode());
    }

    @Override
    protected boolean isSpectator(EntityPlayer player) {
        return super.isSpectator(player) || player == Minecraft.getMinecraft().thePlayer && isSpectator();
    }

    @SubscribeEvent
    public void onHand(RenderHandEvent event) {
        if (isSpectator()) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onHighlight(DrawBlockHighlightEvent event) {
        if (isSpectator()) event.setCanceled(true);
    }

    /** The view stays free inside of blocks. */
    @SubscribeEvent
    public void onOverlay(RenderBlockOverlayEvent event) {
        if (event.overlayType == RenderBlockOverlayEvent.OverlayType.BLOCK && isSpectator()) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onHud(RenderGameOverlayEvent.Pre event) {
        if (!isSpectator()) return;
        MovingObjectPosition target = Minecraft.getMinecraft().objectMouseOver;
        if (event.type == RenderGameOverlayEvent.ElementType.HOTBAR
            || event.type == RenderGameOverlayEvent.ElementType.CROSSHAIRS
                && (target == null || target.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY))
            event.setCanceled(true);
    }

    /** The wheel changes the speed of flying. */
    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (event.dwheel == 0 || !isSpectator()) return;
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        float speed = player.capabilities.getFlySpeed() + Integer.signum(event.dwheel) * SPEED_STEP;
        player.capabilities.setFlySpeed(Math.max(0.0F, Math.min(MAX_SPEED, speed)));
        event.setCanceled(true);
    }
}
