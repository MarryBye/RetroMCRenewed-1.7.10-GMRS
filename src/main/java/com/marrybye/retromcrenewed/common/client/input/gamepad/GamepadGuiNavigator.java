package com.marrybye.retromcrenewed.common.client.input.gamepad;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import com.marrybye.retromcrenewed.common.client.gui.slots.InventoryTabs;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotPanels;
import com.marrybye.retromcrenewed.mixins.early.common.client.GuiScreenAccessor;

/**
 * Universal gamepad menu & container navigator. Supports:
 * <ul>
 * <li>Any {@link IGamepadNavigable} screen (including {@code MbConfigScreen} and {@code GamepadSettingsScreen})</li>
 * <li>Any {@link GuiContainer} (all visible slots + {@link InventoryTabs} tabs &amp; active accessory slots)</li>
 * <li>Any standard {@link GuiScreen} (all visible enabled {@link GuiButton}s)</li>
 * </ul>
 */
public final class GamepadGuiNavigator {

    private static final int NAV_REPEAT_INITIAL_TICKS = 10;
    private static final int NAV_REPEAT_TICKS = 4;

    private static GuiScreen lastScreen;
    private static FocusTarget currentFocus;
    private static int navHoldTicks;
    private static int lastNavDx;
    private static int lastNavDy;

    private GamepadGuiNavigator() {}

    public static FocusTarget currentFocus() {
        return currentFocus;
    }

    public static void reset() {
        lastScreen = null;
        currentFocus = null;
        navHoldTicks = 0;
        lastNavDx = 0;
        lastNavDy = 0;
    }

    /** Discovers all reachable {@link FocusTarget}s on {@code screen}. */
    @SuppressWarnings("unchecked")
    public static List<FocusTarget> collectTargets(GuiScreen screen) {
        List<FocusTarget> targets = new ArrayList<>();
        if (screen == null) return targets;
        if (screen instanceof IGamepadNavigable nav) {
            List<FocusTarget> custom = nav.gamepadFocusTargets();
            if (custom != null && !custom.isEmpty()) return custom;
        }
        if (screen instanceof GuiScreenAccessor accessor) {
            List<GuiButton> buttons = accessor.retromc$getButtons();
            if (buttons != null) {
                for (int i = 0; i < buttons.size(); i++) {
                    GuiButton btn = buttons.get(i);
                    if (btn != null && btn.visible && btn.enabled) {
                        targets.add(
                            new FocusTarget(
                                "btn:" + btn.id + ":" + i,
                                btn.xPosition,
                                btn.yPosition,
                                btn.width,
                                btn.height,
                                null));
                    }
                }
            }
        }
        if (screen instanceof GuiContainer container && screen instanceof SlotPanels.Screen panelScreen) {
            int guiLeft = panelScreen.common$getLeft();
            int guiTop = panelScreen.common$getTop();
            if (container.inventorySlots != null && container.inventorySlots.inventorySlots != null) {
                List<Slot> slots = (List<Slot>) container.inventorySlots.inventorySlots;
                for (Slot slot : slots) {
                    if (slot == null || InventoryTabs.hides(container, slot)) continue;
                    targets.add(
                        new FocusTarget(
                            "slot:" + slot.slotNumber,
                            guiLeft + slot.xDisplayPosition,
                            guiTop + slot.yDisplayPosition,
                            16,
                            16,
                            null));
                }
            }
            if (InventoryTabs.hasTabs(container)) {
                for (int[] b : InventoryTabs.visibleEnabledButtonBounds(container)) {
                    final int tabIdx = b[4];
                    targets.add(
                        new FocusTarget(
                            "invtab:" + tabIdx,
                            guiLeft + b[0],
                            guiTop + b[1],
                            b[2],
                            b[3],
                            () -> InventoryTabs.selectTab(tabIdx)));
                }
            }
            if (InventoryTabs.isAccessoryActive(container)) {
                int[][] positions = InventoryTabs.activeSlotPositions(container);
                for (int i = 0; i < positions.length; i++) {
                    targets.add(
                        new FocusTarget(
                            "acctab:" + i,
                            guiLeft + positions[i][0],
                            guiTop + positions[i][1],
                            16,
                            16,
                            null));
                }
            }
        }
        return targets;
    }

