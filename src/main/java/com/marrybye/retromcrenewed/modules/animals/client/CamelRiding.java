package com.marrybye.retromcrenewed.modules.animals.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import com.marrybye.retromcrenewed.common.client.gui.GuiSprite;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityCamel;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** What the player notices while riding a camel. */
public final class CamelRiding {

    private static final int START_SPRINTING = 4;
    private static final int STOP_SPRINTING = 5;

    private final GuiSprite cooldown = GuiSprite.own("hud/jump_bar_cooldown", 182, 5, 0);
    private boolean isSprinting;

    private static EntityCamel getCamel() {
        EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
        return player != null && player.ridingEntity instanceof EntityCamel camel ? camel : null;
    }

    /** 1.7.10 does not tell the server that a rider sprints. */
    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
        if (getCamel() == null) {
            // On its feet again the game sends its own changes, starting from the state before the ride.
            if (this.isSprinting && player != null) this.send(player, false);
            this.isSprinting = false;
        } else if (player.isSprinting() != this.isSprinting) this.send(player, player.isSprinting());
    }

    private void send(EntityClientPlayerMP player, boolean sprints) {
        this.isSprinting = sprints;
        player.sendQueue.addToSendQueue(new C0BPacketEntityAction(player, sprints ? START_SPRINTING : STOP_SPRINTING));
    }

    @SubscribeEvent
    public void onBarDrawn(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.JUMPBAR) return;
        EntityCamel camel = getCamel();
        if (camel != null && camel.getDashCooldown() > 0) this.cooldown
            .draw(event.resolution.getScaledWidth() / 2 - 91, event.resolution.getScaledHeight() - 29, 182, 5);
    }
}
