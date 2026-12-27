package com.marrybye.retromcrenewed.modules.inventory.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.inventory.Slot;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import com.marrybye.retromcrenewed.common.client.gui.slots.InventoryTabs;
import com.marrybye.retromcrenewed.common.client.gui.slots.RealSlots;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotHints;
import com.marrybye.retromcrenewed.common.client.gui.slots.StowKey;
import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;
import com.marrybye.retromcrenewed.common.client.input.KeyConflictContext;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadAction;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadGuiNavigator;
import com.marrybye.retromcrenewed.common.slots.HeldSlots;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.inventory.InventoryConfig;
import com.marrybye.retromcrenewed.modules.inventory.InventoryModule;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class InventoryClientModule extends InventoryModule {

    /** The middle button of the mouse. */
    static final KeyBinding SORT = new KeyBinding("key.retromcrenewed.sort", -98, "key.categories.inventory");

    public static boolean isSortKey(int key) {
        return KeyBindingExt.matches(SORT, key);
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MinecraftForge.EVENT_BUS.register(this);
        MbUiRegistry.register(OptionGroup.GENERAL, new OptionScreen(InventoryConfig.FILE, UiIcons.LIST));
        KeyBindingExt.setContext(SORT.getKeyDescription(), KeyConflictContext.GUI);
        ClientRegistry.registerKeyBinding(SORT);
        ClientRegistry.registerKeyBinding(StowKey.KEY);
        GamepadGuiNavigator.setSlotAction(GamepadAction.SORT, InventoryMouse::sort);
        SlotHints.add(InventoryClientModule::describeMoves);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onTooltip(ItemTooltipEvent event) {
        if (!InventoryConfig.hints || !(Minecraft.getMinecraft().currentScreen instanceof GuiContainer gui)
            || RealSlots.isCatalogue(gui)) return;
        Slot slot = SlotHints.findSlot(gui);
        // Lists of other mods beside the window have tooltips as well.
        if (slot == null || !SlotHints.shows(slot, event.itemStack)) return;
        for (String line : SlotHints.describe(gui, slot)) event.toolTip.add(EnumChatFormatting.DARK_GRAY + line);
    }

    private static void describeMoves(GuiContainer gui, Slot slot, SlotHints.Lines lines) {
        if (SlotHints.isInItem(slot)) {
            String inventory = StatCollector.translateToLocal("container.inventory");
            String hotbar = StatCollector.translateToLocal("retromcrenewed.inventory.hint.hotbar");
            lines.click(StowKey.KEY, inventory);
            lines.shiftClick(hotbar);
            lines.gamepad(GamepadAction.QUICK_MOVE, inventory);
            lines.gamepad(GamepadAction.MOVE_PAST_BAGS, hotbar);
            return;
        }
        Slot storage = HeldSlots.findDestination(Minecraft.getMinecraft().thePlayer, slot.getStack());
        String move = StatCollector.translateToLocal("retromcrenewed.inventory.hint.quick");
        if (storage != null) {
            String name = storage.getStack()
                .getDisplayName();
            lines.click(StowKey.KEY, name);
            lines.gamepad(GamepadAction.QUICK_MOVE, name);
        } else lines.gamepad(GamepadAction.QUICK_MOVE, move);
        String open = InventoryTabs.getOpenName(gui);
        if (open != null) lines.shiftClick(open);
        else if (!(gui instanceof GuiInventory) && !InventoryTabs.hasTabs(gui)) lines.shiftClick(move);
        if (InventoryMouse.canSort(gui, slot)) {
            String sort = StatCollector.translateToLocal("retromcrenewed.inventory.hint.sort");
            // There the middle button copies the item.
            if (!Minecraft.getMinecraft().thePlayer.capabilities.isCreativeMode || SORT.getKeyCode() != -98)
                lines.key(SORT, sort);
            lines.gamepad(GamepadAction.SORT, sort);
        }
        if (storage != null) lines.gamepad(GamepadAction.MOVE_PAST_BAGS, move);
    }
}
