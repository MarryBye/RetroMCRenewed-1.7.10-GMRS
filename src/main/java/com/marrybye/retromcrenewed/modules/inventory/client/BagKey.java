package com.marrybye.retromcrenewed.modules.inventory.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Keyboard;

import com.marrybye.retromcrenewed.common.client.gui.slots.InventoryTabs;
import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;
import com.marrybye.retromcrenewed.common.client.input.KeyConflictContext;
import com.marrybye.retromcrenewed.common.slots.HeldSlots;
import com.marrybye.retromcrenewed.mixins.early.common.client.GuiContainerCreativeAccessor;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Opens the inventory with the tab of the worn bag, and closes it again. */
public final class BagKey {

    static final KeyBinding KEY = new KeyBinding(
        "key.retromcrenewed.open_bag",
        Keyboard.KEY_B,
        "key.categories.inventory");

    static {
        KeyBindingExt.setContext(KEY.getKeyDescription(), KeyConflictContext.UNIVERSAL);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        boolean isPressed = false;
        while (KEY.isPressed()) isPressed = true;
        if (isPressed && mc.thePlayer != null && mc.currentScreen == null) open(mc);
    }

    private static void open(Minecraft mc) {
        if (HeldSlots.getWorn(mc.thePlayer)
            .isEmpty()) {
            mc.ingameGUI.func_110326_a(StatCollector.translateToLocal("retromcrenewed.inventory.no_bag"), false);
            return;
        }
        if (mc.playerController.isInCreativeMode())
            GuiContainerCreativeAccessor.common$setFirstTab(CreativeTabs.tabInventory.getTabIndex());
        InventoryTabs.openStorageNext();
        mc.displayGuiScreen(new GuiInventory(mc.thePlayer));
    }

    /** In the inventory. @return whether the key has done something */
    public static boolean onKey(GuiContainer gui, int key) {
        if (!KeyBindingExt.matches(KEY, key) || !InventoryTabs.hasTabs(gui)) return false;
        if (InventoryTabs.isStorageOpen(gui)) Minecraft.getMinecraft().thePlayer.closeScreen();
        else InventoryTabs.openStorage();
        return true;
    }
}
