package com.marrybye.retromcrenewed.common.client.input.gamepad;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.common.client.gui.IScreenInput;
import com.marrybye.retromcrenewed.common.client.gui.slots.InventoryTabs;
import com.marrybye.retromcrenewed.common.client.gui.slots.RealSlots;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotCell;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotDrop;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotPanels;
import com.marrybye.retromcrenewed.common.client.gui.tooltip.Tooltips;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.common.slots.ClickGoal;
import com.marrybye.retromcrenewed.mixins.early.common.client.GuiContainerInvoker;
import com.marrybye.retromcrenewed.mixins.early.common.client.GuiScreenAccessor;
import com.marrybye.retromcrenewed.mixins.early.common.client.GuiSlotAccessor;

/**
 * Lets a gamepad use any screen. The cross and the left stick jump between buttons and slots, the right stick moves the
 * mouse freely, or scrolls a list below it. Everything is done with the mouse of the game, so screens of other mods
 * work as well; {@link IGamepadNavigable} is for those that have no buttons and slots of the game.
 */
public final class GamepadGuiNavigator {

    private static final int REPEAT_AFTER = 10;
    private static final int REPEAT_EVERY = 4;
    private static final float STICK = 0.55F;
    /** In units of the screen per second. */
    private static final float CURSOR_SPEED = 220;
    private static final int LIST_SPEED = 12;
    /** Steps of the wheel in a second. */
    private static final float TOOLTIP_SPEED = 10;
    private static final int LEFT = 0;
    private static final int RIGHT = 1;
    private static final int QUICK_MOVE = 1;
    private static final int HOTBAR_KEY = 2;
    private static final Map<GamepadAction, BiConsumer<GuiContainer, Slot>> SLOT_ACTIONS = new EnumMap<>(
        GamepadAction.class);

    private static final List<IGamepadArea> AREAS = new ArrayList<>();

    private static final String BUTTON = "button:";

    private static GuiScreen screen;
    /** Null while the mouse is moved freely. */
    private static FocusTarget focus;
    private static int heldTicks;
    /** The button of the mouse that is held, or -1. */
    private static int pressed = -1;
    /** What takes the mouse until the button is released. Null for the screen itself. */
    private static IGamepadArea pressedArea;
    private static long pressedAt;
    private static float cursorX;
    private static float cursorY;
    private static Consumer<GamepadBinding> capture;
    private static GuiScreen capturing;
    /** The row of a list that was chosen last. */
    private static int chosenRow = -1;

    private GamepadGuiNavigator() {}

    public static FocusTarget currentFocus() {
        return focus;
    }

    static void reset() {
        if (screen == null) return;
        if (pressed >= 0 && pressedArea == null && Minecraft.getMinecraft().currentScreen == screen)
            ((GuiScreenAccessor) screen).common$release((int) cursorX, (int) cursorY, pressed);
        screen = null;
        focus = null;
        heldTicks = 0;
        pressed = -1;
        pressedArea = null;
        chosenRow = -1;
    }

    /** The next button is not for the screen, but for this listener. Closing the screen ends it. */
    public static void capture(Consumer<GamepadBinding> listener) {
        capture = listener;
        capturing = Minecraft.getMinecraft().currentScreen;
    }

    /** Everything on the screen that can be chosen, only what is visible. */
    public static List<FocusTarget> collectTargets(GuiScreen gui) {
        if (gui instanceof IGamepadNavigable own) return own.gamepadFocusTargets();
        List<FocusTarget> targets = new ArrayList<>();
        List<GuiButton> buttons = ((GuiScreenAccessor) gui).retromc$getButtons();
        for (int i = 0; i < buttons.size(); i++) {
            GuiButton button = buttons.get(i);
            if (button.visible && button.enabled) targets
                .add(new FocusTarget(BUTTON + i, button.xPosition, button.yPosition, button.width, button.height));
        }
        targets.addAll(ScreenLists.getRows());
        if (gui instanceof IGamepadTargets own) own.addGamepadTargets(targets);
        if (gui instanceof GuiContainer container) {
            addSlots(container, targets);
            for (IGamepadArea area : AREAS) area.addTargets(container, targets);
        }
        targets.removeIf(
            target -> target.centerX() < 0 || target.centerY() < 0
                || target.centerX() >= gui.width
                || target.centerY() >= gui.height);
        return targets;
    }

