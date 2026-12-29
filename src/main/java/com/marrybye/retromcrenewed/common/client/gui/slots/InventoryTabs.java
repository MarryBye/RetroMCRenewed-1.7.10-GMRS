package com.marrybye.retromcrenewed.common.client.gui.slots;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.gui.Bevel;
import com.marrybye.retromcrenewed.common.client.gui.CursorType;
import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.common.client.gui.DrawnAreas;
import com.marrybye.retromcrenewed.common.client.gui.ItemIcon;
import com.marrybye.retromcrenewed.common.slots.ClickGoal;
import com.marrybye.retromcrenewed.common.slots.HeldSlotAction;
import com.marrybye.retromcrenewed.common.slots.HeldSlots;
import com.marrybye.retromcrenewed.common.slots.IItemWithSlots;
import com.marrybye.retromcrenewed.common.slots.PlayerSlots;
import com.marrybye.retromcrenewed.common.slots.StorageAction;
import com.marrybye.retromcrenewed.common.slots.StorageSpec;
import com.marrybye.retromcrenewed.common.slots.StorageTrinkets;
import com.marrybye.retromcrenewed.mixins.early.common.client.GuiScreenAccessor;

/**
 * Tabs above the main inventory, one for every kind of storage in {@link StorageTrinkets}. While one is open, its slots
 * are in the place of the main inventory. Positions are relative to the window of the screen.
 */
public final class InventoryTabs {

    /** @see #getButtons */
    public static final class Button {

        public final int x;
        public final int y;
        public final int width;
        /** The number of the tab or action, or the first tab after a click on an arrow. */
        final int target;
        public final boolean isEnabled;
        private final String arrow;
        /** A button of the storage that opens something else, or null. */
        private final StorageAction action;

        private Button(int x, int y, int width, int target, boolean isEnabled, String arrow, StorageAction action) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.target = target;
            this.isEnabled = isEnabled;
            this.arrow = arrow;
            this.action = action;
        }

        /** The same for as long as the button does the same. */
        public String getId() {
            return (this.action != null ? "action:" : isArrow() ? "arrow:" : "tab:") + this.target;
        }

        public boolean isArrow() {
            return this.arrow != null;
        }