    /** Updates focus navigation & executes button presses for the active {@link GuiScreen}. */
    public static void tick(Minecraft mc, GamepadState state) {
        GuiScreen screen = mc.currentScreen;
        if (screen == null) {
            reset();
            return;
        }
        if (screen != lastScreen) {
            lastScreen = screen;
            currentFocus = null;
            navHoldTicks = 0;
        }

        List<FocusTarget> targets = collectTargets(screen);
        reconcileFocus(targets);

        // Directional D-Pad or Left Stick navigation
        int dx = 0;
        int dy = 0;
        if (state.isDown(GamepadButton.DPAD_LEFT) || state.leftX < -0.55F) dx = -1;
        else if (state.isDown(GamepadButton.DPAD_RIGHT) || state.leftX > 0.55F) dx = 1;
        if (state.isDown(GamepadButton.DPAD_UP) || state.leftY < -0.55F) dy = -1;
        else if (state.isDown(GamepadButton.DPAD_DOWN) || state.leftY > 0.55F) dy = 1;

        if (dx != 0 || dy != 0) {
            boolean shouldStep = (dx != lastNavDx || dy != lastNavDy) || navHoldTicks == 0
                || (navHoldTicks >= NAV_REPEAT_INITIAL_TICKS
                    && (navHoldTicks - NAV_REPEAT_INITIAL_TICKS) % NAV_REPEAT_TICKS == 0);
            if (shouldStep && !targets.isEmpty()) {
                FocusTarget next = FocusTarget.findNext(currentFocus, dx, dy, targets);
                if (next != null) {
                    currentFocus = next;
                    warpCursorTo(mc, screen, next);
                }
            }
            navHoldTicks++;
        } else {
            navHoldTicks = 0;
        }
        lastNavDx = dx;
        lastNavDy = dy;

        // Right stick scrolling for navigable screens and multi-row satchels
        if (Math.abs(state.rightY) > 0.4F) {
            if (screen instanceof IGamepadNavigable nav) {
                nav.gamepadScroll(state.rightY < 0 ? 120 : -120);
            } else if (screen instanceof GuiContainer c && InventoryTabs.isAccessoryActive(c)) {
                InventoryTabs.scrollRows(c, state.rightY < 0 ? 1 : -1);
            }
        }

        // LB / RB: switch InventoryTabs or custom screen sections (e.g. MbConfigScreen panels)
        if (state.justPressed(GamepadButton.LB)) {
            if (screen instanceof GuiContainer c && InventoryTabs.hasTabs(c)) {
                InventoryTabs.selectPrevious();
                currentFocus = null;
            } else if (screen instanceof IGamepadNavigable nav) {
                if (nav.gamepadSwitchSection(-1)) currentFocus = null;
            }
        } else if (state.justPressed(GamepadButton.RB)) {
            if (screen instanceof GuiContainer c && InventoryTabs.hasTabs(c)) {
                InventoryTabs.selectNext();
                currentFocus = null;
            } else if (screen instanceof IGamepadNavigable nav) {
                if (nav.gamepadSwitchSection(1)) currentFocus = null;
            }
        }

        // A / Cross: Confirm / Left-click focused target
        if (state.justPressed(GamepadButton.SOUTH)) {
            activateFocus(mc, screen, 0);
        }
        // Y / Triangle: Right-click (split stack) in containers
        if (state.justPressed(GamepadButton.NORTH) && screen instanceof GuiContainer) {
            activateFocus(mc, screen, 1);
        }
        // X / Square: Smart Stow focused player slot into highest-priority worn storage trinket
        if (state.justPressed(GamepadButton.WEST) && screen instanceof GuiContainer container
            && currentFocus != null
            && currentFocus.id.startsWith("slot:")) {
            try {
                int slotNum = Integer.parseInt(currentFocus.id.substring(5));
                if (slotNum >= 0 && slotNum < container.inventorySlots.inventorySlots.size()) {
                    InventoryTabs.smartStowFrom(container, container.inventorySlots.getSlot(slotNum));
                }
            } catch (NumberFormatException ignored) {
                // Non-numeric slot id.
            }
        }
        // B / Circle: Back / Close screen
        if (state.justPressed(GamepadButton.EAST)) {
            if (!(screen instanceof IGamepadNavigable nav && nav.gamepadBack())) {
                sendKey(screen, '\0', Keyboard.KEY_ESCAPE);
            }
        }
    }