    private static void addSlots(GuiContainer gui, List<FocusTarget> targets) {
        SlotPanels.Screen window = (SlotPanels.Screen) gui;
        int left = window.common$getLeft();
        int top = window.common$getTop();
        List<Slot> slots = gui.inventorySlots.inventorySlots;
        for (int i = 0; i < slots.size(); i++) {
            Slot slot = slots.get(i);
            if (!RealSlots.isShown(slot) || InventoryTabs.hides(gui, slot)) continue;
            targets.add(slot("slot:" + i, left + slot.xDisplayPosition, top + slot.yDisplayPosition));
        }
        for (InventoryTabs.Button button : InventoryTabs.getButtons(gui)) if (button.isEnabled) targets.add(
            new FocusTarget(
                (button.isArrow() ? "arrow:" : "tab:") + button.target,
                left + button.x,
                top + button.y,
                button.width,
                InventoryTabs.BUTTON));
        for (SlotCell cell : InventoryTabs.getCells(gui))
            targets.add(slot("storage:" + cell.slot.getSlotIndex(), left + cell.getX(), top + cell.getY()));
        // What a panel covers cannot be reached until it closes.
        targets.removeIf(target -> SlotPanels.covers(gui, target.centerX() - left, target.centerY() - top));
        List<SlotCell> cells = SlotPanels.getCells(gui);
        for (int i = 0; i < cells.size(); i++) targets.add(
            slot(
                "panel:" + i,
                left + cells.get(i)
                    .getX(),
                top + cells.get(i)
                    .getY()));
    }

    private static FocusTarget slot(String id, int x, int y) {
        return new FocusTarget(id, x, y, 16, 16);
    }

    static void tick(Minecraft mc, GamepadState state) {
        if (mc.currentScreen == null) return;
        if (mc.currentScreen != screen) {
            reset();
            screen = mc.currentScreen;
            cursorX = Cursors.mouseX();
            cursorY = Cursors.mouseY();
        }
        if (capturing != screen) capture = null;
        if (capture != null) {
            GamepadBinding binding = state.findNewBinding();
            if (binding == null) return;
            Consumer<GamepadBinding> listener = capture;
            capture = null;
            listener.accept(binding);
            return;
        }
        navigate(state);
        if (state.justPressed(GamepadButton.LB)) switchSection(-1);
        if (state.justPressed(GamepadButton.RB)) switchSection(1);
        useMouse(state, GamepadButton.SOUTH, LEFT);
        if (screen instanceof GuiContainer container) {
            useMouse(state, GamepadButton.NORTH, RIGHT);
            useSlot(container, state);
        } else if (screen instanceof IGamepadTargets own) {
            if (own.getGamepadRightPrompt() != null) useMouse(state, GamepadButton.NORTH, RIGHT);
            if (own.getGamepadQuickPrompt() != null
                && GamepadGameplayHandler.isActionJustPressed(state, GamepadAction.QUICK_MOVE))
                own.gamepadQuickAction((int) cursorX, (int) cursorY);
        }
        if (state.justPressed(GamepadButton.EAST)) goBack();
    }

    private static void goBack() {
        if (screen instanceof IGamepadNavigable own && own.gamepadBack()) return;
        if (screen instanceof IGamepadTargets own && own.gamepadBack()) return;
        if (!((IScreenInput) screen).common$handleKey('\0', Keyboard.KEY_ESCAPE))
            ((GuiScreenAccessor) screen).common$type('\0', Keyboard.KEY_ESCAPE);
    }

