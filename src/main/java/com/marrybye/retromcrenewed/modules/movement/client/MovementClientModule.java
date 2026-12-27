package com.marrybye.retromcrenewed.modules.movement.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentTranslation;

import com.marrybye.retromcrenewed.common.client.animation.BipedAnimations;
import com.marrybye.retromcrenewed.common.entity.IPlayerResizeable;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.movement.MovementConfig;
import com.marrybye.retromcrenewed.modules.movement.MovementModule;
import com.marrybye.retromcrenewed.modules.movement.network.MovementNetwork;
import com.marrybye.retromcrenewed.modules.movement.network.PacketSendKey;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

public class MovementClientModule extends MovementModule {

    private boolean wasCrawlKeyDown;

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        BipedAnimations.register(BipedAnimations.Order.USE_ITEM, new EatingAnimation());
        BipedAnimations.register(BipedAnimations.Order.MOVE, new SwimAnimation());
        BipedAnimations.register(BipedAnimations.Order.MOVE, new CrouchAnimation());
        BipedAnimations.register(BipedAnimations.Order.MOVE, new GlideAnimation());
        MbUiRegistry.register(OptionGroup.GENERAL, new OptionScreen(MovementConfig.FILE, UiIcons.EXPLORE));
        FMLCommonHandler.instance()
            .bus()
            .register(this);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        Keybindings.register();
    }

    @Override
    public void onSpinAttack(boolean active) {
        IPlayerResizeable player = (IPlayerResizeable) Minecraft.getMinecraft().thePlayer;
        if (player == null) return;
        if (!active) {
            player.stopSpinAttack();
        } else if (!player.isSpinAttacking()) {
            // The local client predicted the spin on release; do not reset a running timer.
            player.startSpinAttack(20);
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!MovementConfig.enableToggleCrawling || Keybindings.forceCrawling == null) {
            this.wasCrawlKeyDown = false;
            return;
        }
        if (Minecraft.getMinecraft().theWorld == null) this.wasCrawlKeyDown = false;
        boolean wasPressed = false;
        // Also a press that is shorter than a tick.
        while (Keybindings.forceCrawling.isPressed()) wasPressed = true;
        boolean wasReleased = this.wasCrawlKeyDown && !Keybindings.forceCrawling.getIsKeyPressed();
        this.wasCrawlKeyDown = Keybindings.forceCrawling.getIsKeyPressed();
        if (!(Minecraft.getMinecraft().thePlayer instanceof IPlayerResizeable player)) return;
        if (MovementConfig.holdToCrawl && wasReleased) {
            crawl(player, false);
        } else if (!wasPressed || MovementConfig.holdToCrawl && !this.wasCrawlKeyDown) {
            return;
        } else if (!player.canForceCrawling()) {
            Minecraft.getMinecraft().thePlayer
                .addChatMessage(new ChatComponentTranslation("chat.retromcrenewed.cannot_toggle_crawling"));
        } else {
            crawl(player, MovementConfig.holdToCrawl || !player.isForcingCrawling());
        }
    }

    /** At once, without waiting for the answer of the server. */
    private static void crawl(IPlayerResizeable player, boolean crawls) {
        player.setForcingCrawling(crawls);
        MovementNetwork.INSTANCE.sendToServer(
            new PacketSendKey(
                crawls ? PacketSendKey.KeybindPacket.START_CRAWLING : PacketSendKey.KeybindPacket.STOP_CRAWLING));
    }
}
