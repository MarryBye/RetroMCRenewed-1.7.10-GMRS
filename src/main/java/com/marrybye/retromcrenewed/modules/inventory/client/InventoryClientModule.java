package com.marrybye.retromcrenewed.modules.inventory.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import com.marrybye.retromcrenewed.common.client.gui.slots.InventoryTabs;
import com.marrybye.retromcrenewed.common.client.gui.slots.RealSlots;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotHints;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadButton;
import com.marrybye.retromcrenewed.common.slots.HeldSlots;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.inventory.InventoryConfig;
import com.marrybye.retromcrenewed.modules.inventory.InventoryModule;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class InventoryClientModule extends InventoryModule {

    private static final String STOW = "retromcrenewed.inventory.stow.key";
    private static final String QUICK = "retromcrenewed.inventory.hint.shift_lmb";

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MinecraftForge.EVENT_BUS.register(this);
        MbUiRegistry.register(OptionGroup.GENERAL, new OptionScreen(InventoryConfig.FILE, UiIcons.LIST));
        SlotHints.add(InventoryClientModule::describeMoves);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onTooltip(ItemTooltipEvent event) {
        if (!InventoryConfig.hints || !(Minecraft.getMinecraft().currentScreen instanceof GuiContainer gui)
            || RealSlots.isCatalogue(gui)) return;
        Slot slot = SlotHints.findSlot(gui);
        // Lists of other mods beside the window have tooltips as well.
        if (slot == null || slot.getStack() != event.itemStack) return;
        for (String line : SlotHints.describe(gui, slot)) event.toolTip.add(EnumChatFormatting.DARK_GRAY + line);
    }

    private static void describeMoves(GuiContainer gui, Slot slot, SlotHints.Lines lines) {
        if (SlotHints.isInItem(slot)) {
            String inventory = StatCollector.translateToLocal("container.inventory");
            lines.mouse(QUICK, inventory);
            lines.gamepad(GamepadButton.WEST, inventory);
            return;
        }
        Slot storage = HeldSlots.findDestination(Minecraft.getMinecraft().thePlayer, slot.getStack());
        String move = StatCollector.translateToLocal("retromcrenewed.inventory.hint.quick");
        if (storage != null) {
            String name = storage.getStack()
                .getDisplayName();
            lines.mouse(STOW, name);
            lines.gamepad(GamepadButton.WEST, name);
        } else lines.gamepad(GamepadButton.WEST, move);
        String open = InventoryTabs.getOpenName(gui);
        if (open != null) lines.mouse(QUICK, open);
        else if (!(gui instanceof GuiInventory) && !InventoryTabs.hasTabs(gui)) lines.mouse(QUICK, move);
    }
}
