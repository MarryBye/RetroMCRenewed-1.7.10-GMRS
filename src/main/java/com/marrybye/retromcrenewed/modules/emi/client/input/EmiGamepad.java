package com.marrybye.retromcrenewed.modules.emi.client.input;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;

import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.widget.ClickableWidget;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.common.client.input.gamepad.FocusTarget;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadAction;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadGuiNavigator;
import com.marrybye.retromcrenewed.common.client.input.gamepad.IGamepadArea;
import com.marrybye.retromcrenewed.modules.emi.client.screen.EmiScreenManager;

/** Lets a gamepad reach the lists of items beside windows, and look up what lies in a slot. */
public final class EmiGamepad implements IGamepadArea {

    private static final int ENTRY = 18;

    private EmiGamepad() {}

    public static void register() {
        GamepadGuiNavigator.addArea(new EmiGamepad());
        GamepadGuiNavigator.setSlotAction(GamepadAction.RECIPES, (gui, slot) -> show(slot, EmiApi::displayRecipes));
        GamepadGuiNavigator.setSlotAction(GamepadAction.USES, (gui, slot) -> show(slot, EmiApi::displayUses));
    }

    private static void show(Slot slot, Consumer<EmiIngredient> page) {
        if (slot.getHasStack()) page.accept(EmiStack.of(slot.getStack()));
    }

    @Override
    public void addTargets(GuiContainer gui, List<FocusTarget> targets) {
        addSidebars(targets);
    }

    /** The items that are shown beside the current screen, with their buttons. */
    public static void addSidebars(List<FocusTarget> targets) {
        add("emi:search", EmiScreenManager.search, targets);
        add("emi:settings", EmiScreenManager.emi, targets);
        add("emi:tree", EmiScreenManager.tree, targets);
        if (EmiScreenManager.isDisabled()) return;
        for (EmiScreenManager.SidebarPanel panel : new ArrayList<>(EmiScreenManager.getPanels())) {
            if (!panel.isVisible()) continue;
            String side = "emi:" + panel.side + ":";
            add(side + "left", panel.pageLeft, targets);
            add(side + "right", panel.pageRight, targets);
            add(side + "cycle", panel.cycle, targets);
            List<EmiScreenManager.ScreenSpace> spaces = panel.getSpaces();
            for (int i = 0; i < spaces.size(); i++) {
                EmiScreenManager.ScreenSpace space = spaces.get(i);
                if (space.pageSize <= 0) continue;
                // Only the first list of a side has pages.
                int shown = space.getPage(space == panel.space ? panel.page : 0)
                    .size();
                for (int item = 0; item < shown; item++) targets.add(
                    new FocusTarget(side + i + ":" + item, space.getRawX(item), space.getRawY(item), ENTRY, ENTRY));
            }
        }
    }

    public static void add(String id, ClickableWidget widget, List<FocusTarget> targets) {
        if (widget.visible && widget.active)
            targets.add(new FocusTarget(id, widget.x, widget.y, widget.getWidth(), widget.getHeight()));
    }

    @Override
    public boolean press(GuiContainer gui, int x, int y, int button) {
        return EmiScreenManager.mouseClicked(x, y, button);
    }

    @Override
    public void release(GuiContainer gui, int x, int y, int button) {
        EmiScreenManager.mouseReleased(x, y, button);
    }
}
