package com.marrybye.retromcrenewed.modules.emisupport.client;

import java.awt.Rectangle;
import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.inventory.Slot;

import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.widget.Bounds;
import com.marrybye.retromcrenewed.common.client.gui.DrawnAreas;
import com.marrybye.retromcrenewed.common.client.gui.slots.InventoryTabs;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotPanels;
import com.marrybye.retromcrenewed.mixins.early.common.client.GuiScreenAccessor;
import com.marrybye.retromcrenewed.mixins.early.emi.client.GuiContainerAccessor;
import com.marrybye.retromcrenewed.modules.hud.client.HudConfig;
import com.marrybye.retromcrenewed.modules.hud.client.InventoryEffects;

/**
 * Everything that sticks out of the window of a screen, so that EMI makes room for it, and only as long as it is there:
 * slots, buttons and pictures of any screen, also of other mods, open bags and the effects beside the inventory.
 */
final class AreaSupport {

    private static final int SLOT = 18;
    /** A frame is around slots that stand beside the window. */
    private static final int FRAME = 4;
    /** Vanilla draws its effects in this column. */
    private static final int EFFECTS_WIDTH = 124;
    private static final int EFFECT_HEIGHT = 33;
    private static final int EFFECTS_HEIGHT = 165;

    private AreaSupport() {}

    static void register(EmiRegistry registry) {
        registry.addGenericExclusionArea((screen, areas) -> {
            if (!(screen instanceof GuiContainer gui)) return;
            GuiContainerAccessor window = (GuiContainerAccessor) gui;
            Rectangle inside = new Rectangle(
                window.getGuiLeft(),
                window.getGuiTop(),
                window.getXSize(),
                window.getYSize());
            Consumer<Rectangle> outside = area -> {
                if (!inside.contains(area) && area.intersects(new Rectangle(0, 0, screen.width, screen.height)))
                    areas.accept(new Bounds(area.x, area.y, area.width, area.height));
            };
            addSlots(gui, inside, outside);
            addButtons(gui, outside);
            SlotPanels.getWindows(gui)
                .forEach(outside);
            for (InventoryTabs.Button button : InventoryTabs.getButtons(gui)) outside
                .accept(new Rectangle(inside.x + button.x, inside.y + button.y, button.width, InventoryTabs.BUTTON));
            DrawnAreas.get(gui)
                .forEach(outside);
            if (gui instanceof InventoryEffectRenderer) addEffects(inside, outside);
        });
    }

    private static void addSlots(GuiContainer gui, Rectangle window, Consumer<Rectangle> outside) {
        for (Object entry : gui.inventorySlots.inventorySlots) {
            Slot slot = (Slot) entry;
            Rectangle area = new Rectangle(
                window.x + slot.xDisplayPosition - 1,
                window.y + slot.yDisplayPosition - 1,
                SLOT,
                SLOT);
            if (!slot.func_111238_b() || window.contains(area)) continue;
            area.grow(FRAME, FRAME);
            outside.accept(area);
        }
    }

    private static void addButtons(GuiScreen screen, Consumer<Rectangle> outside) {
        for (GuiButton button : ((GuiScreenAccessor) screen).retromc$getButtons()) {
            if (button.visible)
                outside.accept(new Rectangle(button.xPosition, button.yPosition, button.width, button.height));
        }
    }

    private static void addEffects(Rectangle window, Consumer<Rectangle> outside) {
        if (HudConfig.compactInventoryEffects) {
            Rectangle area = InventoryEffects.getArea(window.x, window.y);
            if (area != null) outside.accept(area);
            return;
        }
        int count = Minecraft.getMinecraft().thePlayer.getActivePotionEffects()
            .size();
        if (count > 0) outside.accept(
            new Rectangle(
                window.x - EFFECTS_WIDTH,
                window.y,
                EFFECTS_WIDTH,
                Math.min(EFFECTS_HEIGHT, count * EFFECT_HEIGHT)));
    }
}
