package com.marrybye.retromcrenewed.modules.inventory.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import com.marrybye.retromcrenewed.common.client.gui.slots.InventoryTabs;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadButton;
import com.marrybye.retromcrenewed.common.client.input.gamepad.InputModeManager;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.inventory.InventoryConfig;
import com.marrybye.retromcrenewed.modules.inventory.InventoryModule;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class InventoryClientModule extends InventoryModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MinecraftForge.EVENT_BUS.register(this);
        MbUiRegistry.register(new OptionScreen(InventoryConfig.FILE, UiIcons.LIST));
    }

    /**
     * Appends compact, low-contrast dark-gray control hint lines (one action per line, keeping tooltip width narrow)
     * at the bottom of item tooltips across container GUIs. Skips Creative item catalog tabs where inventory/bag
     * transfers do not apply.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onTooltip(ItemTooltipEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || !(mc.currentScreen instanceof GuiContainer gui) || event.itemStack == null) return;
        if (gui instanceof GuiContainerCreative creative
            && creative.func_147056_g() != CreativeTabs.tabInventory.getTabIndex()) {
            return;
        }

        List<String> lines = new ArrayList<>(3);
        boolean gamepad = InputModeManager.isGamepadMode();

        // 1. Smart Stow hint (works in player inventory AND external chests/shulkers/containers)
        if (!InventoryTabs.isAccessoryActive(gui)) {
            String dest = InventoryTabs.smartStowDestinationLabel(gui, event.itemStack);
            if (dest != null && !dest.isEmpty()) {
                String key = gamepad ? InputModeManager.activeStyle()
                    .label(GamepadButton.WEST) : StatCollector.translateToLocal("retromcrenewed.inventory.stow.key");
                lines.add(key + " → " + dest);
            }
        } else {
            String quickKey = StatCollector.translateToLocal("retromcrenewed.inventory.hint.shift_lmb");
            lines.add(quickKey + " → " + StatCollector.translateToLocal("container.inventory"));
        }

        // 2. Quick-move hint for external containers (chests, furnaces, shulkers)
        if (!(gui instanceof GuiInventory) && !InventoryTabs.hasTabs(gui)) {
            lines.add(
                StatCollector.translateToLocal("retromcrenewed.inventory.hint.shift_lmb") + " → "
                    + StatCollector.translateToLocal("retromcrenewed.inventory.hint.quick"));
        }

        // 3. Offhand F-swap hint
        lines.add("F → " + StatCollector.translateToLocal("retromcrenewed.inventory.hint.offhand"));

        for (String line : lines) {
            event.toolTip.add(EnumChatFormatting.DARK_GRAY + line);
        }
    }
}