    /** Renders the focus ring and context prompt bar on top of the active {@link GuiScreen}. */
    public static void drawOverlay(GuiScreen screen) {
        if (screen == null || !InputModeManager.isGamepadMode()) return;
        GamepadStyle style = InputModeManager.activeStyle();
        if (currentFocus != null) {
            GamepadPrompts.drawFocusRing(currentFocus, style);
        }
        if (screen instanceof GuiContainer c && InventoryTabs.hasTabs(c)) {
            GamepadPrompts.drawBar(
                screen.width,
                screen.height,
                style,
                new GamepadButton[] { GamepadButton.SOUTH, GamepadButton.NORTH, GamepadButton.LB, GamepadButton.RB,
                    GamepadButton.EAST },
                new String[] { tr("retromcrenewed.gamepad.prompt.select"), tr("retromcrenewed.gamepad.prompt.split"),
                    tr("retromcrenewed.gamepad.prompt.prev_tab"), tr("retromcrenewed.gamepad.prompt.next_tab"),
                    tr("retromcrenewed.gamepad.prompt.back") });
        } else if (screen instanceof IGamepadNavigable) {
            GamepadPrompts.drawBar(
                screen.width,
                screen.height,
                style,
                new GamepadButton[] { GamepadButton.SOUTH, GamepadButton.RB, GamepadButton.EAST },
                new String[] { tr("retromcrenewed.gamepad.prompt.select"),
                    tr("retromcrenewed.gamepad.prompt.switch_panel"), tr("retromcrenewed.gamepad.prompt.back") });
        } else {
            GamepadPrompts.drawBar(
                screen.width,
                screen.height,
                style,
                new GamepadButton[] { GamepadButton.SOUTH, GamepadButton.EAST },
                new String[] { tr("retromcrenewed.gamepad.prompt.select"), tr("retromcrenewed.gamepad.prompt.back") });
        }
    }

    private static void reconcileFocus(List<FocusTarget> targets) {
        if (targets.isEmpty()) {
            currentFocus = null;
            return;
        }
        if (currentFocus != null) {
            for (FocusTarget t : targets) {
                if (t.id.equals(currentFocus.id)) {
                    currentFocus = t;
                    return;
                }
            }
        }
        currentFocus = targets.get(0);
    }

    private static void activateFocus(Minecraft mc, GuiScreen screen, int mouseButton) {
        if (currentFocus == null) return;
        if (mouseButton == 0 && currentFocus.onActivate != null) {
            currentFocus.onActivate.run();
            return;
        }
        warpCursorTo(mc, screen, currentFocus);
        sendClick(screen, currentFocus.centerX(), currentFocus.centerY(), mouseButton);
    }

    private static void warpCursorTo(Minecraft mc, GuiScreen screen, FocusTarget target) {
        if (mc == null || screen == null || target == null || screen.width <= 0 || screen.height <= 0) return;
        try {
            if (!Mouse.isCreated()) return;
            int rawX = target.centerX() * mc.displayWidth / screen.width;
            int rawY = mc.displayHeight - target.centerY() * mc.displayHeight / screen.height - 1;
            Mouse.setCursorPosition(rawX, rawY);
            // Keep InputModeManager from interpreting our own cursor warp as physical mouse movement.
            InputModeManager.onMousePosition(rawX, rawY);
        } catch (Throwable ignored) {
            // Headless or test environment.
        }
    }

    private static void sendClick(GuiScreen screen, int x, int y, int button) {
        try {
            java.lang.reflect.Method m = findMethod(
                screen.getClass(),
                "mouseClicked",
                "func_73864_a",
                int.class,
                int.class,
                int.class);
            if (m != null) {
                m.setAccessible(true);
                m.invoke(screen, x, y, button);
            }
        } catch (Throwable ignored) {
            // Best-effort dispatch.
        }
    }

    private static void sendKey(GuiScreen screen, char ch, int keyCode) {
        try {
            java.lang.reflect.Method m = findMethod(
                screen.getClass(),
                "keyTyped",
                "func_73869_a",
                char.class,
                int.class);
            if (m != null) {
                m.setAccessible(true);
                m.invoke(screen, ch, keyCode);
            }
        } catch (Throwable ignored) {
            // Best-effort dispatch.
        }
    }

    private static java.lang.reflect.Method findMethod(Class<?> cls, String mcpName, String srgName,
        Class<?>... params) {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                return c.getDeclaredMethod(mcpName, params);
            } catch (NoSuchMethodException ignored) {
                try {
                    return c.getDeclaredMethod(srgName, params);
                } catch (NoSuchMethodException ignored2) {
                    // Continue up hierarchy.
                }
            }
        }
        return null;
    }

    private static String tr(String key) {
        return StatCollector.translateToLocal(key);
    }
}
