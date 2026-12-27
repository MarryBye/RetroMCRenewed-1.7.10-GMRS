package com.marrybye.retromcrenewed.modules.inventory.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.lwjgl.input.Mouse;

import com.marrybye.retromcrenewed.common.client.gui.Wheel;
import com.marrybye.retromcrenewed.common.client.gui.slots.InventoryTabs;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotPanels;
import com.marrybye.retromcrenewed.common.client.input.KeyModifier;
import com.marrybye.retromcrenewed.mixins.early.inventory.client.GuiContainerInvoker;
import com.marrybye.retromcrenewed.modules.inventory.InventoryConfig;
import com.marrybye.retromcrenewed.modules.inventory.InventoryModule;
import com.marrybye.retromcrenewed.modules.inventory.SlotKinds;
import com.marrybye.retromcrenewed.modules.inventory.Sorting;
import com.marrybye.retromcrenewed.modules.inventory.network.SortSlots;

import cpw.mods.fml.common.Loader;

/**
 * What Mouse Tweaks 2 does with the mouse in every screen with slots, and sorting. It only clicks on slots as the
 * player
 * could, so the server and other mods notice nothing new.
 */
public final class InventoryMouse {

    private static final int LEFT = 0;
    private static final int RIGHT = 1;
    private static final int MIDDLE = 2;
    private static final int PICKUP = 0;
    private static final int QUICK_MOVE = 1;
    private static final int HOTBAR = 9;
    private static final int MAIN = 36;
    /** A fast mouse skips slots, so the way is walked in steps of this size. */
    private static final int STEP = 6;
    /** Panels that are closed keep their slots far outside. */
    private static final int NOWHERE = -1000;

    /** Those mods do the same. */
    private static final boolean HAS_TWEAKS = Loader.isModLoaded("MouseTweaks");
    private static final boolean HAS_SORTER = Loader.isModLoaded("inventorybogosorter");

    private static GuiContainer screen;
    /** The button that began something here, or -1. */
    private static int dragged = -1;
    /** Whether the screen has not been told of the button, so that it must not hear of its end either. */
    private static boolean isTaken;
    private static Slot last;
    private static int lastAccessoryPlace = -1;
    private static int lastX;
    private static int lastY;
    private static float wheel;

    private InventoryMouse() {}

