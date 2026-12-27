package com.marrybye.retromcrenewed.common.client.gui.slots;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.common.client.gui.CursorType;
import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.common.client.gui.ModernGui;
import com.marrybye.retromcrenewed.common.slots.HeldSlots;
import com.marrybye.retromcrenewed.common.slots.IItemWithSlots;
import com.marrybye.retromcrenewed.common.slots.StorageSpec;
import com.marrybye.retromcrenewed.common.slots.StorageTrinkets;

/**
 * Compact horizontal icon-button switcher directly above the 3x9 main inventory area in both {@link GuiInventory} and
 * {@link GuiContainerCreative} (Survival Inventory tab). Driven dynamically by {@link StorageTrinkets}: every
 * registered storage trinket gets an 11x11 icon button with interactive cursors ({@link CursorType#POINTING_HAND} when
 * enabled, {@link CursorType#NOT_ALLOWED} when unequipped/disabled), horizontal {@code <} / {@code >} overflow arrows,
 * a draggable vanilla-styled vertical scrollbar ({@link CursorType#RESIZE_NS} while dragging) for multi-page satchels
 * (&gt; 27 slots), and Shift+LMB / Mouse Tweaks quick-move routing straight into the active storage tab.
 */
public final class InventoryTabs {

    /** Main 3x9 inventory region inside GuiInventory (relative to guiLeft, guiTop). */
    public static final int AREA_LEFT = 7;
    public static final int AREA_TOP = 83;
    public static final int AREA_WIDTH = 162;
    public static final int AREA_HEIGHT = 54;
    private static final int MAX_COLS = 9;
    public static final int VISIBLE_ROWS = 3;

    /** Screen-specific layout coordinates for survival GuiInventory vs creative Survival tab. */
    public static final class Geometry {

        public final int areaLeft;
        public final int areaTop;
        public final int barY;
        public final int barRight;
        public final int vScrollPanelX;
        public final int vScrollPanelY;
        public final int vScrollTrackX;
        public final int vScrollTrackY;

        Geometry(int areaLeft, int areaTop, int barY, int barRight, int vScrollPanelX, int vScrollPanelY) {
            this.areaLeft = areaLeft;
            this.areaTop = areaTop;
            this.barY = barY;
            this.barRight = barRight;
            this.vScrollPanelX = vScrollPanelX;
            this.vScrollPanelY = vScrollPanelY;
            this.vScrollTrackX = vScrollPanelX + 3;
            this.vScrollTrackY = vScrollPanelY + 4;
        }
    }

    public static final Geometry SURVIVAL_GEO = new Geometry(7, 83, 70, 169, 173, 81);
    public static final Geometry CREATIVE_GEO = new Geometry(8, 53, 40, 188, 192, 51);

    private static final int BTN_SIZE = 11;
    private static final int BTN_GAP = 2;
    private static final int ARROW_W = 7;
    public static final int MAX_VISIBLE_TABS = 5;

    private static final int VSCROLL_PANEL_W = 16;
    private static final int VSCROLL_PANEL_H = 58;
    private static final int VSCROLL_TRACK_W = 10;
    private static final int VSCROLL_TRACK_H = 50;

    private static final ItemStack ICON_CHEST = new ItemStack(Blocks.chest);

    /** Read-only display slot for drawing an item inside an accessory's slot grid. */
    private static final class TabContentSlot extends Slot {

        private final ItemStack content;

        TabContentSlot(int place, ItemStack content, int x, int y) {
            super(null, place, x, y);
            this.content = content;
        }

        @Override
        public ItemStack getStack() {
            return this.content;
        }

        @Override
        public IIcon getBackgroundIconIndex() {
            return null;
        }
    }

    /** One switcher button: {@code holderSlot == null && !isPlayer} means disabled (accessory not currently worn). */
    static final class Tab {

        final boolean isPlayer;
        final Slot holderSlot;
        final StorageSpec spec;
        /** 0 when unique; 1..N when multiple instances of the same storage type are worn simultaneously. */
        final int duplicateNumber;

        Tab(boolean isPlayer, Slot holderSlot, StorageSpec spec, int duplicateNumber) {
            this.isPlayer = isPlayer;
            this.holderSlot = holderSlot;
            this.spec = spec;
            this.duplicateNumber = duplicateNumber;
        }

        boolean enabled() {
            return this.isPlayer || this.holderSlot != null;
        }

        ItemStack icon() {
            if (this.isPlayer) return ICON_CHEST;
            if (this.spec != null && this.spec.useDefaultIconWhenEquipped()) {
                return this.spec.defaultIcon();
            }
            if (this.holderSlot != null && this.holderSlot.getStack() != null) {
                return this.holderSlot.getStack();
            }
            return this.spec == null ? null : this.spec.defaultIcon();
        }

        String label() {
            if (this.isPlayer) return StatCollector.translateToLocal("container.inventory");
            if (this.holderSlot != null && this.holderSlot.getStack() != null) {
                String name = this.holderSlot.getStack()
                    .getDisplayName();
                return this.duplicateNumber > 0 ? name + " #" + this.duplicateNumber : name;
            }
            String base = this.spec == null ? "" : StatCollector.translateToLocal(this.spec.labelKey());
            String off = StatCollector.translateToLocal("retromcrenewed.inventory.tab.not_equipped");
            return base + " (" + off + ")";
        }
    }

    private static GuiContainer currentGui;
    private static final List<Tab> TABS = new ArrayList<>();
    private static int activeIndex;
    private static int hScroll;
    private static int rowScroll;
    private static boolean draggingScrollbar;
    private static int flashTabIndex = -1;
    private static long flashUntilMs;

    private InventoryTabs() {}

    /** Returns true for {@link GuiInventory} and the Survival Inventory tab of {@link GuiContainerCreative}. */
    public static boolean isSupported(GuiContainer gui) {
        if (gui instanceof GuiInventory) return true;
        return gui instanceof GuiContainerCreative creative
            && creative.func_147056_g() == CreativeTabs.tabInventory.getTabIndex();
    }

    /** Returns the active layout geometry for {@code gui}. */
    public static Geometry geometryOf(GuiContainer gui) {
        return gui instanceof GuiContainerCreative ? CREATIVE_GEO : SURVIVAL_GEO;
    }