    private static void navigate(GamepadState state) {
        int dx = getDirection(state, GamepadButton.DPAD_LEFT, GamepadButton.DPAD_RIGHT, state.leftX);
        int dy = getDirection(state, GamepadButton.DPAD_UP, GamepadButton.DPAD_DOWN, state.leftY);
        List<FocusTarget> targets = collectTargets(screen);
        if (focus != null) {
            FocusTarget now = FocusTarget.findSame(focus, targets);
            // The list has scrolled, or something else has moved.
            if (now != null && (now.x != focus.x || now.y != focus.y)) pointAt(now);
            focus = now;
        }
        if (dx == 0 && dy == 0) {
            heldTicks = 0;
            return;
        }
        int held = heldTicks++;
        if (targets.isEmpty() || held > 0 && (held < REPEAT_AFTER || (held - REPEAT_AFTER) % REPEAT_EVERY != 0)) return;
        IGamepadSlider slider = findSlider();
        if (slider != null && dx != 0) {
            slider.gamepadStep(dx, held < REPEAT_AFTER ? 0 : (held - REPEAT_AFTER) / REPEAT_EVERY + 1);
            return;
        }
        FocusTarget from = focus == null ? new FocusTarget("", (int) cursorX, (int) cursorY, 1, 1) : focus;
        FocusTarget next = FocusTarget.findNext(from, dx, dy, targets);
        // The rest of a list comes before what is below it.
        boolean isEnd = next == from || from.id.startsWith(ScreenLists.ROW) && !next.id.startsWith(ScreenLists.ROW);
        if (isEnd && dy != 0 && scroll(-dy)) return;
        if (next == from) {
            if (screen instanceof IGamepadTargets own && own.gamepadMove(dx, dy)) return;
            next = focus == null ? FocusTarget.findNearest(from, targets) : focus;
        }
        focus = next;
        pointAt(next);
    }

    /** The slider that has the focus, or null. */
    private static IGamepadSlider findSlider() {
        if (focus == null || !focus.id.startsWith(BUTTON)) return null;
        List<GuiButton> buttons = ((GuiScreenAccessor) screen).retromc$getButtons();
        int index = Integer.parseInt(focus.id.substring(BUTTON.length()));
        return index < buttons.size() && buttons.get(index) instanceof IGamepadSlider slider ? slider : null;
    }

    private static int getDirection(GamepadState state, GamepadButton back, GamepadButton forward, float stick) {
        if (state.isDown(back) || stick < -STICK) return -1;
        return state.isDown(forward) || stick > STICK ? 1 : 0;
    }

    /** @param amount above 0 for up */
    private static boolean scroll(int amount) {
        if (screen instanceof IGamepadNavigable own) return own.gamepadScroll(amount);
        if (screen instanceof GuiContainer container && InventoryTabs.isStorageOpen(container)) {
            InventoryTabs.scrollRows(amount);
            return false;
        }
        GuiSlot list = ScreenLists.find((int) cursorX, (int) cursorY);
        if (list == null) return false;
        int before = list.getAmountScrolled();
        list.scrollBy(-amount * list.slotHeight);
        return list.getAmountScrolled() != before;
    }

    private static void switchSection(int direction) {
        if (screen instanceof IGamepadNavigable own) {
            if (own.gamepadSwitchSection(direction)) focusFirst();
        } else if (screen instanceof GuiContainer container && InventoryTabs.hasTabs(container))
            InventoryTabs.openNext(direction);
        else if (screen instanceof IGamepadSections sections) sections.gamepadSwitchSection(direction);
    }

    private static void focusFirst() {
        List<FocusTarget> targets = collectTargets(screen);
        focus = targets.isEmpty() ? null : targets.get(0);
        if (focus != null) pointAt(focus);
    }

