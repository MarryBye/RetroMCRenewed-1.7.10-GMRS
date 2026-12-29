package com.marrybye.retromcrenewed.modules.inventory.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.inventory.Slot;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.common.client.gui.slots.InventoryTabs;
import com.marrybye.retromcrenewed.common.client.gui.slots.RealSlots;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotDrop;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotHints;
import com.marrybye.retromcrenewed.common.client.gui.slots.StowKey;
import com.marrybye.retromcrenewed.common.client.gui.tooltip.ControlHints;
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
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class InventoryClientModule extends InventoryModule {

    /** The middle button of the mouse. */
    static final KeyBinding SORT = new KeyBinding("key.retromcrenewed.sort", -98, "key.categories.inventory");

    public static boolean isSortKey(int key) {
        return KeyBindingExt.matches(SORT, key);
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        InventoryTabs.setInAllScreens(() -> InventoryConfig.bagsInAllScreens);
        MbUiRegistry.register(OptionGroup.GENERAL, new OptionScreen(InventoryConfig.FILE, UiIcons.LIST));
        KeyBindingExt.setContext(SORT.getKeyDescription(), KeyConflictContext.GUI);
        ClientRegistry.registerKeyBinding(SORT);
        ClientRegistry.registerKeyBinding(StowKey.KEY);
        ClientRegistry.registerKeyBinding(BagKey.KEY);
        FMLCommonHandler.instance()
            .bus()
            .register(new BagKey());
        GamepadGuiNavigator.setSlotAction(GamepadAction.SORT, InventoryMouse::sort);
        SlotHints.add(InventoryClientModule::describeMoves);
        SlotHints.add((gui, slot, hints) -> SlotDrop.describe(slot, hints));
    }

    private static void describeMoves(GuiContainer gui, Slot slot, ControlHints hints) {
        if (RealSlots.isCatalogue(gui)) {
            if (slot.getStack()
                .getMaxStackSize() > 1)
                hints.shiftClick(StatCollector.translateToLocal("retromcrenewed.inventory.hint.stack"));
            return;
        }
        if (SlotHints.isInItem(slot)) {
            String inventory = StatCollector.translateToLocal("container.inventory");
            String hotbar = StatCollector.translateToLocal("retromcrenewed.inventory.hint.hotbar");
            hints.click(StowKey.KEY, inventory);
            hints.shiftClick(hotbar);
            hints.gamepad(GamepadAction.QUICK_MOVE, inventory);
            hints.gamepad(GamepadAction.MOVE_PAST_BAGS, hotbar);
            return;
        }
        Slot storage = HeldSlots.findDestination(Minecraft.getMinecraft().thePlayer, slot.getStack());
        String move = StatCollector.translateToLocal("retromcrenewed.inventory.hint.quick");
        if (storage != null) {
            String name = storage.getStack()
                .getDisplayName();
            hints.click(StowKey.KEY, name);
            hints.gamepad(GamepadAction.QUICK_MOVE, name);
        } else hints.gamepad(GamepadAction.QUICK_MOVE, move);
        String open = InventoryTabs.getOpenName(gui);
        if (open != null) hints.shiftClick(open);
        else if (!(gui instanceof GuiInventory) && !InventoryTabs.hasTabs(gui)) hints.shiftClick(move);
        if (InventoryMouse.canSort(gui, slot)) {
            String sort = StatCollector.translateToLocal("retromcrenewed.inventory.hint.sort");
            // There the middle button copies the item.
            if (!Minecraft.getMinecraft().thePlayer.capabilities.isCreativeMode || SORT.getKeyCode() != -98)
                hints.key(SORT, sort);
            hints.gamepad(GamepadAction.SORT, sort);
        }
        if (storage != null) hints.gamepad(GamepadAction.MOVE_PAST_BAGS, move);
    }
}