    /** Pure cursor-type resolver for buttons/arrows (testable without LWJGL). */
    public static CursorType cursorForButton(boolean enabled) {
        return enabled ? CursorType.POINTING_HAND : CursorType.NOT_ALLOWED;
    }

    /** Pure cursor-type resolver for the vertical scrollbar (testable without LWJGL). */
    public static CursorType cursorForScrollbar(boolean dragging) {
        return dragging ? CursorType.RESIZE_NS : CursorType.POINTING_HAND;
    }

    /** Pure layout math: centers up to 27 visible 18x18 slots inside the 3x9 area of {@link #SURVIVAL_GEO}. */
    public static int[][] layout(int slotCount, int preferredColumns) {
        return layout(slotCount, preferredColumns, SURVIVAL_GEO);
    }

    /** Pure layout math for any {@link Geometry} (survival or creative inventory). */
    public static int[][] layout(int slotCount, int preferredColumns, Geometry geo) {
        if (slotCount <= 0) return new int[0][];
        int cols = Math.max(1, Math.min(MAX_COLS, Math.min(slotCount, Math.max(1, preferredColumns))));
        while ((slotCount + cols - 1) / cols > VISIBLE_ROWS && cols < MAX_COLS) cols++;
        int shown = Math.min(slotCount, MAX_COLS * VISIBLE_ROWS);
        int rows = (shown + cols - 1) / cols;
        int gridW = cols * SlotCell.SIZE;
        int gridH = rows * SlotCell.SIZE;
        int startX = geo.areaLeft + (AREA_WIDTH - gridW) / 2 + 1;
        int startY = geo.areaTop + (AREA_HEIGHT - gridH) / 2 + 1;
        int[][] positions = new int[shown][2];
        for (int i = 0; i < shown; i++) {
            positions[i][0] = startX + (i % cols) * SlotCell.SIZE;
            positions[i][1] = startY + (i / cols) * SlotCell.SIZE;
        }
        return positions;
    }

    /** Clamps horizontal tab scroll offset when more than {@link #MAX_VISIBLE_TABS} buttons exist. */
    public static int clampScroll(int offset, int totalTabs) {
        int visible = totalTabs > MAX_VISIBLE_TABS ? MAX_VISIBLE_TABS - 1 : MAX_VISIBLE_TABS;
        int max = Math.max(0, totalTabs - visible);
        return Math.max(0, Math.min(offset, max));
    }

    /** Maximum vertical row scroll offset for {@code slotCount} slots in a 9-column, 3-row viewport. */
    public static int maxRowScroll(int slotCount) {
        int totalRows = (slotCount + MAX_COLS - 1) / MAX_COLS;
        return Math.max(0, totalRows - VISIBLE_ROWS);
    }

    public static void reset() {
        currentGui = null;
        TABS.clear();
        activeIndex = 0;
        hScroll = 0;
        rowScroll = 0;
        draggingScrollbar = false;
        flashTabIndex = -1;
        flashUntilMs = 0L;
    }

    /** Triggers a subtle 0.1s warm beige highlight on tab {@code index} when an item enters it. */
    public static void flashTab(int index) {
        if (index < 0 || index >= TABS.size()) return;
        flashTabIndex = index;
        flashUntilMs = System.currentTimeMillis() + 100L;
    }

    public static void flashSlot(Slot holderSlot) {
        if (holderSlot == null) return;
        for (int i = 1; i < TABS.size(); i++) {
            if (TABS.get(i).holderSlot == holderSlot) {
                flashTab(i);
                return;
            }
        }
    }

    public static boolean isFlashing(int index) {
        return index == flashTabIndex && System.currentTimeMillis() < flashUntilMs;
    }