    private static void useMouse(GamepadState state, GamepadButton button, int mouseButton) {
        GuiScreenAccessor mouse = (GuiScreenAccessor) screen;
        int x = (int) cursorX;
        int y = (int) cursorY;
        IGamepadSlider slider = findSlider();
        if (slider != null) {
            if (state.justPressed(button) && mouseButton == LEFT) slider.gamepadPress();
            return;
        }
        if (state.justPressed(button) && pressed < 0) {
            pressed = mouseButton;
            pressedAt = Minecraft.getSystemTime();
            pressedArea = pressArea(x, y, mouseButton);
            if (pressedArea != null) return;
            if (!((IScreenInput) screen).common$handleClick(x, y, mouseButton)) mouse.common$press(x, y, mouseButton);
            if (mouseButton == LEFT && Minecraft.getMinecraft().currentScreen == screen) chooseRow(x, y);
        } else if (pressed == mouseButton) {
            if (pressedArea != null) {
                if (state.isDown(button)) return;
                pressed = -1;
                pressedArea.release((GuiContainer) screen, x, y, mouseButton);
                pressedArea = null;
            } else
                if (state.isDown(button)) mouse.common$drag(x, y, mouseButton, Minecraft.getSystemTime() - pressedAt);
            else {
                pressed = -1;
                mouse.common$release(x, y, mouseButton);
            }
        }
    }

    private static IGamepadArea pressArea(int x, int y, int button) {
        if (!(screen instanceof GuiContainer container)) return null;
        for (IGamepadArea area : AREAS) if (area.press(container, x, y, button)) return area;
        return null;
    }

    public static void addArea(IGamepadArea area) {
        AREAS.add(area);
    }

    /** Simple lists look at the real mouse. The second time is like a double click. */
    private static void chooseRow(int x, int y) {
        GuiSlot list = ScreenLists.find((int) cursorX, (int) cursorY);
        if (list == null || list instanceof GuiListExtended || !ScreenLists.contains(list, x, y)) return;
        int row = list.func_148124_c(x, y);
        if (row < 0) return;
        ((GuiSlotAccessor) list).common$choose(row, row == chosenRow, x, y);
        chosenRow = row;
    }

    /** What another module does with the slot below the cursor. */
    public static void setSlotAction(GamepadAction action, BiConsumer<GuiContainer, Slot> listener) {
        SLOT_ACTIONS.put(action, listener);
    }

    private static void useSlot(GuiContainer gui, GamepadState state) {
        if (GamepadGameplayHandler.isActionJustPressed(state, GamepadAction.QUICK_MOVE)) moveAway(gui, true);
        if (GamepadGameplayHandler.isActionJustPressed(state, GamepadAction.MOVE_PAST_BAGS)) moveAway(gui, false);
        if (GamepadGameplayHandler.isActionJustPressed(state, GamepadAction.SLOT_DROP)) SlotDrop.drop(gui, false);
        if (GamepadGameplayHandler.isActionJustPressed(state, GamepadAction.SLOT_DROP_ALL)) SlotDrop.drop(gui, true);
        GuiContainerInvoker slots = (GuiContainerInvoker) gui;
        Slot slot = slots.common$findSlot((int) cursorX, (int) cursorY);
        if (slot == null) return;
        if (GamepadGameplayHandler.isActionJustPressed(state, GamepadAction.SLOT_OFFHAND)
            && Minecraft.getMinecraft().thePlayer.inventory.getItemStack() == null)
            slots.common$click(slot, slot.slotNumber, Offhand.EXCHANGE_BUTTON, HOTBAR_KEY);
        for (Map.Entry<GamepadAction, BiConsumer<GuiContainer, Slot>> entry : SLOT_ACTIONS.entrySet())
            if (GamepadGameplayHandler.isActionJustPressed(state, entry.getKey())) entry.getValue()
                .accept(gui, slot);
    }

    private static void moveAway(GuiContainer gui, boolean isIntoBags) {
        SlotPanels.Screen window = (SlotPanels.Screen) gui;
        int place = InventoryTabs
            .findPlace(gui, (int) cursorX - window.common$getLeft(), (int) cursorY - window.common$getTop());
        if (place >= 0) {
            InventoryTabs.clickPlace(gui, place, LEFT, isIntoBags ? ClickGoal.INVENTORY : ClickGoal.HOTBAR);
            return;
        }
        GuiContainerInvoker slots = (GuiContainerInvoker) gui;
        Slot slot = slots.common$findSlot((int) cursorX, (int) cursorY);
        if (slot == null || !slot.getHasStack() || !gui.inventorySlots.inventorySlots.contains(slot)) return;
        if (!isIntoBags || !InventoryTabs.stow(gui, slot)) slots.common$click(slot, slot.slotNumber, LEFT, QUICK_MOVE);
    }

