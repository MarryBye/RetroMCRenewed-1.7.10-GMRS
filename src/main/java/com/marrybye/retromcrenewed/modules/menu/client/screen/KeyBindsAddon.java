package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiKeyBindingList;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.EnumChatFormatting;

import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadAction;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadConfig;
import com.marrybye.retromcrenewed.common.client.input.gamepad.InputModeManager;
import com.marrybye.retromcrenewed.mixins.early.menu.client.GuiControlsAccessor;

/**
 * KeyBindsScreen of 26.4 with Controlling-style search (by name, {@code ^category} or {@code @key}), Conflicts/Unbound
 * filter toggles, conflict hover tooltips, and a unified Keyboard / Gamepad device toggle sharing the exact same
 * vanilla layout.
 */
public final class KeyBindsAddon extends ScreenAddon {

    private static final int DONE = 200;
    private static final int RESET_ALL = 201;
    private static final int DEVICE = 9200;
    private static final int CONFLICTS = 9201;
    private static final int UNBOUND = 9202;
    private static final int HEADER = 56;

    private final GuiControls controls;
    private final GuiKeyBindingList list;
    private final GamepadBindList gamepadList;
    private final SearchField search;
    private final GuiButton deviceBtn;
    private final GuiButton conflictsBtn;
    private final GuiButton unboundBtn;
    private KeyBindFilter.Mode mode;
    private boolean gamepadMode;

    KeyBindsAddon(GuiControls screen, List<GuiButton> buttons, ScreenAddon old) {
        super(screen, buttons);
        this.controls = screen;
        String initial = old instanceof KeyBindsAddon prev ? prev.search.getText() : "";
        this.mode = old instanceof KeyBindsAddon prev ? prev.mode : KeyBindFilter.Mode.ALL;
        this.gamepadMode = old instanceof KeyBindsAddon prev ? prev.gamepadMode : InputModeManager.isGamepadMode();

        for (GameSettings.Options option : MouseSettingsScreen.OPTIONS) hide(option.returnEnumOrdinal());
        place(RESET_ALL, this.center - 154, this.height - 26, 150, null);
        place(DONE, this.center + 4, this.height - 26, 150, null);

        GuiControlsAccessor accessor = (GuiControlsAccessor) screen;
        accessor.menu$setTitle(text("controls.keybinds.title"));
        this.list = accessor.menu$getList();
        this.list.func_148122_a(this.width, this.height, HEADER, this.height - 33);
        this.gamepadList = new GamepadBindList(this.width, this.height, HEADER, this.height - 33);

        int barLeft = this.center - KeyRows.WIDTH / 2;
        int barY = 28;
        int deviceW = 70;
        int conflictsW = 62;
        int unboundW = 50;
        int searchW = KeyRows.WIDTH - deviceW - conflictsW - unboundW - 12;
        this.search = new SearchField(barLeft, barY, searchW, 20, text("controls.search"), initial, this::refresh);
        this.deviceBtn = new GuiButton(DEVICE, barLeft + searchW + 4, barY, deviceW, 20, "");
        this.conflictsBtn = new GuiButton(CONFLICTS, barLeft + searchW + deviceW + 8, barY, conflictsW, 20, "");
        this.unboundBtn = new GuiButton(UNBOUND, barLeft + searchW + deviceW + conflictsW + 12, barY, unboundW, 20, "");
        buttons.add(this.deviceBtn);
        buttons.add(this.conflictsBtn);
        buttons.add(this.unboundBtn);
        updateFilterLabels();
        refresh();
    }

    /** Switches between Keyboard and Gamepad bindings programmatically (used by tests and toggle button). */
    public void setGamepadMode(boolean gamepad) {
        if (this.gamepadMode == gamepad) return;
        this.gamepadMode = gamepad;
        this.controls.buttonId = null;
        this.gamepadList.cancelRebind();
        updateFilterLabels();
        refresh();
    }

    public boolean isGamepadMode() {
        return this.gamepadMode;
    }

    private void updateFilterLabels() {
        this.deviceBtn.displayString = text(this.gamepadMode ? "controls.device.gamepad" : "controls.device.keyboard");
        this.conflictsBtn.displayString = (this.mode == KeyBindFilter.Mode.CONFLICTS ? EnumChatFormatting.YELLOW : "")
            + text("controls.conflicts");
        this.unboundBtn.displayString = (this.mode == KeyBindFilter.Mode.UNBOUND ? EnumChatFormatting.YELLOW : "")
            + text("controls.unbound");
    }