        boolean isOver(int mouseX, int mouseY) {
            return SlotCell.contains(this.x, this.y, this.width, BUTTON, mouseX, mouseY);
        }
    }

    private static final class Tab {

        /** Null for the main inventory. */
        final StorageSpec spec;
        /** The slot that the server knows, or null if no such thing is worn. */
        final Slot holder;
        /** From 1 on if several of the same kind are worn, otherwise 0. */
        final int number;

        Tab(StorageSpec spec, Slot holder, int number) {
            this.spec = spec;
            this.holder = holder;
            this.number = number;
        }

        boolean isEnabled() {
            return this.spec == null || this.holder != null;
        }

        ItemStack getIcon() {
            return this.spec == null ? CHEST : this.spec.getIcon(this.holder == null ? null : this.holder.getStack());
        }

        List<ItemStack> getContents() {
            if (this.spec != null) return ((IItemWithSlots) this.holder.getStack()
                .getItem()).getContents(this.holder.getStack());
            return Arrays.asList(getPlayer().inventory.mainInventory)
                .subList(InventoryPlayer.getHotbarSize(), getPlayer().inventory.mainInventory.length);
        }

        String getName() {
            if (this.spec == null) return StatCollector.translateToLocal("container.inventory");
            if (this.holder == null) return this.spec.getName() + " ("
                + StatCollector.translateToLocal("retromcrenewed.inventory.tab.not_equipped")
                + ")";
            String name = this.holder.getStack()
                .getDisplayName();
            return this.number > 0 ? name + " #" + this.number : name;
        }
    }

    public static final int BUTTON = 11;
    private static final int GAP = 2;
    private static final int ARROW = 7;
    private static final int SCROLL_WIDTH = 16;
    private static final int SCROLL_HEIGHT = 58;
    private static final int GROOVE_WIDTH = 10;
    private static final int GROOVE_HEIGHT = 50;
    private static final int SHORTEST_HANDLE = 12;
    private static final int ACCEPTS = 0xFF55FF55;
    private static final int REJECTS = 0xFFFF5555;
    private static final int DISABLED_ICON = 0x998B8B8B;

    private static final ItemStack CHEST = new ItemStack(Blocks.chest);
    private static final Tab MAIN = new Tab(null, null, 0);

    private static final List<Tab> TABS = new ArrayList<>();
    private static GuiContainer screen;
    /** Those of the screen that show the inventory of the player. */
    private static Set<Slot> own = Collections.emptySet();
    private static StorageTabsLayout layout;
    private static BooleanSupplier isInAllScreens = () -> true;
    private static int active;
    private static int firstTab;
    private static int firstRow;
    private static boolean isScrolling;
    /** The next inventory opens with a storage. */
    private static boolean startsWithStorage;
    /** By the slot with the storage, null for the main inventory. */
    private static final Map<Slot, PageLight> LIGHTS = new HashMap<>();

    private InventoryTabs() {}

    private static EntityPlayer getPlayer() {
        return Minecraft.getMinecraft().thePlayer;
    }

    /** By the slots that the screen shows, so it needs to know nothing of the screens of other mods. */
    private static StorageTabsLayout findLayout(GuiContainer gui) {
        if (gui instanceof GuiContainerCreative) return RealSlots.isCatalogue(gui) ? null : StorageTabsLayout.CREATIVE;
        if (!isInAllScreens.getAsBoolean() && !(gui instanceof GuiInventory)) return null;
        List<int[]> main = new ArrayList<>();
        List<int[]> taken = new ArrayList<>();
        for (Slot slot : (List<Slot>) gui.inventorySlots.inventorySlots) {
            if (!RealSlots.isShown(slot)) continue;
            if (isInMain(gui, slot)) main.add(new int[] { slot.xDisplayPosition, slot.yDisplayPosition });
            else taken
                .add(new int[] { slot.xDisplayPosition - 1, slot.yDisplayPosition - 1, SlotCell.SIZE, SlotCell.SIZE });
        }
        if (main.isEmpty()) return null;
        SlotPanels.Screen window = (SlotPanels.Screen) gui;
        for (GuiButton button : ((GuiScreenAccessor) gui).retromc$getButtons()) {
            if (button.visible) taken.add(
                new int[] { button.xPosition - window.common$getLeft(), button.yPosition - window.common$getTop(),
                    button.width, button.height });
        }
        // Tanks, buttons and texts of mods are no slots, but have to stay visible as well.
        for (Rectangle area : DrawnAreas.getWidgets(gui)) taken.add(
            new int[] { area.x - window.common$getLeft(), area.y - window.common$getTop(), area.width, area.height });
        return StorageTabsLayout.find(main, taken, getBarWidth(), window.common$getWidth());
    }

    private static int getBarWidth() {
        int shown = StorageTabsLayout.countShownTabs(TABS.size());
        return shown * (BUTTON + GAP) - GAP + (shown < TABS.size() ? 2 * (ARROW + GAP) : 0);
    }

    /** Whether also chests, machines and all other screens with the inventory of the player have the tabs. */
    public static void setInAllScreens(BooleanSupplier inAllScreens) {
        isInAllScreens = inAllScreens;
    }

    /** Whether something else than the inventory of the player is open, into which items can be moved. */
    private static boolean isContainer(GuiContainer gui) {
        return !(gui instanceof GuiInventory) && !(gui instanceof GuiContainerCreative);
    }

    /** Before each frame. */
    public static void update(GuiContainer gui) {
        Slot opened = gui == screen && active > 0 ? TABS.get(active).holder : null;
        if (gui != screen) {
            firstTab = 0;
            LIGHTS.clear();
        }
        TABS.clear();
        TABS.add(MAIN);
        List<Slot> worn = HeldSlots.getWorn(getPlayer());
        for (StorageSpec spec : StorageTrinkets.all()) addTabs(spec, worn);
        own = PlayerSlots.find(getPlayer(), RealSlots.getContainer(gui));
        layout = findLayout(gui);
        screen = layout == null ? null : gui;
        if (layout == null) {
            TABS.clear();
            select(0);
            return;
        }
        int now = 0;
        for (int i = 1; i < TABS.size(); i++) if (opened != null && TABS.get(i).holder == opened) now = i;
        if (now != active) select(now);
        if (startsWithStorage) select(findStorage());
        startsWithStorage = false;
        firstTab = StorageTabsLayout.clampFirstTab(firstTab, TABS.size());
        firstRow = Math.min(firstRow, countHiddenRows());
        updateLights();
    }

    private static void updateLights() {
        long now = Minecraft.getSystemTime();
        LIGHTS.keySet()
            .removeIf(
                holder -> TABS.stream()
                    .noneMatch(tab -> tab.holder == holder));
        for (int i = 0; i < TABS.size(); i++) {
            Tab tab = TABS.get(i);
            if (tab.isEnabled()) LIGHTS.computeIfAbsent(tab.holder, holder -> new PageLight())
                .update(tab.getContents(), i == active, now);
        }
    }

    private static void addTabs(StorageSpec spec, List<Slot> worn) {
        List<Slot> same = new ArrayList<>();
        for (Slot slot : worn) if (spec.matches(slot.getStack())) same.add(slot);
        if (same.isEmpty()) TABS.add(new Tab(spec, null, 0));
        for (Slot slot : same) TABS.add(new Tab(spec, slot, same.size() > 1 ? same.indexOf(slot) + 1 : 0));
    }

    public static boolean hasTabs(GuiContainer gui) {
        return gui == screen && !TABS.isEmpty();
    }

    /** Whether the slots of a storage are shown instead of the main inventory. */
    public static boolean isStorageOpen(GuiContainer gui) {
        return getOpen(gui) != null;
    }

    /** The name of the open storage, or null. */
    public static String getOpenName(GuiContainer gui) {
        return isStorageOpen(gui) ? TABS.get(active)
            .getName() : null;
    }

    private static Slot getOpen(GuiContainer gui) {
        if (!hasTabs(gui) || active == 0) return null;
        Slot holder = TABS.get(active).holder;
        return HeldSlots.getHolder(holder) == null ? null : holder;
    }

    private static void select(int tab) {
        active = tab;
        firstRow = 0;
        isScrolling = false;
        int shown = StorageTabsLayout.countShownTabs(TABS.size());
        if (tab < firstTab) firstTab = tab;
        else if (tab >= firstTab + shown) firstTab = tab - shown + 1;
    }

    /** Opens the tab if there is something to open. */
    public static void open(int tab) {
        if (tab >= TABS.size() || !TABS.get(tab)
            .isEnabled()) return;
        select(tab);
        playClick();
    }

    /** The next inventory shows what {@link #openStorage} opens. */
    public static void openStorageNext() {
        startsWithStorage = true;
    }

    /** Opens the worn storage that takes most kinds of items. */
    public static void openStorage() {
        open(findStorage());
    }

    private static int findStorage() {
        int found = 0;
        for (int i = 1; i < TABS.size(); i++) {
            Tab tab = TABS.get(i);
            if (tab.isEnabled() && (found == 0 || tab.spec.getPriority() < TABS.get(found).spec.getPriority()))
                found = i;
        }
        return found;
    }

    /** Opens the next tab that can be opened, or with -1 the one before. */
    public static void openNext(int direction) {
        for (int i = 1; i < TABS.size(); i++) {
            int tab = Math.floorMod(active + i * direction, TABS.size());
            if (!TABS.get(tab)
                .isEnabled()) continue;
            open(tab);
            return;
        }
    }

    /** Whether the main inventory is below the slots of a storage. */
    public static boolean hides(GuiContainer gui, Slot slot) {
        return isStorageOpen(gui) && isInMain(gui, slot);
    }

    private static boolean isInMain(GuiContainer gui, Slot slot) {
        Slot real = RealSlots.find(gui, slot);
        return real != null && own.contains(real) && PlayerSlots.isAboveHotbar(real);
    }

    /** The buttons from left to right. */
    public static List<Button> getButtons(GuiContainer gui) {
        if (!hasTabs(gui)) return Collections.emptyList();
        int shown = StorageTabsLayout.countShownTabs(TABS.size());
        boolean hasArrows = shown < TABS.size();
        int x = layout.barRight - getBarWidth() + (hasArrows ? ARROW + GAP : 0);
        List<Button> buttons = new ArrayList<>();
        if (hasArrows) buttons.add(createArrow(x - ARROW - GAP, firstTab - 1, "<"));
        for (int tab = firstTab; tab < firstTab + shown; tab++) {
            buttons.add(
                new Button(
                    x,
                    layout.barTop,
                    BUTTON,
                    tab,
                    TABS.get(tab)
                        .isEnabled(),
                    null,
                    null));
            x += BUTTON + GAP;
        }
        if (hasArrows) buttons.add(createArrow(x, firstTab + 1, ">"));
        addActions(buttons);
        return buttons;
    }

    /** Beside the window, because the room above the inventory is only enough for the tabs. */
    private static void addActions(List<Button> buttons) {
        int y = layout.top;
        int number = 0;
        for (Tab tab : TABS) {
            if (tab.holder == null || !tab.holder.getHasStack()) continue;
            for (StorageAction action : tab.spec.getActions(tab.holder.getStack())) {
                buttons.add(new Button(-BUTTON - GAP, y, BUTTON, number++, true, null, action));
                y += BUTTON + GAP;
            }
        }
    }

    private static Button createArrow(int x, int target, String arrow) {
        boolean isEnabled = StorageTabsLayout.clampFirstTab(target, TABS.size()) == target;
        return new Button(x, layout.barTop, ARROW, target, isEnabled, arrow, null);
    }

    private static Button findButton(GuiContainer gui, int x, int y) {
        for (Button button : getButtons(gui)) if (button.isOver(x, y)) return button;
        return null;
    }

    /** The slots of the open storage that are visible now. */
    public static List<SlotCell> getCells(GuiContainer gui) {
        Slot holder = getOpen(gui);
        if (holder == null) return Collections.emptyList();
        int most = StorageTabsLayout.COLUMNS * StorageTabsLayout.ROWS;
        int count = Math.min(most, countSlots(holder));
        int columns = ((IItemWithSlots) holder.getStack()
            .getItem()).getColumns(holder.getStack());
        return HeldSlotCell.create(holder, firstRow * StorageTabsLayout.COLUMNS, most, layout.center(count, columns));
    }

    private static int countSlots(Slot holder) {
        return ((IItemWithSlots) holder.getStack()
            .getItem()).getContents(holder.getStack())
                .size();
    }

    private static SlotCell findCell(GuiContainer gui, int x, int y) {
        for (SlotCell cell : getCells(gui)) if (cell.isOver(x, y)) return cell;
        return null;
    }

    /** The number of the slot of the open storage at this place, or -1. */
    public static int findPlace(GuiContainer gui, int x, int y) {
        return findCell(gui, x, y) instanceof HeldSlotCell cell ? cell.getPlace() : -1;
    }

    public static void clickPlace(GuiContainer gui, int place, int button, ClickGoal goal) {
        Slot holder = getOpen(gui);
        if (holder != null) RealSlots.run(gui, HeldSlotAction.click(holder, place, button, getGoal(gui, goal)));
    }

    /** Where a chest is open, things go there out of a bag instead of into the hotbar. */
    static ClickGoal getGoal(GuiContainer gui, ClickGoal goal) {
        return goal == ClickGoal.HOTBAR && isContainer(gui) ? ClickGoal.CONTAINER : goal;
    }

    /** Puts what is in the slot of any screen into the best of the worn storages. */
    public static boolean stow(GuiContainer gui, Slot source) {
        Slot real = source == null || !source.getHasStack() ? null : RealSlots.find(gui, source);
        Slot destination = real == null ? null : HeldSlots.findDestination(getPlayer(), real.getStack());
        return destination != null && RealSlots.run(gui, HeldSlotAction.stow(real));
    }

    /** What is moved quickly goes into the open storage, not into the inventory that it hides. */
    public static boolean quickMove(GuiContainer gui, Slot source) {
        Slot holder = getOpen(gui);
        Slot real = holder == null || source == null || !source.getHasStack() ? null : RealSlots.find(gui, source);
        if (real == null || isInMain(gui, source)) return false;
        // Out of a chest into the bag; what is in the hotbar goes into the chest as always.
        if (isContainer(gui) == own.contains(real)) return false;
        RealSlots.run(gui, HeldSlotAction.transfer(real, holder));
        return true;
    }

    private static int countHiddenRows() {
        Slot holder = getOpen(screen);
        return holder == null ? 0 : StorageTabsLayout.countHiddenRows(countSlots(holder));
    }

    private static boolean isOverScrollBar(int x, int y) {
        return countHiddenRows() > 0
            && SlotCell.contains(layout.scrollLeft, layout.scrollTop, SCROLL_WIDTH, SCROLL_HEIGHT, x, y);
    }

    private static boolean isOverSlots(GuiContainer gui, int x, int y) {
        return isStorageOpen(gui) && SlotCell.contains(layout.left, layout.top, layout.width, layout.height, x, y);
    }

    /** Whether the buttons or the scroll bar are here. */
    public static boolean coversControls(GuiContainer gui, int x, int y) {
        return hasTabs(gui) && (isScrolling || findButton(gui, x, y) != null || isOverScrollBar(x, y));
    }

    public static boolean covers(GuiContainer gui, int x, int y) {
        return coversControls(gui, x, y) || isOverSlots(gui, x, y);
    }

    public static boolean click(GuiContainer gui, int x, int y, int button) {
        if (!covers(gui, x, y)) return false;
        Button over = findButton(gui, x, y);
        SlotCell cell = findCell(gui, x, y);
        if (over != null) press(gui, over, button);
        else if (cell != null) cell.click(gui, x, y, button);
        else if (button == 0 && isOverScrollBar(x, y)) {
            isScrolling = true;
            drag(gui, y);
            playClick();
        }
        return true;
    }

    private static void press(GuiContainer gui, Button over, int button) {
        if (!over.isEnabled || button > 1) return;
        if (over.action != null) {
            // Another window throws away what the mouse holds.
            if (getPlayer().inventory.getItemStack() != null) return;
            over.action.run();
            playClick();
            return;
        }
        if (over.isArrow()) {
            firstTab = over.target;
            playClick();
            return;
        }
        Slot holder = TABS.get(over.target).holder;
        if (holder != null && getPlayer().inventory.getItemStack() != null) {
            RealSlots.run(gui, HeldSlotAction.put(holder, button));
        } else if (button == 0) open(over.target);
    }

    public static boolean drag(GuiContainer gui, int y) {
        if (!isScrolling || !hasTabs(gui)) return false;
        float part = (y - layout.scrollTop - 4) / (float) GROOVE_HEIGHT;
        firstRow = Math.round(Math.max(0, Math.min(1, part)) * countHiddenRows());
        return true;
    }

    public static void release() {
        isScrolling = false;
    }

    /** @param amount above 0 for up */
    public static void scrollRows(int amount) {
        firstRow = Math.max(0, Math.min(countHiddenRows(), firstRow - Integer.signum(amount)));
    }

    public static void scroll(GuiContainer gui, int x, int y, int amount) {
        if (!hasTabs(gui)) return;
        if (isOverSlots(gui, x, y) || isOverScrollBar(x, y)) scrollRows(amount);
        else if (findButton(gui, x, y) != null)
            firstTab = StorageTabsLayout.clampFirstTab(firstTab - Integer.signum(amount), TABS.size());
    }

    public static void draw(GuiContainer gui, int x, int y) {
        if (!hasTabs(gui)) return;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glColor4f(1, 1, 1, 1);
        for (Button button : getButtons(gui)) {
            if (button.isArrow()) drawArrow(button, x, y);
            else if (button.action != null) drawAction(button, x, y);
            else drawTab(button, TABS.get(button.target), x, y);
        }
        if (isStorageOpen(gui)) {
            GL11.glColor4f(1, 1, 1, 1);
            WindowPanel.drawSurface(layout.left, layout.top, layout.width, layout.height);
            List<SlotCell> cells = getCells(gui);
            for (SlotCell cell : cells) WindowPanel.drawSlot(gui, cell.getX() - 1, cell.getY() - 1);
            for (SlotCell cell : cells)
                SlotPanels.drawCell((SlotPanels.Screen) gui, cell, !SlotPanels.isOpen(gui), x, y);
            if (countHiddenRows() > 0) drawScrollBar(gui, x, y);
        }
        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }

    private static void drawArrow(Button button, int x, int y) {
        boolean isOver = button.isOver(x, y);
        if (isOver) Cursors.requestClickable(button.isEnabled);
        (isOver && button.isEnabled ? Bevel.BUTTON_HOVERED : Bevel.BUTTON).draw(button.x, button.y, ARROW, BUTTON);
        Minecraft.getMinecraft().fontRenderer
            .drawString(button.arrow, button.x + 1, button.y + 2, button.isEnabled ? 0x202020 : 0x6E6E6E);
    }

    private static void drawAction(Button button, int x, int y) {
        boolean isOver = button.isOver(x, y);
        if (isOver) Cursors.requestClickable(getPlayer().inventory.getItemStack() == null);
        (isOver ? Bevel.BUTTON_HOVERED : Bevel.BUTTON).draw(button.x, button.y, BUTTON, BUTTON);
        drawIcon(button.action.getIcon(), button.x + 1.5F, button.y + 1.5F);
    }

    private static void drawTab(Button button, Tab tab, int x, int y) {
        boolean isOver = button.isOver(x, y);
        ItemStack carried = getPlayer().inventory.getItemStack();
        boolean isDropping = isOver && carried != null && tab.spec != null;
        boolean isUsable = isDropping ? tab.holder != null && StorageTrinkets.hasRoom(tab.holder.getStack(), carried)
            : button.isEnabled;
        if (isOver) Cursors.requestClickable(isUsable);
        Bevel bevel = Bevel.BUTTON;
        if (!button.isEnabled) bevel = Bevel.BUTTON_DISABLED;
        else if (LIGHTS.containsKey(tab.holder) && LIGHTS.get(tab.holder)
            .isLit(Minecraft.getSystemTime())) bevel = Bevel.BUTTON_LIT;
        else if (button.target == active) bevel = Bevel.BUTTON_SELECTED;
        else if (isOver) bevel = Bevel.BUTTON_HOVERED;
        bevel.draw(button.x, button.y, BUTTON, BUTTON);
        drawIcon(tab.getIcon(), button.x + 1.5F, button.y + 1.5F);
        if (!button.isEnabled)
            Gui.drawRect(button.x + 1, button.y + 1, button.x + BUTTON - 1, button.y + BUTTON - 1, DISABLED_ICON);
        if (isDropping) Bevel.drawOutline(button.x, button.y, BUTTON, BUTTON, isUsable ? ACCEPTS : REJECTS);
    }

    /** Half as large as in a slot. */
    private static void drawIcon(ItemStack icon, float x, float y) {
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, 0);
        GL11.glScalef(0.5F, 0.5F, 1);
        ItemIcon.draw(icon, 0, 0);
        GL11.glPopMatrix();
    }

    private static void drawScrollBar(GuiContainer gui, int mouseX, int mouseY) {
        if (isScrolling) Cursors.request(CursorType.RESIZE_NS);
        else if (isOverScrollBar(mouseX, mouseY)) Cursors.requestClickable(true);
        WindowPanel.drawRight(gui, layout.scrollLeft, layout.scrollTop, SCROLL_WIDTH, SCROLL_HEIGHT);
        int x = layout.scrollLeft + 1;
        int y = layout.scrollTop + 4;
        Bevel.SLOT.draw(x, y, GROOVE_WIDTH, GROOVE_HEIGHT);
        int rows = countHiddenRows();
        int room = GROOVE_HEIGHT - 2;
        int height = Math.max(SHORTEST_HANDLE, room * StorageTabsLayout.ROWS / (StorageTabsLayout.ROWS + rows));
        int top = y + 1 + (room - height) * firstRow / rows;
        (isScrolling ? Bevel.RAISED_LIGHT : Bevel.RAISED).draw(x + 1, top, GROOVE_WIDTH - 2, height);
    }

    public static void drawTooltip(GuiContainer gui, int x, int y) {
        if (!hasTabs(gui) || SlotPanels.isOpen(gui) || getPlayer().inventory.getItemStack() != null) return;
        SlotPanels.Screen draws = (SlotPanels.Screen) gui;
        int screenX = x + draws.common$getLeft();
        int screenY = y + draws.common$getTop();
        Button button = findButton(gui, x, y);
        SlotCell cell = findCell(gui, x, y);
        if (button != null && !button.isArrow()) draws.common$drawTextTooltip(
            button.action != null ? button.action.getIcon()
                .getDisplayName()
                : TABS.get(button.target)
                    .getName(),
            screenX,
            screenY);
        else if (cell != null && cell.getTooltip(x, y) != null)
            draws.common$drawTextTooltip(cell.getTooltip(x, y), screenX, screenY);
        else if (cell != null && cell.getDescribed() != null)
            draws.common$drawItemTooltip(cell.getDescribed(), screenX, screenY);
    }

    private static void playClick() {
        Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
    }
}
