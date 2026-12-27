package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.common.client.input.gamepad.FocusTarget;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadConfig;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadState;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadStyle;
import com.marrybye.retromcrenewed.common.client.input.gamepad.IGamepadNavigable;
import com.marrybye.retromcrenewed.common.client.input.gamepad.InputModeManager;

/**
 * Gamepad Settings screen matching the exact layout and style of {@link MouseSettingsScreen} (settings only; gamepad
 * key bindings live inside the unified Key Binds screen).
 */
public final class GamepadSettingsScreen extends OptionListScreen implements IGamepadNavigable {

    private static final int BTN_ENABLED = 10;
    private static final int BTN_STYLE = 11;
    private static final int BTN_SENS = 12;
    private static final int BTN_DEADZONE = 13;
    private static final int BTN_INVERT_Y = 14;
    private static final int BTN_PROMPTS = 15;

    private final GuiScreen parentScreen;
    private GuiButton enabledBtn;
    private GuiButton styleBtn;
    private GuiButton sensBtn;
    private GuiButton deadzoneBtn;
    private GuiButton invertBtn;
    private GuiButton promptsBtn;

    public GamepadSettingsScreen(GuiScreen parent) {
        super(parent, "controls.gamepad.title");
        this.parentScreen = parent;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        super.initGui();
        int left = this.width / 2 - 155;
        int y = HEADER + 6;
        this.enabledBtn = new GuiButton(BTN_ENABLED, left, y, 150, 20, "");
        this.styleBtn = new GuiButton(BTN_STYLE, left + 160, y, 150, 20, "");
        this.sensBtn = new GuiButton(BTN_SENS, left, y + 24, 150, 20, "");
        this.deadzoneBtn = new GuiButton(BTN_DEADZONE, left + 160, y + 24, 150, 20, "");
        this.invertBtn = new GuiButton(BTN_INVERT_Y, left, y + 48, 150, 20, "");
        this.promptsBtn = new GuiButton(BTN_PROMPTS, left + 160, y + 48, 150, 20, "");

        this.buttonList.add(this.enabledBtn);
        this.buttonList.add(this.styleBtn);
        this.buttonList.add(this.sensBtn);
        this.buttonList.add(this.deadzoneBtn);
        this.buttonList.add(this.invertBtn);
        this.buttonList.add(this.promptsBtn);
        refreshLabels();
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        GamepadConfig.save();
    }

    private void refreshLabels() {
        this.enabledBtn.displayString = text("controls.gamepad.enabled") + ": " + onOff(GamepadConfig.enabled);
        String styleName = GamepadConfig.styleOverride == null ? text("controls.gamepad.style.auto")
            : styleDisplayName(GamepadConfig.styleOverride);
        this.styleBtn.displayString = text("controls.gamepad.style") + ": " + styleName;
        this.sensBtn.displayString = text("controls.gamepad.sensitivity") + ": "
            + Math.round(GamepadConfig.cameraSensitivity * 100)
            + "%";
        this.deadzoneBtn.displayString = text("controls.gamepad.deadzone") + ": "
            + Math.round(GamepadConfig.deadzone * 100)
            + "%";
        this.invertBtn.displayString = text("controls.gamepad.invert_y") + ": " + onOff(GamepadConfig.invertY);
        this.promptsBtn.displayString = text("controls.gamepad.prompts") + ": " + onOff(GamepadConfig.showPrompts);
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case BTN_ENABLED:
                GamepadConfig.enabled = !GamepadConfig.enabled;
                break;
            case BTN_STYLE:
                cycleStyle();
                break;
            case BTN_SENS:
                GamepadConfig.cameraSensitivity = GamepadConfig.cameraSensitivity >= 2.0F ? 0.5F
                    : Math.round((GamepadConfig.cameraSensitivity + 0.25F) * 100F) / 100F;
                break;
            case BTN_DEADZONE:
                GamepadConfig.deadzone = GamepadConfig.deadzone >= 0.35F ? 0.10F
                    : Math.round((GamepadConfig.deadzone + 0.04F) * 100F) / 100F;
                break;
            case BTN_INVERT_Y:
                GamepadConfig.invertY = !GamepadConfig.invertY;
                break;
            case BTN_PROMPTS:
                GamepadConfig.showPrompts = !GamepadConfig.showPrompts;
                break;
            default:
                super.actionPerformed(button);
                return;
        }
        GamepadConfig.save();
        refreshLabels();
    }

    private static void cycleStyle() {
        if (GamepadConfig.styleOverride == null) GamepadConfig.styleOverride = GamepadStyle.XBOX;
        else if (GamepadConfig.styleOverride == GamepadStyle.XBOX) {
            GamepadConfig.styleOverride = GamepadStyle.PLAYSTATION;
        } else if (GamepadConfig.styleOverride == GamepadStyle.PLAYSTATION) {
            GamepadConfig.styleOverride = GamepadStyle.STEAM_DECK;
        } else GamepadConfig.styleOverride = null;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        GamepadState state = InputModeManager.state();
        GamepadStyle style = InputModeManager.activeStyle();
        String status = state.connected
            ? EnumChatFormatting.GREEN + text("controls.gamepad.connected")
                + ": "
                + EnumChatFormatting.WHITE
                + state.deviceName
                + EnumChatFormatting.GRAY
                + " ("
                + styleDisplayName(style)
                + ")"
            : EnumChatFormatting.GRAY + text("controls.gamepad.disconnected");
        drawCenteredString(this.fontRendererObj, status, this.width / 2, HEADER + 84, 0xFFFFFF);
    }

    private static String styleDisplayName(GamepadStyle style) {
        switch (style) {
            case PLAYSTATION:
                return "PlayStation";
            case STEAM_DECK:
                return "Steam Deck";
            case XBOX:
            default:
                return "Xbox";
        }
    }

    private static String onOff(boolean value) {
        return StatCollector.translateToLocal(value ? "options.on" : "options.off");
    }

    private static String text(String key) {
        return ScreenAddon.text(key);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<FocusTarget> gamepadFocusTargets() {
        List<FocusTarget> out = new ArrayList<>();
        for (Object obj : this.buttonList) {
            if (obj instanceof GuiButton b && b.visible && b.enabled) {
                out.add(
                    new FocusTarget(
                        "gpbtn:" + b.id,
                        b.xPosition,
                        b.yPosition,
                        b.width,
                        b.height,
                        () -> actionPerformed(b)));
            }
        }
        return out;
    }

    @Override
    public boolean gamepadBack() {
        this.mc.displayGuiScreen(this.parentScreen);
        return true;
    }
}
