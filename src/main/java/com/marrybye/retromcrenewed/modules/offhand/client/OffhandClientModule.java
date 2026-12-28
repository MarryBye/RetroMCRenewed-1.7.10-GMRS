package com.marrybye.retromcrenewed.modules.offhand.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.inventory.Slot;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.TextureStitchEvent;

import org.lwjgl.input.Keyboard;

import com.marrybye.retromcrenewed.common.client.gui.slots.RealSlots;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotHints;
import com.marrybye.retromcrenewed.common.client.gui.tooltip.ControlHints;
import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;
import com.marrybye.retromcrenewed.common.client.input.KeyConflictContext;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadAction;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.modules.offhand.OffhandModule;
import com.marrybye.retromcrenewed.modules.offhand.SlotOffhand;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

public class OffhandClientModule extends OffhandModule {

    public static final KeyBinding EXCHANGE = new KeyBinding(
        "key.retromcrenewed.swapOffhand",
        Keyboard.KEY_F,
        "key.categories.inventory");

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        ClientRegistry.registerKeyBinding(EXCHANGE);
        KeyBindingExt.setContext(EXCHANGE.getKeyDescription(), KeyConflictContext.UNIVERSAL);
        SlotHints.add(OffhandClientModule::describeExchange);
        FMLCommonHandler.instance()
            .bus()
            .register(this);
    }

    /** GuiContainerMixin exchanges the item below the mouse. */
    private static void describeExchange(GuiContainer gui, Slot slot, ControlHints hints) {
        if (SlotHints.isInItem(slot) || RealSlots.isCatalogue(gui)) return;
        String exchange = StatCollector.translateToLocal("retromcrenewed.inventory.hint.offhand");
        hints.key(EXCHANGE, exchange);
        hints.gamepad(GamepadAction.SLOT_OFFHAND, exchange);
    }

    /** The server exchanges the items and sends them, as in 26.4. */
    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.thePlayer == null) return;
        while (EXCHANGE.isPressed())
            mc.thePlayer.sendQueue.addToSendQueue(new C07PacketPlayerDigging(Offhand.EXCHANGE, 0, 0, 0, 0));
    }

    @SubscribeEvent
    public void onHotbar(RenderGameOverlayEvent.Post event) {
        if (event.type == RenderGameOverlayEvent.ElementType.HOTBAR) OffhandHud
            .render(event.resolution.getScaledWidth(), event.resolution.getScaledHeight(), event.partialTicks);
    }

    @SubscribeEvent
    public void onTextures(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() == 1)
            SlotOffhand.emptyIcon = event.map.registerIcon("retromcrenewed:empty_slot_shield");
    }
}