    /** Smart-stows {@code sourceSlot} from ANY open {@link GuiContainer} (including chests/shulkers) into worn bags. */
    public static boolean smartStowFrom(GuiContainer gui, Slot sourceSlot) {
        if (gui == null || sourceSlot == null || !sourceSlot.getHasStack()) return false;
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) return false;
        Slot target = HeldSlots.smartStow(player, gui.inventorySlots, sourceSlot);
        if (target == null) return false;
        HeldSlots.sendSmartStow(sourceSlot.slotNumber);
        if (hasTabs(gui)) flashSlot(target);
        return true;
    }

    /** Returns the display label of the storage that Smart Stow will pick for {@code stack} in ANY GUI, or null. */
    @SuppressWarnings("unchecked")
    public static String smartStowDestinationLabel(GuiContainer gui, ItemStack stack) {
        if (stack == null || stack.stackSize <= 0) return null;
        if (hasTabs(gui)) {
            List<ItemStack> holders = new ArrayList<>();
            List<Tab> holderTabs = new ArrayList<>();
            for (int i = 1; i < TABS.size(); i++) {
                Tab tab = TABS.get(i);
                if (!tab.enabled()) continue;
                ItemStack holder = HeldSlots.getHolder(tab.holderSlot);
                if (holder != null) {
                    holders.add(holder);
                    holderTabs.add(tab);
                }
            }
            int best = StorageTrinkets.firstAvailableDestination(holders, stack);
            return best < 0 ? null
                : holderTabs.get(best)
                    .label();
        }
        // External container (Chest, Shulker, Furnace, Modded GUI): inspect player's worn storage slots directly.
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null || player.inventoryContainer == null) return null;
        List<ItemStack> holders = new ArrayList<>();
        for (Slot slot : (List<Slot>) player.inventoryContainer.inventorySlots) {
            if (slot.inventory == player.inventory) continue;
            ItemStack holder = HeldSlots.getHolder(slot);
            if (holder != null) holders.add(holder);
        }
        int best = StorageTrinkets.firstAvailableDestination(holders, stack);
        return best < 0 ? null
            : holders.get(best)
                .getDisplayName();
    }

    /** Returns the display label of the currently active storage tab, or null when on player inventory. */
    public static String activeTabLabel(GuiContainer gui) {
        if (!isAccessoryActive(gui)) return null;
        return TABS.get(activeIndex)
            .label();
    }

    /** True only when (x, y) is over the switcher bar or vertical scrollbar (not the 3x9 accessory slot grid). */
    public static boolean coversControls(GuiContainer gui, int x, int y) {
        if (!hasTabs(gui)) return false;
        Geometry geo = geometryOf(gui);
        if (tabAt(geo, x, y) >= 0 || hScrollDirAt(geo, x, y) != 0) return true;
        return isAccessoryActive(gui) && activeMaxRowScroll() > 0
            && SlotCell.contains(geo.vScrollPanelX, geo.vScrollPanelY, VSCROLL_PANEL_W, VSCROLL_PANEL_H, x, y);
    }

    /** Returns the real slot index inside the active accessory at gui-relative (x, y), or -1. */
    public static int accessorySlotAt(GuiContainer gui, int x, int y) {
        if (!isAccessoryActive(gui)) return -1;
        Geometry geo = geometryOf(gui);
        if (!SlotCell.contains(geo.areaLeft, geo.areaTop, AREA_WIDTH, AREA_HEIGHT, x, y)) return -1;
        Slot holderSlot = TABS.get(activeIndex).holderSlot;
        ItemStack holder = HeldSlots.getHolder(holderSlot);
        if (holder == null) return -1;
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        int total = item.getContents(holder)
            .size();
        int offset = rowScroll * MAX_COLS;
        int visibleCount = Math.min(MAX_COLS * VISIBLE_ROWS, Math.max(0, total - offset));
        int[][] positions = layout(visibleCount, item.getColumns(holder), geo);
        for (int i = 0; i < positions.length; i++) {
            if (SlotCell.contains(positions[i][0] - 1, positions[i][1] - 1, SlotCell.SIZE, SlotCell.SIZE, x, y)) {
                return offset + i;
            }
        }
        return -1;
    }

    /** Executes a click on {@code place} inside the currently active accessory (used by Mouse Tweaks drag too). */
    public static boolean clickAccessorySlot(GuiContainer gui, int place, int button, boolean isQuick) {
        if (!isAccessoryActive(gui) || place < 0) return false;
        Slot holderSlot = TABS.get(activeIndex).holderSlot;
        if (holderSlot == null) return false;
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) return false;
        HeldSlots.click(player, holderSlot, place, button, isQuick);
        HeldSlots.send(holderSlot.slotNumber, place, button, isQuick);
        return true;
    }

    public static int activeIndex() {
        return activeIndex;
    }

    public static int tabCount() {
        return TABS.size();
    }

    public static int hScroll() {
        return hScroll;
    }

    public static boolean isDraggingScrollbar() {
        return draggingScrollbar;
    }

    public static boolean hasHorizontalOverflow() {
        return TABS.size() > MAX_VISIBLE_TABS;
    }

    public static boolean scrollHorizontal(int direction) {
        if (!hasHorizontalOverflow() || direction == 0) return false;
        int next = clampScroll(hScroll + Integer.signum(direction), TABS.size());
        if (next == hScroll) return false;
        hScroll = next;
        return true;
    }

    public static int rowScroll() {
        return rowScroll;
    }

    /** Selects an enabled tab programmatically (used by gamepad navigation and automated tests). */
    public static boolean selectTab(int index) {
        if (index < 0 || index >= TABS.size()
            || !TABS.get(index)
                .enabled())
            return false;
        activeIndex = index;
        rowScroll = 0;
        draggingScrollbar = false;
        ensureTabVisible(activeIndex);
        return true;
    }

    /** Cycles to the next enabled tab (wraps around). */
    public static boolean selectNext() {
        if (TABS.size() <= 1) return false;
        for (int step = 1; step <= TABS.size(); step++) {
            int candidate = (activeIndex + step) % TABS.size();
            if (TABS.get(candidate)
                .enabled()) {
                selectTab(candidate);
                playClick();
                return true;
            }
        }
        return false;
    }

    /** Cycles to the previous enabled tab (wraps around). */
    public static boolean selectPrevious() {
        if (TABS.size() <= 1) return false;
        for (int step = 1; step <= TABS.size(); step++) {
            int candidate = (activeIndex - step + TABS.size()) % TABS.size();
            if (TABS.get(candidate)
                .enabled()) {
                selectTab(candidate);
                playClick();
                return true;
            }
        }
        return false;
    }

    /** Scrolls the active multi-row satchel vertically ({@code delta > 0} = up, {@code delta < 0} = down). */
    public static boolean scrollRows(GuiContainer gui, int delta) {
        if (!isAccessoryActive(gui) || delta == 0) return false;
        int max = activeMaxRowScroll();
        if (max <= 0) return false;
        int next = Math.max(0, Math.min(max, rowScroll - Integer.signum(delta)));
        if (next == rowScroll) return false;
        rowScroll = next;
        return true;
    }

    /** Mouse wheel handler forwarded from {@code GuiContainerMixin}. */
    public static boolean scrollWheel(GuiContainer gui, int x, int y, int wheel) {
        if (!hasTabs(gui) || wheel == 0) return false;
        Geometry geo = geometryOf(gui);
        if (isAccessoryActive(gui) && (SlotCell.contains(geo.areaLeft, geo.areaTop, AREA_WIDTH, AREA_HEIGHT, x, y)
            || SlotCell.contains(geo.vScrollPanelX, geo.vScrollPanelY, VSCROLL_PANEL_W, VSCROLL_PANEL_H, x, y))) {
            return scrollRows(gui, wheel);
        }
        if (hasHorizontalOverflow() && y >= geo.barY
            && y < geo.barY + BTN_SIZE
            && x >= geo.barRight - 76
            && x <= geo.barRight + 2) {
            return scrollHorizontal(-wheel);
        }
        return false;
    }

    /**
     * Routes Shift+LMB / Mouse Tweaks quick-move from a visible player slot (such as the hotbar) directly into the
     * currently active storage accessory tab instead of vanilla's hidden 3x9 main inventory.
     */
    public static boolean quickMoveFrom(GuiContainer gui, Slot sourceSlot) {
        if (!isAccessoryActive(gui) || sourceSlot == null || !sourceSlot.getHasStack()) return false;
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null || sourceSlot.inventory != player.inventory) return false;
        // Only intercept visible player slots (hotbar 0..8, armor, etc.); hidden 3x9 slots aren't clickable anyway.
        int idx = sourceSlot.getSlotIndex();
        if (idx >= 9 && idx < 36) return false;
        Slot holderSlot = TABS.get(activeIndex).holderSlot;
        if (holderSlot == null) return false;
        HeldSlots.transferToHolder(player, sourceSlot, holderSlot);
        HeldSlots.sendTransfer(sourceSlot.slotNumber, holderSlot.slotNumber);
        return true;
    }

    /** Returns gui-relative [x, y] positions of currently visible accessory slots, or empty when on player tab. */
    public static int[][] activeSlotPositions(GuiContainer gui) {
        if (!isAccessoryActive(gui)) return new int[0][];
        Slot holderSlot = TABS.get(activeIndex).holderSlot;
        ItemStack holder = HeldSlots.getHolder(holderSlot);
        if (holder == null) return new int[0][];
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        int total = item.getContents(holder)
            .size();
        int visibleCount = Math.min(MAX_COLS * VISIBLE_ROWS, Math.max(0, total - rowScroll * MAX_COLS));
        return layout(visibleCount, item.getColumns(holder), geometryOf(gui));
    }

    /** Returns gui-relative [x, y, w, h, tabIndex] bounds for all visible enabled switcher buttons (for gamepad). */
    public static List<int[]> visibleEnabledButtonBounds(GuiContainer gui) {
        List<int[]> out = new ArrayList<>();
        if (!hasTabs(gui)) return out;
        Geometry geo = geometryOf(gui);
        boolean overflow = hasHorizontalOverflow();
        int visible = overflow ? MAX_VISIBLE_TABS - 1 : TABS.size();
        int startX = barStartX(geo, visible, overflow);
        for (int i = 0; i < visible && hScroll + i < TABS.size(); i++) {
            int idx = hScroll + i;
            if (!TABS.get(idx)
                .enabled()) continue;
            int bx = startX + i * (BTN_SIZE + BTN_GAP);
            out.add(new int[] { bx, geo.barY, BTN_SIZE, BTN_SIZE, idx });
        }
        return out;
    }

    /** Refreshes the list of storage switcher buttons dynamically from {@link StorageTrinkets}. */
    @SuppressWarnings("unchecked")
    public static void update(GuiContainer gui) {
        if (!isSupported(gui)) {
            if (currentGui != null) reset();
            return;
        }
        if (currentGui != gui) {
            currentGui = gui;
            activeIndex = 0;
            hScroll = 0;
            rowScroll = 0;
            draggingScrollbar = false;
        }
        Slot previousSlot = activeIndex > 0 && activeIndex < TABS.size() ? TABS.get(activeIndex).holderSlot : null;
        TABS.clear();
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) {
            activeIndex = 0;
            return;
        }

        List<Slot> wornSlots = new ArrayList<>();
        for (Slot slot : (List<Slot>) gui.inventorySlots.inventorySlots) {
            if (slot.inventory == player.inventory) continue;
            if (HeldSlots.getHolder(slot) != null) wornSlots.add(slot);
        }

        // Tab 0: Player main inventory (always enabled).
        TABS.add(new Tab(true, null, null, 0));

        // Dynamic tabs for every registered StorageSpec:
        // 0 worn -> 1 dimmed placeholder; 1 worn -> 1 active button; N worn -> N adjacent buttons (#1..#N).
        List<Slot> matched = new ArrayList<>();
        for (StorageSpec spec : StorageTrinkets.all()) {
            List<Slot> ofSpec = new ArrayList<>();
            for (Slot slot : wornSlots) {
                if (matched.contains(slot)) continue;
                if (spec.matches(slot.getStack())) {
                    ofSpec.add(slot);
                    matched.add(slot);
                }
            }
            if (ofSpec.isEmpty()) {
                TABS.add(new Tab(false, null, spec, 0));
            } else {
                boolean multiple = ofSpec.size() > 1;
                for (int i = 0; i < ofSpec.size(); i++) {
                    TABS.add(new Tab(false, ofSpec.get(i), spec, multiple ? i + 1 : 0));
                }
            }
        }

        for (Slot slot : wornSlots) {
            if (matched.contains(slot)) continue;
            TABS.add(new Tab(false, slot, StorageTrinkets.findFor(slot.getStack()), 0));
        }

        int nextActive = 0;
        if (previousSlot != null) {
            for (int i = 1; i < TABS.size(); i++) {
                if (TABS.get(i).holderSlot == previousSlot) {
                    nextActive = i;
                    break;
                }
            }
        }
        if (nextActive != activeIndex) {
            rowScroll = 0;
            draggingScrollbar = false;
        }
        activeIndex = nextActive;
        hScroll = clampScroll(hScroll, TABS.size());
        rowScroll = Math.max(0, Math.min(rowScroll, activeMaxRowScroll()));
    }

    public static boolean hasTabs(GuiContainer gui) {
        return gui == currentGui && !TABS.isEmpty();
    }

    public static boolean isAccessoryActive(GuiContainer gui) {
        return hasTabs(gui) && activeIndex > 0
            && activeIndex < TABS.size()
            && TABS.get(activeIndex)
                .enabled();
    }

    /** Hides vanilla main 3x9 player inventory slots (indices 9..35) while a worn accessory tab is active. */
    public static boolean hides(GuiContainer gui, Slot slot) {
        if (!isAccessoryActive(gui) || slot == null) return false;
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null || slot.inventory != player.inventory) return false;
        int idx = slot.getSlotIndex();
        return idx >= 9 && idx < 36;
    }

    /** Whether (x, y) relative to guiLeft/guiTop is inside the switcher bar, scrollbar, or active accessory grid. */
    public static boolean covers(GuiContainer gui, int x, int y) {
        if (!hasTabs(gui)) return false;
        Geometry geo = geometryOf(gui);
        if (tabAt(geo, x, y) >= 0 || hScrollDirAt(geo, x, y) != 0) return true;
        if (isAccessoryActive(gui)) {
            if (SlotCell.contains(geo.areaLeft, geo.areaTop, AREA_WIDTH, AREA_HEIGHT, x, y)) return true;
            if (activeMaxRowScroll() > 0
                && SlotCell.contains(geo.vScrollPanelX, geo.vScrollPanelY, VSCROLL_PANEL_W, VSCROLL_PANEL_H, x, y)) {
                return true;
            }
        }
        return false;
    }

    private static int barStartX(Geometry geo, int visible, boolean overflow) {
        int buttonsW = visible * BTN_SIZE + Math.max(0, visible - 1) * BTN_GAP;
        return overflow ? geo.barRight - ARROW_W - 2 - buttonsW : geo.barRight - buttonsW;
    }

    private static int tabAt(Geometry geo, int x, int y) {
        if (TABS.isEmpty()) return -1;
        boolean overflow = hasHorizontalOverflow();
        int visible = overflow ? MAX_VISIBLE_TABS - 1 : TABS.size();
        int startX = barStartX(geo, visible, overflow);
        for (int i = 0; i < visible && hScroll + i < TABS.size(); i++) {
            int bx = startX + i * (BTN_SIZE + BTN_GAP);
            if (SlotCell.contains(bx, geo.barY, BTN_SIZE, BTN_SIZE, x, y)) return hScroll + i;
        }
        return -1;
    }

    /** -1 = left arrow, +1 = right arrow, 0 = none. */
    private static int hScrollDirAt(Geometry geo, int x, int y) {
        if (!hasHorizontalOverflow()) return 0;
        int visible = MAX_VISIBLE_TABS - 1;
        int startX = barStartX(geo, visible, true);
        int leftX = startX - ARROW_W - 2;
        int rightX = geo.barRight - ARROW_W;
        if (SlotCell.contains(leftX, geo.barY, ARROW_W, BTN_SIZE, x, y)) return -1;
        if (SlotCell.contains(rightX, geo.barY, ARROW_W, BTN_SIZE, x, y)) return 1;
        return 0;
    }

    /** Handles clicks on switcher buttons, horizontal arrows, vertical scrollbar, and active accessory slots. */
    public static boolean click(GuiContainer gui, int x, int y, int button) {
        if (!hasTabs(gui)) return false;
        Geometry geo = geometryOf(gui);
        int dir = hScrollDirAt(geo, x, y);
        if (dir != 0) {
            if (button == 0 && scrollHorizontal(dir)) playClick();
            return true;
        }
        int tab = tabAt(geo, x, y);
        if (tab >= 0) {
            EntityPlayer player = Minecraft.getMinecraft().thePlayer;
            ItemStack carried = player == null ? null : player.inventory.getItemStack();
            Tab targetTab = TABS.get(tab);
            // Manual Drop-on-Icon: carrying a stack onto a storage button drops it directly into that specific storage!
            if (carried != null && !targetTab.isPlayer && targetTab.enabled() && (button == 0 || button == 1)) {
                boolean single = button == 1;
                if (HeldSlots.dropCarriedIntoHolder(player, targetTab.holderSlot, single)) {
                    HeldSlots.sendDropCarried(targetTab.holderSlot.slotNumber, single);
                    flashTab(tab);
                }
                return true;
            }
            if (button == 0 && targetTab.enabled()) {
                activeIndex = tab;
                rowScroll = 0;
                draggingScrollbar = false;
                playClick();
            }
            return true;
        }
        if (!isAccessoryActive(gui)) return false;

        int maxRows = activeMaxRowScroll();
        if (maxRows > 0
            && SlotCell.contains(geo.vScrollPanelX, geo.vScrollPanelY, VSCROLL_PANEL_W, VSCROLL_PANEL_H, x, y)) {
            if (button == 0) {
                draggingScrollbar = true;
                updateScrollFromY(geo, y, maxRows);
                playClick();
            }
            return true;
        }

        if (!SlotCell.contains(geo.areaLeft, geo.areaTop, AREA_WIDTH, AREA_HEIGHT, x, y)) return false;
        if (button > 1) return true;

        Slot holderSlot = TABS.get(activeIndex).holderSlot;
        ItemStack holder = HeldSlots.getHolder(holderSlot);
        if (holder == null) return true;
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        List<ItemStack> contents = item.getContents(holder);
        int offset = rowScroll * MAX_COLS;
        int visibleCount = Math.min(MAX_COLS * VISIBLE_ROWS, Math.max(0, contents.size() - offset));
        int[][] positions = layout(visibleCount, item.getColumns(holder), geo);
        for (int i = 0; i < positions.length; i++) {
            if (SlotCell.contains(positions[i][0] - 1, positions[i][1] - 1, SlotCell.SIZE, SlotCell.SIZE, x, y)) {
                EntityPlayer player = Minecraft.getMinecraft().thePlayer;
                boolean isQuick = GuiScreen.isShiftKeyDown();
                int actualPlace = offset + i;
                HeldSlots.click(player, holderSlot, actualPlace, button, isQuick);
                HeldSlots.send(holderSlot.slotNumber, actualPlace, button, isQuick);
                return true;
            }
        }
        return true;
    }

    /** Continuous smooth scrollbar dragging when holding LMB on the vertical scrollbar. */
    public static boolean drag(GuiContainer gui, int x, int y) {
        if (!draggingScrollbar || !isAccessoryActive(gui)) return false;
        int maxRows = activeMaxRowScroll();
        if (maxRows <= 0) {
            draggingScrollbar = false;
            return false;
        }
        updateScrollFromY(geometryOf(gui), y, maxRows);
        return true;
    }

    /** Ends vertical scrollbar drag on mouse release. */
    public static void release() {
        draggingScrollbar = false;
    }

    private static void updateScrollFromY(Geometry geo, int y, int maxRows) {
        float frac = Math.max(0.0F, Math.min(1.0F, (y - geo.vScrollTrackY) / (float) Math.max(1, VSCROLL_TRACK_H - 1)));
        rowScroll = Math.round(frac * maxRows);
    }

    /** Draws the horizontal switcher bar above the 3x9 slots and the active accessory grid + vertical scrollbar. */
    public static void draw(GuiContainer gui, int x, int y) {
        if (!hasTabs(gui)) return;
        Geometry geo = geometryOf(gui);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glColor4f(1, 1, 1, 1);

        drawSwitcherBar(geo, x, y);
        if (isAccessoryActive(gui)) drawAccessoryArea(gui, geo, x, y);

        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }

    private static void drawSwitcherBar(Geometry geo, int mouseX, int mouseY) {
        boolean overflow = hasHorizontalOverflow();
        int visible = overflow ? MAX_VISIBLE_TABS - 1 : TABS.size();
        int startX = barStartX(geo, visible, overflow);
        RenderItem renderItem = RenderItem.getInstance();

        if (overflow) {
            int leftX = startX - ARROW_W - 2;
            int rightX = geo.barRight - ARROW_W;
            drawHArrow(leftX, geo.barY, "<", hScroll > 0, mouseX, mouseY);
            drawHArrow(rightX, geo.barY, ">", hScroll + visible < TABS.size(), mouseX, mouseY);
        }

        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        ItemStack carried = player == null ? null : player.inventory.getItemStack();

        for (int i = 0; i < visible && hScroll + i < TABS.size(); i++) {
            int idx = hScroll + i;
            Tab tab = TABS.get(idx);
            int bx = startX + i * (BTN_SIZE + BTN_GAP);
            boolean flashing = isFlashing(idx);
            int by = geo.barY;
            boolean enabled = tab.enabled();
            boolean selected = idx == activeIndex;
            boolean hovered = SlotCell.contains(bx, geo.barY, BTN_SIZE, BTN_SIZE, mouseX, mouseY);

            int dropHighlight = 0; // 0 = none, 1 = green accepts, -1 = red rejects
            if (carried != null && !tab.isPlayer && hovered) {
                ItemStack holder = enabled ? HeldSlots.getHolder(tab.holderSlot) : null;
                boolean canDrop = holder != null && StorageTrinkets.hasRoom(holder, carried);
                dropHighlight = canDrop ? 1 : -1;
                Cursors.request(cursorForButton(canDrop));
            } else if (hovered) {
                Cursors.request(cursorForButton(enabled));
            }

            if (flashing) {
                // Subtle warm beige highlight for 0.1s when an item enters this storage (no bounce).
                Gui.drawRect(bx, by, bx + BTN_SIZE, by + BTN_SIZE, 0xFFB89E68);
                Gui.drawRect(bx + 1, by + 1, bx + BTN_SIZE - 1, by + BTN_SIZE - 1, 0xFFEEDBA8);
                Gui.drawRect(bx + 1, by + 1, bx + BTN_SIZE - 1, by + 2, 0xFFFFF3D4);
                Gui.drawRect(bx + 1, by + 1, bx + 2, by + BTN_SIZE - 1, 0xFFFFF3D4);
            } else {
                drawIconButton(bx, by, selected, enabled, hovered);
            }

            ItemStack icon = tab.icon();
            if (icon != null) {
                GL11.glPushMatrix();
                GL11.glEnable(GL11.GL_DEPTH_TEST);
                RenderHelper.enableGUIStandardItemLighting();
                GL11.glEnable(GL12.GL_RESCALE_NORMAL);
                GL11.glTranslatef(bx + 1.5F, by + 1.5F, 0.0F);
                GL11.glScalef(0.5F, 0.5F, 1.0F);
                renderItem.renderItemAndEffectIntoGUI(
                    Minecraft.getMinecraft().fontRenderer,
                    Minecraft.getMinecraft()
                        .getTextureManager(),
                    icon,
                    0,
                    0);
                GL11.glDisable(GL12.GL_RESCALE_NORMAL);
                RenderHelper.disableStandardItemLighting();
                GL11.glDisable(GL11.GL_DEPTH_TEST);
                GL11.glPopMatrix();

                if (!enabled) {
                    GL11.glDisable(GL11.GL_DEPTH_TEST);
                    GL11.glEnable(GL11.GL_BLEND);
                    Gui.drawRect(bx + 1, by + 1, bx + BTN_SIZE - 1, by + BTN_SIZE - 1, 0x998B8B8B);
                    GL11.glDisable(GL11.GL_BLEND);
                }
            }

            // Visual indicator for manual Drop-on-Icon acceptance (green = accepts, red = rejects/full).
            int ringColor = dropHighlight == 1 ? 0xFF55FF55 : (dropHighlight == -1 ? 0xFFFF5555 : 0);
            if (ringColor != 0) {
                Gui.drawRect(bx, by, bx + BTN_SIZE, by + 1, ringColor);
                Gui.drawRect(bx, by + BTN_SIZE - 1, bx + BTN_SIZE, by + BTN_SIZE, ringColor);
                Gui.drawRect(bx, by, bx + 1, by + BTN_SIZE, ringColor);
                Gui.drawRect(bx + BTN_SIZE - 1, by, bx + BTN_SIZE, by + BTN_SIZE, ringColor);
            }
        }
    }

    /** Crisp 11x11 vanilla-beveled icon button above the 3x9 inventory slots. */
    private static void drawIconButton(int x, int y, boolean selected, boolean enabled, boolean hovered) {
        if (selected) {
            Gui.drawRect(x, y, x + BTN_SIZE, y + BTN_SIZE, 0xFF373737);
            Gui.drawRect(x + 1, y + 1, x + BTN_SIZE - 1, y + BTN_SIZE - 1, 0xFFDADADA);
            Gui.drawRect(x + 1, y + 1, x + BTN_SIZE - 1, y + 2, 0xFFFFFFFF);
            Gui.drawRect(x + 1, y + 1, x + 2, y + BTN_SIZE - 1, 0xFFFFFFFF);
        } else if (enabled) {
            int fill = hovered ? 0xFFB8B8B8 : 0xFFA0A0A0;
            Gui.drawRect(x, y, x + BTN_SIZE, y + BTN_SIZE, 0xFF555555);
            Gui.drawRect(x + 1, y + 1, x + BTN_SIZE - 1, y + BTN_SIZE - 1, fill);
            Gui.drawRect(x + 1, y + 1, x + BTN_SIZE - 1, y + 2, hovered ? 0xFFE8E8E8 : 0xFFC8C8C8);
            Gui.drawRect(x + 1, y + 1, x + 2, y + BTN_SIZE - 1, hovered ? 0xFFE8E8E8 : 0xFFC8C8C8);
        } else {
            Gui.drawRect(x, y, x + BTN_SIZE, y + BTN_SIZE, 0xFF707070);
            Gui.drawRect(x + 1, y + 1, x + BTN_SIZE - 1, y + BTN_SIZE - 1, 0xFF9A9A9A);
            Gui.drawRect(x, y, x + BTN_SIZE - 1, y + 1, 0xFF606060);
            Gui.drawRect(x, y, x + 1, y + BTN_SIZE - 1, 0xFF606060);
            Gui.drawRect(x + 1, y + BTN_SIZE - 1, x + BTN_SIZE, y + BTN_SIZE, 0xFFD8D8D8);
            Gui.drawRect(x + BTN_SIZE - 1, y + 1, x + BTN_SIZE, y + BTN_SIZE, 0xFFD8D8D8);
        }
    }

    private static void drawHArrow(int x, int y, String glyph, boolean enabled, int mouseX, int mouseY) {
        boolean hovered = SlotCell.contains(x, y, ARROW_W, BTN_SIZE, mouseX, mouseY);
        if (hovered) Cursors.request(cursorForButton(enabled));
        Gui.drawRect(x, y, x + ARROW_W, y + BTN_SIZE, 0xFF555555);
        Gui.drawRect(x + 1, y + 1, x + ARROW_W - 1, y + BTN_SIZE - 1, enabled && hovered ? 0xFFB8B8B8 : 0xFF9A9A9A);
        Minecraft.getMinecraft().fontRenderer.drawString(glyph, x + 1, y + 2, enabled ? 0x202020 : 0x6E6E6E);
    }

    private static void drawAccessoryArea(GuiContainer gui, Geometry geo, int mouseX, int mouseY) {
        Slot holderSlot = TABS.get(activeIndex).holderSlot;
        ItemStack holder = HeldSlots.getHolder(holderSlot);
        if (holder == null) return;
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        List<ItemStack> contents = item.getContents(holder);
        int offset = rowScroll * MAX_COLS;
        int visibleCount = Math.min(MAX_COLS * VISIBLE_ROWS, Math.max(0, contents.size() - offset));
        int[][] positions = layout(visibleCount, item.getColumns(holder), geo);
        ItemStack example = item.getExample();
        SlotPanels.Screen screen = (SlotPanels.Screen) gui;

        // Cleanly mask the vanilla 3x9 slot area with the exact panel color.
        Gui.drawRect(geo.areaLeft, geo.areaTop, geo.areaLeft + AREA_WIDTH, geo.areaTop + AREA_HEIGHT, 0xFFC6C6C6);

        // Pass 1: draw crisp recessed 18x18 slot frames matching vanilla slots pixel-for-pixel.
        for (int[] pos : positions) {
            int x0 = pos[0] - 1;
            int y0 = pos[1] - 1;
            Gui.drawRect(x0, y0, x0 + 17, y0 + 1, 0xFF373737);
            Gui.drawRect(x0, y0, x0 + 1, y0 + 17, 0xFF373737);
            Gui.drawRect(x0 + 1, y0 + 17, x0 + 18, y0 + 18, 0xFFFFFFFF);
            Gui.drawRect(x0 + 17, y0 + 1, x0 + 18, y0 + 18, 0xFFFFFFFF);
            Gui.drawRect(x0 + 1, y0 + 1, x0 + 17, y0 + 17, 0xFF8B8B8B);
        }

        // Pass 2: draw empty outlines, items, and hover highlights.
        for (int i = 0; i < positions.length; i++) {
            int sx = positions[i][0];
            int sy = positions[i][1];
            GL11.glColor4f(1, 1, 1, 1);
            boolean hovered = !SlotPanels.isOpen(gui)
                && SlotCell.contains(sx - 1, sy - 1, SlotCell.SIZE, SlotCell.SIZE, mouseX, mouseY);
            if (hovered && ModernGui.hasWidgets()) {
                ModernGui.SLOT_BACK.draw(sx - 4, sy - 4, 24, 24);
                GL11.glDisable(GL11.GL_BLEND);
            }
            ItemStack content = contents.get(offset + i);
            if (content == null && example != null) {
                SlotOutline.draw(example, sx, sy);
            }
            if (content != null) {
                GL11.glEnable(GL11.GL_DEPTH_TEST);
                RenderHelper.enableGUIStandardItemLighting();
                GL11.glEnable(GL12.GL_RESCALE_NORMAL);
                screen.common$drawSlot(new TabContentSlot(offset + i, content, sx, sy));
                GL11.glDisable(GL12.GL_RESCALE_NORMAL);
                RenderHelper.disableStandardItemLighting();
                GL11.glDisable(GL11.GL_DEPTH_TEST);
            }
            if (hovered) {
                if (ModernGui.hasWidgets()) ModernGui.SLOT_FRONT.draw(sx - 4, sy - 4, 24, 24);
                else Gui.drawRect(sx, sy, sx + 16, sy + 16, 0x80FFFFFF);
            }
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glColor4f(1, 1, 1, 1);
        }

        int maxRows = maxRowScroll(contents.size());
        if (maxRows > 0) {
            drawVanillaScrollbarPanel(geo, maxRows, mouseX, mouseY);
        }
    }

    private static void drawVanillaScrollbarPanel(Geometry geo, int maxRows, int mouseX, int mouseY) {
        int left = geo.vScrollPanelX;
        int top = geo.vScrollPanelY;
        int right = left + VSCROLL_PANEL_W;
        int bottom = top + VSCROLL_PANEL_H;

        boolean overTrack = SlotCell
            .contains(geo.vScrollTrackX, geo.vScrollTrackY, VSCROLL_TRACK_W, VSCROLL_TRACK_H, mouseX, mouseY);
        if (draggingScrollbar || overTrack) {
            Cursors.request(cursorForScrollbar(draggingScrollbar));
        }

        // Outer black rounded silhouette
        Gui.drawRect(left, top, right - 2, top + 1, 0xFF000000);
        Gui.drawRect(right - 2, top + 1, right - 1, top + 2, 0xFF000000);
        Gui.drawRect(right - 1, top + 2, right, bottom - 2, 0xFF000000);
        Gui.drawRect(right - 2, bottom - 2, right - 1, bottom - 1, 0xFF000000);
        Gui.drawRect(left, bottom - 1, right - 2, bottom, 0xFF000000);

        // Seamless #C6C6C6 body merging into the inventory's right edge
        Gui.drawRect(left - 1, top + 1, right - 2, bottom - 1, 0xFFC6C6C6);
        Gui.drawRect(right - 2, top + 2, right - 1, bottom - 2, 0xFFC6C6C6);
        Gui.drawRect(left - 1, top + 1, right - 2, top + 2, 0xFFFFFFFF);
        Gui.drawRect(right - 3, top + 2, right - 2, top + 3, 0xFFFFFFFF);
        Gui.drawRect(left - 1, bottom - 2, right - 2, bottom - 1, 0xFF555555);
        Gui.drawRect(right - 2, top + 2, right - 1, bottom - 2, 0xFF555555);
        Gui.drawRect(right - 3, bottom - 3, right - 2, bottom - 2, 0xFF555555);

        // Recessed scrollbar well
        int tx = geo.vScrollTrackX;
        int ty = geo.vScrollTrackY;
        int tw = VSCROLL_TRACK_W;
        int th = VSCROLL_TRACK_H;
        Gui.drawRect(tx, ty, tx + tw - 1, ty + 1, 0xFF373737);
        Gui.drawRect(tx, ty, tx + 1, ty + th - 1, 0xFF373737);
        Gui.drawRect(tx + 1, ty + th - 1, tx + tw, ty + th, 0xFFFFFFFF);
        Gui.drawRect(tx + tw - 1, ty + 1, tx + tw, ty + th, 0xFFFFFFFF);
        Gui.drawRect(tx + 1, ty + 1, tx + tw - 1, ty + th - 1, 0xFF8B8B8B);

        // Vanilla-style raised grooved scroll thumb
        int totalRows = VISIBLE_ROWS + maxRows;
        int innerH = th - 2;
        int thumbH = Math.max(12, innerH * VISIBLE_ROWS / totalRows);
        int travel = innerH - thumbH;
        int thumbY = ty + 1 + (maxRows == 0 ? 0 : travel * rowScroll / maxRows);
        int thumbX = tx + 1;
        int thumbW = tw - 2;

        int thumbFace = draggingScrollbar ? 0xFFDADADA : 0xFFC6C6C6;
        Gui.drawRect(thumbX, thumbY, thumbX + thumbW, thumbY + thumbH, 0xFF555555);
        Gui.drawRect(thumbX, thumbY, thumbX + thumbW - 1, thumbY + thumbH - 1, thumbFace);
        Gui.drawRect(thumbX, thumbY, thumbX + thumbW - 1, thumbY + 1, 0xFFFFFFFF);
        Gui.drawRect(thumbX, thumbY, thumbX + 1, thumbY + thumbH - 1, 0xFFFFFFFF);

        int midY = thumbY + thumbH / 2;
        Gui.drawRect(thumbX + 2, midY - 2, thumbX + thumbW - 2, midY - 1, 0xFF7A7A7A);
        Gui.drawRect(thumbX + 2, midY, thumbX + thumbW - 2, midY + 1, 0xFF7A7A7A);
        Gui.drawRect(thumbX + 2, midY + 2, thumbX + thumbW - 2, midY + 3, 0xFF7A7A7A);
    }

    /** Draws tooltips for hovered switcher buttons or hovered items inside the active accessory grid. */
    public static void drawTooltip(GuiContainer gui, int x, int y) {
        if (!hasTabs(gui) || SlotPanels.isOpen(gui)
            || Minecraft.getMinecraft().thePlayer.inventory.getItemStack() != null) return;
        Geometry geo = geometryOf(gui);
        SlotPanels.Screen draws = (SlotPanels.Screen) gui;
        int screenX = x + draws.common$getLeft();
        int screenY = y + draws.common$getTop();

        int tab = tabAt(geo, x, y);
        if (tab >= 0) {
            draws.common$drawTextTooltip(
                TABS.get(tab)
                    .label(),
                screenX,
                screenY);
            return;
        }
        if (!isAccessoryActive(gui) || !SlotCell.contains(geo.areaLeft, geo.areaTop, AREA_WIDTH, AREA_HEIGHT, x, y)) {
            return;
        }
        Slot holderSlot = TABS.get(activeIndex).holderSlot;
        ItemStack holder = HeldSlots.getHolder(holderSlot);
        if (holder == null) return;
        IItemWithSlots item = (IItemWithSlots) holder.getItem();
        List<ItemStack> contents = item.getContents(holder);
        int offset = rowScroll * MAX_COLS;
        int visibleCount = Math.min(MAX_COLS * VISIBLE_ROWS, Math.max(0, contents.size() - offset));
        int[][] positions = layout(visibleCount, item.getColumns(holder), geo);
        for (int i = 0; i < positions.length; i++) {
            if (SlotCell.contains(positions[i][0] - 1, positions[i][1] - 1, SlotCell.SIZE, SlotCell.SIZE, x, y)) {
                ItemStack stack = contents.get(offset + i);
                if (stack != null) draws.common$drawItemTooltip(stack, screenX, screenY);
                return;
            }
        }
    }

    private static int activeMaxRowScroll() {
        if (activeIndex <= 0 || activeIndex >= TABS.size()) return 0;
        Slot holderSlot = TABS.get(activeIndex).holderSlot;
        if (holderSlot == null) return 0;
        ItemStack holder = HeldSlots.getHolder(holderSlot);
        if (holder == null) return 0;
        return maxRowScroll(
            ((IItemWithSlots) holder.getItem()).getContents(holder)
                .size());
    }

    private static void ensureTabVisible(int idx) {
        boolean overflow = hasHorizontalOverflow();
        int visible = overflow ? MAX_VISIBLE_TABS - 1 : MAX_VISIBLE_TABS;
        if (idx < hScroll) hScroll = idx;
        if (idx >= hScroll + visible) hScroll = idx - visible + 1;
        hScroll = clampScroll(hScroll, TABS.size());
    }

    private static void playClick() {
        Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
    }
}