    /** Every frame. */
    static void moveCursor(Minecraft mc, GamepadState state, float seconds) {
        if (mc.currentScreen != screen || screen == null || state.rightX == 0 && state.rightY == 0) return;
        if (Math.abs(state.rightY) > Math.abs(state.rightX) && Tooltips.scroll(-state.rightY * TOOLTIP_SPEED * seconds))
            return;
        GuiSlot list = ScreenLists.find((int) cursorX, (int) cursorY);
        if (list != null && Math.abs(state.rightY) > Math.abs(state.rightX)) {
            list.scrollBy(Math.round(state.rightY * LIST_SPEED));
            return;
        }
        float distance = CURSOR_SPEED * GamepadConfig.cursorSpeed * seconds;
        focus = null;
        moveTo(
            Math.max(0, Math.min(screen.width - 1, cursorX + state.rightX * distance)),
            Math.max(0, Math.min(screen.height - 1, cursorY + state.rightY * distance)));
    }

    private static void pointAt(FocusTarget target) {
        moveTo(target.centerX(), target.centerY());
    }

    private static void moveTo(float x, float y) {
        cursorX = x;
        cursorY = y;
        Minecraft mc = Minecraft.getMinecraft();
        int realX = (int) ((x + 0.5F) * mc.displayWidth / screen.width);
        int realY = mc.displayHeight - 1 - (int) ((y + 0.5F) * mc.displayHeight / screen.height);
        Mouse.setCursorPosition(realX, realY);
        InputModeManager.onOwnMouseMovement(realX, realY);
    }

    private static List<FocusTarget> collectObstacles(GuiScreen gui) {
        if (gui instanceof IGamepadNavigable own) return own.gamepadFocusTargets();
        List<FocusTarget> obstacles = new ArrayList<>();
        for (GuiButton button : ((GuiScreenAccessor) gui).retromc$getButtons()) if (button.visible)
            obstacles.add(new FocusTarget("", button.xPosition, button.yPosition, button.width, button.height));
        if (gui instanceof IGamepadTargets own) own.addGamepadTargets(obstacles);
        if (gui instanceof GuiContainer container)
            for (IGamepadArea area : AREAS) area.addTargets(container, obstacles);
        return obstacles;
    }

    static void drawOverlay(GuiScreen gui) {
        if (gui != screen) return;
        if (focus != null) GamepadPrompts.drawFocusRing(focus, InputModeManager.activeStyle());
        GamepadPrompts.Bar bar = new GamepadPrompts.Bar().add("gamepad.prompt.select", GamepadButton.SOUTH);
        if (gui instanceof GuiContainer container) {
            bar.add("gamepad.prompt.split", GamepadButton.NORTH)
                .add(
                    "inventory.hint.quick",
                    GamepadConfig.binding(GamepadAction.QUICK_MOVE)
                        .buttons());
            if (InventoryTabs.hasTabs(container) || gui instanceof IGamepadSections)
                bar.add("gamepad.prompt.tab", GamepadButton.LB, GamepadButton.RB);
        } else if (gui instanceof IGamepadNavigable own && own.gamepadHasSections())
            bar.add("gamepad.prompt.switch_panel", GamepadButton.LB, GamepadButton.RB);
        else if (gui instanceof IGamepadTargets own) {
            if (own.getGamepadRightPrompt() != null) bar.add(own.getGamepadRightPrompt(), GamepadButton.NORTH);
            if (own.getGamepadQuickPrompt() != null) bar.add(
                own.getGamepadQuickPrompt(),
                GamepadConfig.binding(GamepadAction.QUICK_MOVE)
                    .buttons());
            if (gui instanceof IGamepadSections sections)
                bar.add(sections.getGamepadSectionsPrompt(), GamepadButton.LB, GamepadButton.RB);
        }
        bar.add("gamepad.prompt.back", GamepadButton.EAST)
            .draw(gui.width, gui.height, collectObstacles(gui));
    }
}