    /** The current event of the mouse. @return whether it is not for the screen any more */
    public static boolean handle(GuiContainer gui) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.touchscreen || mc.thePlayer == null) return false;
        if (screen != gui) {
            screen = gui;
            stop();
            wheel = 0;
        }
        int x = Mouse.getEventX() * gui.width / mc.displayWidth;
        int y = gui.height - Mouse.getEventY() * gui.height / mc.displayHeight - 1;
        // Yield only to overlay controls (switcher buttons, scrollbar, hover panels), keeping accessory slots live!
        if (gui instanceof SlotPanels.Screen panel) {
            int relX = x - panel.common$getLeft();
            int relY = y - panel.common$getTop();
            if (InventoryTabs.isDraggingScrollbar() || SlotPanels.covers(gui, relX, relY)
                || InventoryTabs.coversControls(gui, relX, relY)) {
                if (Mouse.getEventButton() >= 0 && !Mouse.getEventButtonState()) stop();
                lastX = x;
                lastY = y;
                return false;
            }
        }
        int button = Mouse.getEventButton();
        boolean isDone = false;
        if (Mouse.getEventDWheel() != 0) isDone = scroll(gui, getSlot(gui, x, y), Wheel.steps(Mouse.getEventDWheel()));
        if (button >= 0 && Mouse.getEventButtonState()) isDone = press(gui, x, y, button);
        else if (button >= 0) isDone = release(button);
        else if (dragged >= 0) {
            walk(gui, x, y);
            isDone |= isTaken;
        }
        lastX = x;
        lastY = y;
        return isDone;
    }

    private static void stop() {
        dragged = -1;
        isTaken = false;
        last = null;
        lastAccessoryPlace = -1;
    }

    private static boolean press(GuiContainer gui, int x, int y, int button) {
        stop();
        // Support Mouse Tweaks dragging inside active storage accessory tabs (Satchel / Pouch / Quiver).
        if (gui instanceof SlotPanels.Screen panel && InventoryTabs.isAccessoryActive(gui)) {
            int place = InventoryTabs.accessorySlotAt(gui, x - panel.common$getLeft(), y - panel.common$getTop());
            if (place >= 0) {
                lastAccessoryPlace = place;
                if (button == RIGHT && !HAS_TWEAKS && InventoryConfig.rightDrag && getCarried() != null) {
                    dragged = RIGHT;
                    isTaken = true;
                    InventoryTabs.clickAccessorySlot(gui, place, RIGHT, false);
                    lastX = x;
                    lastY = y;
                    return true;
                }
                if (button == LEFT && !HAS_TWEAKS && getCarried() == null) {
                    dragged = LEFT;
                }
                lastX = x;
                lastY = y;
                return false;
            }
        }
        Slot slot = getSlot(gui, x, y);
        ItemStack carried = getCarried();
        if (button == MIDDLE && slot != null && carried == null && sort(gui, slot)) {
            dragged = button;
            isTaken = true;
        } else
            if (button == RIGHT && !HAS_TWEAKS && InventoryConfig.rightDrag && slot != null && canAdd(slot, carried)) {
                dragged = button;
                isTaken = true;
                click(gui, slot, RIGHT, PICKUP);
            } else if (button == LEFT && carried == null
                && slot != null
                && KeyModifier.ALT.isActive()
                && InventoryTabs.smartStowFrom(gui, slot)) {
                    dragged = LEFT;
                    isTaken = true;
                } else if (button == LEFT && !HAS_TWEAKS && carried == null) {
                    // The screen itself takes the first item.
                    dragged = button;
                }
        last = slot;
        return isTaken;
    }

    private static boolean release(int button) {
        boolean wasTaken = isTaken && dragged == button;
        if (dragged == button) stop();
        return wasTaken;
    }

    private static void walk(GuiContainer gui, int x, int y) {
        int steps = Math.max(1, Math.max(Math.abs(x - lastX), Math.abs(y - lastY)) / STEP);
        boolean activeBag = gui instanceof SlotPanels.Screen && InventoryTabs.isAccessoryActive(gui);
        for (int i = 1; i <= steps; i++) {
            int px = lastX + (x - lastX) * i / steps;
            int py = lastY + (y - lastY) * i / steps;
            if (activeBag) {
                SlotPanels.Screen panel = (SlotPanels.Screen) gui;
                int place = InventoryTabs.accessorySlotAt(gui, px - panel.common$getLeft(), py - panel.common$getTop());
                if (place >= 0) {
                    if (place != lastAccessoryPlace) {
                        lastAccessoryPlace = place;
                        dragAccessory(gui, place);
                    }
                    continue;
                }
                lastAccessoryPlace = -1;
            }
            Slot slot = getSlot(gui, px, py);
            if (slot == last) continue;
            last = slot;
            if (slot != null) drag(gui, slot);
        }
    }

    private static void dragAccessory(GuiContainer gui, int place) {
        ItemStack carried = getCarried();
        if (dragged == RIGHT) {
            if (carried != null) InventoryTabs.clickAccessorySlot(gui, place, RIGHT, false);
            return;
        }
        if (dragged == LEFT && InventoryConfig.shiftDrag && GuiScreen.isShiftKeyDown()) {
            InventoryTabs.clickAccessorySlot(gui, place, LEFT, true);
        }
    }

    private static void drag(GuiContainer gui, Slot slot) {
        ItemStack carried = getCarried();
        if (dragged == RIGHT) {
            if (canAdd(slot, carried)) click(gui, slot, RIGHT, PICKUP);
            return;
        }
        if (dragged != LEFT || !slot.getHasStack() || !isUsable(slot)) return;
        if (carried == null) {
            if (KeyModifier.ALT.isActive() && InventoryTabs.smartStowFrom(gui, slot)) return;
            if (InventoryConfig.shiftDrag && GuiScreen.isShiftKeyDown()) {
                if (!InventoryTabs.quickMoveFrom(gui, slot)) click(gui, slot, LEFT, QUICK_MOVE);
            }
            return;
        }
        if (!InventoryConfig.leftDrag || !isSame(slot.getStack(), carried)) return;
        if (GuiScreen.isShiftKeyDown()) {
            if (!InventoryTabs.quickMoveFrom(gui, slot)) click(gui, slot, LEFT, QUICK_MOVE);
        } else if (carried.stackSize + slot.getStack().stackSize <= carried.getMaxStackSize()) {
            click(gui, slot, LEFT, PICKUP);
            // The first click has put the items into the slot, unless one can only take from it.
            if (!isResult(slot)) click(gui, slot, LEFT, PICKUP);
        }
    }

    private static boolean isUsable(Slot slot) {
        return slot.func_111238_b() && SlotKinds.isReal(slot, getPlayer());
    }

    /** Whether a click with the right button puts one item there. */
    private static boolean canAdd(Slot slot, ItemStack carried) {
        if (carried == null || !slot.isItemValid(carried)) return false;
        ItemStack inside = slot.getStack();
        return inside == null || isSame(inside, carried) && inside.stackSize < getLimit(slot, inside);
    }

    private static int getLimit(Slot slot, ItemStack stack) {
        return Math.min(slot.getSlotStackLimit(), stack.getMaxStackSize());
    }

    private static boolean isSame(ItemStack first, ItemStack second) {
        return first.isItemEqual(second) && ItemStack.areItemStackTagsEqual(first, second);
    }

    /** Results of recipes, furnaces and trades: what is there cannot be put back. */
    private static boolean isResult(Slot slot) {
        return slot.getHasStack() && !slot.isItemValid(slot.getStack());
    }

    private static EntityPlayer getPlayer() {
        return Minecraft.getMinecraft().thePlayer;
    }

    private static ItemStack getCarried() {
        return getPlayer().inventory.getItemStack();
    }

    private static void click(GuiContainer gui, Slot slot, int button, int mode) {
        ((GuiContainerInvoker) gui).inventory$click(slot, slot.slotNumber, button, mode);
    }

    /** A slot of the container; ignores off-screen hidden slots used by custom/modded GUIs. */
    private static Slot getSlot(GuiContainer gui, int x, int y) {
        Slot slot = ((GuiContainerInvoker) gui).inventory$getSlot(x, y);
        if (slot == null || !gui.inventorySlots.inventorySlots.contains(slot)) return null;
        if (slot.xDisplayPosition < -100 || slot.yDisplayPosition < -100 || InventoryTabs.hides(gui, slot)) return null;
        // In creative mode the list with all items is made of slots as well.
        return isList(gui) && slot.inventory != getPlayer().inventory ? null : slot;
    }

    private static boolean isList(GuiContainer gui) {
        return gui instanceof GuiContainerCreative creative
            && creative.func_147056_g() != CreativeTabs.tabInventory.getTabIndex();
    }

    /**
     * Items go between the player and the open inventory; without one between the hotbar and the rest.
     *
     * @return -1 for slots that take no part, as armour
     */
    private static int getSide(GuiContainer gui, Slot slot) {
        if (slot.xDisplayPosition < -100 || slot.yDisplayPosition < -100
            || InventoryTabs.hides(gui, slot)
            || !isUsable(slot)) return -1;
        InventoryPlayer inventory = getPlayer().inventory;
        boolean isOwn = slot.inventory == inventory;
        if (!(gui.inventorySlots instanceof ContainerPlayer)) return isOwn ? slot.getSlotIndex() < MAIN ? 0 : -1 : 1;
        if (!isOwn || slot.getSlotIndex() >= MAIN) return -1;
        return slot.getSlotIndex() < HOTBAR ? 0 : 1;
    }

    private static boolean scroll(GuiContainer gui, Slot slot, float amount) {
        if (HAS_TWEAKS || !InventoryConfig.wheel || slot == null || gui instanceof GuiContainerCreative) return false;
        int side = getSide(gui, slot);
        if (side < 0 || !slot.getHasStack()) return false;
        List<Slot> others = new ArrayList<>();
        for (Object entry : gui.inventorySlots.inventorySlots) {
            Slot other = (Slot) entry;
            int otherSide = getSide(gui, other);
            if (otherSide >= 0 && otherSide != side) others.add(other);
        }
        boolean isAway = amount < 0 != InventoryConfig.wheelInverted;
        ItemStack stack = slot.getStack();
        // The screen may have another use for the wheel, such as a list.
        if (getCarried() == null && (isAway ? findPlaces(others, stack, 1).isEmpty() : !hasSame(others, stack)))
            return false;
        // Touchpads send parts of a step.
        if (wheel != 0 && wheel > 0 != amount > 0) wheel = 0;
        wheel += amount;
        int count = (int) Math.abs(wheel);
        wheel %= 1.0F;
        if (getCarried() != null || count == 0) return true;
        if (isResult(slot)) {
            if (isAway) while (count-- > 0 && slot.getHasStack() && takeResult(gui, slot, others));
        } else if (isAway) push(gui, slot, others, count);
        else pull(gui, slot, others, count);
        return true;
    }

    private static boolean hasSame(List<Slot> slots, ItemStack stack) {
        for (Slot slot : slots) if (slot.getHasStack() && isSame(slot.getStack(), stack)) return true;
        return false;
    }

    /** Places for these items: first beside others of their kind, then the empty ones. */
    private static List<Slot> findPlaces(List<Slot> slots, ItemStack stack, int count) {
        List<Slot> places = new ArrayList<>();
        for (int pass = 0; pass < 2; pass++) for (Slot slot : slots) {
            if (count <= 0) return places;
            ItemStack inside = slot.getStack();
            if (inside == null != pass > 0 || !canAdd(slot, stack)) continue;
            places.add(slot);
            count -= getLimit(slot, stack) - (inside == null ? 0 : inside.stackSize);
        }
        return places;
    }

    /** Only whole results, and only if there is room for them. */
    private static boolean takeResult(GuiContainer gui, Slot slot, List<Slot> others) {
        ItemStack stack = slot.getStack();
        List<Slot> places = findPlaces(others, stack, stack.stackSize);
        int room = 0;
        for (Slot place : places)
            room += getLimit(place, stack) - (place.getHasStack() ? place.getStack().stackSize : 0);
        if (room < stack.stackSize) return false;
        click(gui, slot, LEFT, PICKUP);
        for (Slot place : places) if (getCarried() != null) click(gui, place, LEFT, PICKUP);
        return getCarried() == null;
    }

    /** Whether the items are at the mouse now: some screens do something else with a click. */
    private static boolean pickUp(GuiContainer gui, Slot slot, ItemStack stack) {
        ItemStack wanted = stack.copy();
        click(gui, slot, LEFT, PICKUP);
        return getCarried() != null && isSame(getCarried(), wanted);
    }

    private static void push(GuiContainer gui, Slot slot, List<Slot> others, int count) {
        ItemStack stack = slot.getStack();
        int left = Math.min(count, stack.stackSize);
        List<Slot> places = findPlaces(others, stack, left);
        if (places.isEmpty() || !slot.canTakeStack(getPlayer())) return;
        if (!pickUp(gui, slot, stack)) return;
        for (Slot place : places) {
            while (left > 0 && canAdd(place, getCarried())) {
                int before = getCarried().stackSize;
                click(gui, place, RIGHT, PICKUP);
                // It only shows the item, or the screen does something else.
                if (getCarried() != null && getCarried().stackSize >= before) break;
                left--;
            }
        }
        if (getCarried() != null) click(gui, slot, LEFT, PICKUP);
    }

    private static void pull(GuiContainer gui, Slot slot, List<Slot> others, int count) {
        ItemStack stack = slot.getStack();
        int left = Math.min(count, getLimit(slot, stack) - stack.stackSize);
        // From the end, as Mouse Tweaks does.
        for (int i = others.size() - 1; i >= 0 && left > 0; i--) {
            Slot from = others.get(i);
            ItemStack inside = from.getStack();
            if (inside == null || !isSame(inside, stack) || !from.canTakeStack(getPlayer())) continue;
            if (isResult(from) && inside.stackSize > left) continue;
            int moved = Math.min(left, inside.stackSize);
            left -= moved;
            boolean takesAll = moved == inside.stackSize;
            if (!pickUp(gui, from, stack)) return;
            if (takesAll) click(gui, slot, LEFT, PICKUP);
            else for (int j = 0; j < moved; j++) click(gui, slot, RIGHT, PICKUP);
            if (getCarried() != null) click(gui, from, LEFT, PICKUP);
        }
    }

    private static boolean sort(GuiContainer gui, Slot slot) {
        EntityPlayer player = getPlayer();
        // In creative mode the middle button copies an item.
        if (HAS_SORTER || !InventoryConfig.sort || player.capabilities.isCreativeMode && slot.getHasStack())
            return false;
        int window = gui.inventorySlots.windowId;
        if (slot.inventory == player.inventory) {
            int index = slot.getSlotIndex();
            if (gui instanceof GuiContainerCreative && !isList(gui))
                index = player.inventoryContainer.getSlot(gui.inventorySlots.inventorySlots.indexOf(slot))
                    .getSlotIndex();
            if (index >= MAIN) return false;
            InventoryModule.CHANNEL.sendToServer(new SortSlots(window, index, true));
            return true;
        }
        if (Sorting.getGroup(gui.inventorySlots, slot, player)
            .isEmpty()) return false;
        InventoryModule.CHANNEL.sendToServer(new SortSlots(window, slot.slotNumber, false));
        return true;
    }
}
