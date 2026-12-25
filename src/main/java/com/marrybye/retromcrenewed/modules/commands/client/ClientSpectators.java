package com.marrybye.retromcrenewed.modules.commands.client;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderBlockOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;

import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.modules.commands.network.CommandsNetwork;
import com.marrybye.retromcrenewed.modules.commands.network.SpectatorAction;
import com.marrybye.retromcrenewed.modules.commands.network.SpectatorAction.Type;
import com.marrybye.retromcrenewed.modules.commands.spectator.Spectators;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** What the own player sees and does in spectator mode. */
public final class ClientSpectators extends Spectators {

    private static final float SPEED_STEP = 0.005F;
    private static final float MAX_SPEED = 0.2F;

    public static boolean isSpectator() {
        return Minecraft.getMinecraft().playerController != null && GameModes.isSpectator(GameModeKeys.getMode());
    }

    /** Left click. */
    public static void attack() {
        Entity entity = getTarget(MovingObjectType.ENTITY) == null ? null
            : getTarget(MovingObjectType.ENTITY).entityHit;
        if (entity != null && !ClientCamera.isWatching())
            CommandsNetwork.INSTANCE.sendToServer(new SpectatorAction(Type.WATCH, entity.getEntityId()));
    }

    /** Right click looks into chests. */
    public static void use() {
        MovingObjectPosition block = getTarget(MovingObjectType.BLOCK);
        MovingObjectPosition entity = getTarget(MovingObjectType.ENTITY);
        if (block != null) CommandsNetwork.INSTANCE
            .sendToServer(new SpectatorAction(Type.OPEN_BLOCK, block.blockX, block.blockY, block.blockZ));
        else if (entity != null) CommandsNetwork.INSTANCE
            .sendToServer(new SpectatorAction(Type.OPEN_ENTITY, entity.entityHit.getEntityId()));
    }

    private static MovingObjectPosition getTarget(MovingObjectType type) {
        MovingObjectPosition target = Minecraft.getMinecraft().objectMouseOver;
        return target != null && target.typeOfHit == type ? target : null;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        ClientCamera.tick();
        if (SpectatorHud.isActive() && !isSpectator()) SpectatorHud.close();
    }

    /** The own player is at the place of the watched entity and would hide the view. */
    @SubscribeEvent
    public void onRenderPlayer(RenderPlayerEvent.Pre event) {
        if (event.entityPlayer == Minecraft.getMinecraft().thePlayer && ClientCamera.isWatching())
            event.setCanceled(true);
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
        if (event.type == RenderGameOverlayEvent.ElementType.HOTBAR) SpectatorHud.draw(event.resolution);
        MovingObjectPosition target = Minecraft.getMinecraft().objectMouseOver;
        if (event.type == RenderGameOverlayEvent.ElementType.HOTBAR
            || event.type == RenderGameOverlayEvent.ElementType.CROSSHAIRS
                && (target == null || target.typeOfHit != MovingObjectType.ENTITY))
            event.setCanceled(true);
    }

    /** The wheel moves through the menu or changes the speed of flying. */
    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (event.dwheel == 0 || !isSpectator()) return;
        event.setCanceled(true);
        if (SpectatorHud.isActive()) {
            SpectatorHud.scroll(-Integer.signum(event.dwheel));
            return;
        }
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        float speed = player.capabilities.getFlySpeed() + Integer.signum(event.dwheel) * SPEED_STEP;
        player.capabilities.setFlySpeed(Math.max(0.0F, Math.min(MAX_SPEED, speed)));
    }
}