    private void refresh() {
        if (this.gamepadMode) {
            this.gamepadList.applyFilter(this.search.getText(), this.mode);
        } else if (this.list instanceof IFilterableKeyList filterable) {
            filterable.menu$applyFilter(this.search.getText(), this.mode);
        }
    }

    @Override
    public boolean draw(int mouseX, int mouseY) {
        KeyRows.beginFrame();
        if (!this.gamepadMode) return false;

        this.gamepadList.beginFrame();
        this.screen.drawDefaultBackground();
        this.gamepadList.drawScreen(mouseX, mouseY, 0.0F);
        drawTitle(text("controls.keybinds.title"), 10);
        GuiButton resetAll = button(RESET_ALL);
        if (resetAll != null) resetAll.enabled = hasModifiedGamepadBinding();
        drawButtons(mouseX, mouseY);
        this.search.draw();
        String tooltip = this.gamepadList.hoveredConflict();
        if (tooltip != null && mouseY >= HEADER && mouseY < this.height - 33) {
            Tooltips.draw(this.screen, tooltip, mouseX, mouseY);
        }
        return true;
    }

    private static boolean hasModifiedGamepadBinding() {
        for (GamepadAction action : GamepadAction.values()) {
            if (!GamepadConfig.binding(action)
                .equals(action.defaultBinding())) return true;
        }
        return false;
    }

    @Override
    public void drawAfter(int mouseX, int mouseY) {
        if (this.gamepadMode) return;
        this.search.draw();
        String tooltip = KeyRows.hoveredConflict();
        if (tooltip != null && mouseY >= HEADER && mouseY < this.height - 33) {
            Tooltips.draw(this.screen, tooltip, mouseX, mouseY);
        }
    }

    @Override
    public boolean click(int mouseX, int mouseY, int button) {
        if (this.controls.buttonId != null) return false;
        this.search.mouseClicked(mouseX, mouseY, button);
        if (this.search.isFocused() && mouseY < HEADER) return true;
        if (this.gamepadMode && mouseY >= HEADER && mouseY < this.height - 33) {
            return this.gamepadList.func_148179_a(mouseX, mouseY, button);
        }
        return false;
    }

    @Override
    public boolean type(char character, int key) {
        if (this.controls.buttonId != null) return false;
        if (this.gamepadMode && this.gamepadList.handleKey(key)) return true;
        return this.search.isFocused() && this.search.type(character, key);
    }

    @Override
    public boolean press(GuiButton button) {
        if (button.id == DEVICE) {
            setGamepadMode(!this.gamepadMode);
            return true;
        }
        if (button.id == CONFLICTS) {
            this.mode = this.mode == KeyBindFilter.Mode.CONFLICTS ? KeyBindFilter.Mode.ALL
                : KeyBindFilter.Mode.CONFLICTS;
            updateFilterLabels();
            refresh();
            return true;
        }
        if (button.id == UNBOUND) {
            this.mode = this.mode == KeyBindFilter.Mode.UNBOUND ? KeyBindFilter.Mode.ALL : KeyBindFilter.Mode.UNBOUND;
            updateFilterLabels();
            refresh();
            return true;
        }
        if (button.id == RESET_ALL && this.gamepadMode) {
            GamepadConfig.resetBindingsToDefault();
            GamepadConfig.save();
            this.gamepadList.cancelRebind();
            refresh();
            return true;
        }
        return false;
    }

    @Override
    public void tick() {
        this.search.updateCursorCounter();
        if (this.gamepadMode) {
            this.gamepadList.tickRebind();
        }
    }

    /** While a key is chosen, Esc removes it; if search is focused and non-empty, Esc clears search first. */
    @Override
    public int backButton() {
        if (this.controls.buttonId != null) return -1;
        if (this.gamepadMode && this.gamepadList.rebinding() != null) {
            this.gamepadList.cancelRebind();
            return -1;
        }
        if (this.search.isFocused() && !this.search.getText()
            .isEmpty()) {
            this.search.setText("");
            refresh();
            return -1;
        }
        return DONE;
    }
}
