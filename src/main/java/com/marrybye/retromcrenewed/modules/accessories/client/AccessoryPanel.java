package com.marrybye.retromcrenewed.modules.accessories.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.common.client.gui.CursorType;
import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.common.client.gui.GuiSprite;
import com.marrybye.retromcrenewed.common.client.gui.ModernGui;
import com.marrybye.retromcrenewed.modules.accessories.AccessoryItems;
import com.marrybye.retromcrenewed.modules.accessories.BodyPart;
import com.marrybye.retromcrenewed.modules.accessories.PlayerAccessories;
import com.marrybye.retromcrenewed.modules.accessories.SlotAccessory;
import com.marrybye.retromcrenewed.modules.accessories.network.AccessoriesNetwork;
import com.marrybye.retromcrenewed.modules.accessories.network.HidePlace;

/**
 * Opens over a slot for armour while the mouse is there: cosmetic armour on its left, accessories of that part of the
 * body on its right. The slots are those of the container all the time and only get a place here.
 */
public final class AccessoryPanel {

    /** What the mixin gives of the screen. */
    public interface Screen {

        void accessories$drawSlot(Slot slot);
    }

    private static final class Cell {

        /** The slot as this screen shows it. */
        final Slot shown;
        /** One of ours, or null for the armour. */
        final SlotAccessory accessory;
        final int place;
        final boolean hasEye;

        Cell(Slot shown, SlotAccessory accessory, int place, boolean hasEye) {
            this.shown = shown;
            this.accessory = accessory;
            this.place = place;
            this.hasEye = hasEye;
        }

        boolean isOver(int x, int y) {
            return contains(this.shown.xDisplayPosition - 1, this.shown.yDisplayPosition - 1, SIZE, SIZE, x, y);
        }

        boolean isOverEye(int x, int y) {
            return this.hasEye && this.shown.getHasStack()
                && contains(getEyeX(), getEyeY(), EYE_WIDTH, EYE_HEIGHT, x, y);
        }

        int getEyeX() {
            return this.shown.xDisplayPosition + 17 - EYE_WIDTH;
        }

        int getEyeY() {
            return this.shown.yDisplayPosition - 1;
        }
    }

    private static final int FIRST_ARMOR = 5;
    private static final int SIZE = 18;
    private static final int BORDER = 4;
    private static final int COLUMNS = 4;
    private static final int EYE_WIDTH = 9;
    private static final int EYE_HEIGHT = 7;
    private static final int WINDOW_WIDTH = 176;
    private static final int WINDOW_HEIGHT = 166;
    /** The slot in the picture of the window from which the cells are copied. */
    private static final int CELL_U = 7;
    private static final int CELL_V = 83;
    /** Slots are grey, so this makes the example in an empty one a shadow. */
    private static final int SHADE = 0xB08B8B8B;

    private static final ResourceLocation WINDOW = new ResourceLocation(
        "retromcrenewed",
        "textures/gui/container/inventory.png");
    private static final GuiSprite SHOWN = GuiSprite.own("container/shown", EYE_WIDTH, EYE_HEIGHT, 0);
    private static final GuiSprite HIDDEN = GuiSprite.own("container/hidden", EYE_WIDTH, EYE_HEIGHT, 0);
    private static final RenderItem ITEMS = new RenderItem();

    private static GuiContainer screen;
    private static BodyPart part;
    private static final List<Cell> CELLS = new ArrayList<>();
    private static int left;
    private static int top;
    private static int right;
    private static int bottom;
    private static boolean isDrawing;

    private AccessoryPanel() {}

    private static boolean contains(int left, int top, int width, int height, int x, int y) {
        return x >= left && x < left + width && y >= top && y < top + height;
    }

    private static boolean isInventory(GuiContainer gui) {
        return gui instanceof GuiInventory || gui instanceof GuiContainerCreative creative
            && creative.func_147056_g() == CreativeTabs.tabInventory.getTabIndex();
    }

    public static boolean isOpen(GuiContainer gui) {
        return part != null && screen == gui;
    }

    public static void close() {
        for (Cell cell : CELLS) {
            if (cell.accessory == null) continue;
            cell.shown.xDisplayPosition = SlotAccessory.NOWHERE;
            cell.shown.yDisplayPosition = SlotAccessory.NOWHERE;
        }
        CELLS.clear();
        part = null;
        screen = null;
    }

    /** Before each frame. The mouse is relative to the window from here on. */
    public static void update(GuiContainer gui, int x, int y) {
        place(gui, x, y);
        Cursors.setCovered(isOpen(gui));
    }

    private static void place(GuiContainer gui, int x, int y) {
        if (part != null
            && (screen != gui || !isInventory(gui) || !contains(left, top, right - left, bottom - top, x, y))) close();
        if (!isInventory(gui)) return;
        if (part != null) {
            // A belt that was put on brings a new slot.
            open(gui, part);
            return;
        }
        for (BodyPart other : BodyPart.values()) {
            Slot armor = (Slot) gui.inventorySlots.inventorySlots.get(FIRST_ARMOR + other.ordinal());
            if (contains(armor.xDisplayPosition - 1, armor.yDisplayPosition - 1, SIZE, SIZE, x, y)) open(gui, other);
        }
    }

    private static void open(GuiContainer gui, BodyPart wanted) {
        close();
        List<Slot> shown = gui.inventorySlots.inventorySlots;
        List<Slot> slots = Minecraft.getMinecraft().thePlayer.inventoryContainer.inventorySlots;
        Slot armor = shown.get(FIRST_ARMOR + wanted.ordinal());
        int x = armor.xDisplayPosition;
        int y = armor.yDisplayPosition;
        int accessories = 0;
        boolean hasCosmetic = false;
        for (int i = 0; i < slots.size() && i < shown.size(); i++) {
            if (!(slots.get(i) instanceof SlotAccessory slot) || !slot.isAvailable() || slot.getPart() != wanted)
                continue;
            Cell cell = new Cell(shown.get(i), slot, slot.place, slot.canHide());
            if (slot.isCosmetic()) {
                hasCosmetic = true;
                cell.shown.xDisplayPosition = x - SIZE;
                cell.shown.yDisplayPosition = y;
            } else {
                cell.shown.xDisplayPosition = x + SIZE * (1 + accessories % COLUMNS);
                cell.shown.yDisplayPosition = y + SIZE * (accessories / COLUMNS);
                accessories++;
            }
            CELLS.add(cell);
        }
        if (CELLS.isEmpty()) return;
        CELLS.add(new Cell(armor, null, wanted.ordinal(), true));
        screen = gui;
        part = wanted;
        int columns = 1 + Math.min(accessories, COLUMNS);
        int rows = Math.max(1, (accessories + COLUMNS - 1) / COLUMNS);
        left = x - 1 - BORDER - (hasCosmetic ? SIZE : 0);
        top = y - 1 - BORDER;
        right = x - 1 + columns * SIZE + BORDER;
        bottom = y - 1 + rows * SIZE + BORDER;
    }

    /** Whether the panel decides about the mouse here, and not what is below it. */
    public static boolean covers(GuiContainer gui, int x, int y) {
        return isOpen(gui) && contains(left, top, right - left, bottom - top, x, y);
    }

    private static Cell find(Slot slot) {
        for (Cell cell : CELLS) if (cell.shown == slot) return cell;
        return null;
    }

    public static boolean isOver(Slot slot, int x, int y) {
        Cell cell = find(slot);
        return cell != null && cell.isOver(x, y) && !cell.isOverEye(x, y);
    }

    /** The slots of the panel wait until it is drawn. */
    public static boolean delays(GuiContainer gui, Slot slot) {
        return isOpen(gui) && !isDrawing && find(slot) != null;
    }

    /** @return whether the click was one on an eye */
    public static boolean click(GuiContainer gui, int x, int y) {
        if (!isOpen(gui)) return false;
        for (Cell cell : CELLS) {
            if (!cell.isOverEye(x, y)) continue;
            Minecraft mc = Minecraft.getMinecraft();
            PlayerAccessories accessories = PlayerAccessories.get(mc.thePlayer);
            boolean isHidden = !accessories.isHidden(cell.place);
            accessories.setHidden(cell.place, isHidden);
            AccessoriesNetwork.INSTANCE.sendToServer(new HidePlace(cell.place, isHidden));
            mc.getSoundHandler()
                .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1));
            return true;
        }
        return false;
    }

    /** Over everything else in the window, below the item at the mouse. */
    public static void draw(GuiContainer gui, int x, int y) {
        if (!isOpen(gui)) return;
        GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1, 1, 1, 1);
        drawWindow(gui);
        isDrawing = true;
        for (Cell cell : CELLS) drawCell((Screen) gui, cell, x, y);
        isDrawing = false;
        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }

    private static void drawWindow(Gui gui) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(WINDOW);
        int width = right - left;
        int height = bottom - top;
        int halfWidth = width / 2;
        int halfHeight = height / 2;
        int farU = WINDOW_WIDTH - (width - halfWidth);
        int farV = WINDOW_HEIGHT - (height - halfHeight);
        // Quarters of the window, whose middle is covered below.
        gui.drawTexturedModalRect(left, top, 0, 0, halfWidth, halfHeight);
        gui.drawTexturedModalRect(left + halfWidth, top, farU, 0, width - halfWidth, halfHeight);
        gui.drawTexturedModalRect(left, top + halfHeight, 0, farV, halfWidth, height - halfHeight);
        gui.drawTexturedModalRect(
            left + halfWidth,
            top + halfHeight,
            farU,
            farV,
            width - halfWidth,
            height - halfHeight);
        for (int x = left + BORDER; x < right - BORDER; x += BORDER / 2) {
            for (int y = top + BORDER; y < bottom - BORDER; y += BORDER / 2)
                gui.drawTexturedModalRect(x, y, BORDER, BORDER, BORDER / 2, BORDER / 2);
        }
        for (Cell cell : CELLS) gui.drawTexturedModalRect(
            cell.shown.xDisplayPosition - 1,
            cell.shown.yDisplayPosition - 1,
            CELL_U,
            CELL_V,
            SIZE,
            SIZE);
    }

    private static void drawCell(Screen gui, Cell cell, int mouseX, int mouseY) {
        Slot slot = cell.shown;
        int x = slot.xDisplayPosition;
        int y = slot.yDisplayPosition;
        boolean isOver = isOver(slot, mouseX, mouseY);
        if (isOver && ModernGui.hasWidgets()) {
            ModernGui.SLOT_BACK.draw(x - 4, y - 4, 24, 24);
            GL11.glDisable(GL11.GL_BLEND);
        }
        if (!slot.getHasStack() && cell.accessory != null) drawExample(cell.accessory, x, y);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        RenderHelper.enableGUIStandardItemLighting();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        gui.accessories$drawSlot(slot);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        if (isOver) {
            if (ModernGui.hasWidgets()) ModernGui.SLOT_FRONT.draw(x - 4, y - 4, 24, 24);
            else Gui.drawRect(x, y, x + 16, y + 16, 0x80FFFFFF);
        }
        if (cell.hasEye && slot.getHasStack()) {
            boolean isHidden = PlayerAccessories.get(Minecraft.getMinecraft().thePlayer)
                .isHidden(cell.place);
            (isHidden ? HIDDEN : SHOWN).draw(cell.getEyeX(), cell.getEyeY(), EYE_WIDTH, EYE_HEIGHT);
            if (cell.isOverEye(mouseX, mouseY)) Cursors.request(CursorType.POINTING_HAND);
        }
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1, 1, 1, 1);
    }

    private static ItemStack getExample(SlotAccessory slot) {
        if (!slot.isCosmetic()) return slot.isBauble() ? AccessoryItems.getBauble(slot.getType())
            : AccessoryItems.getExample(slot.getType());
        return new ItemStack(switch (slot.getPart()) {
            case HEAD -> Items.iron_helmet;
            case CHEST -> Items.iron_chestplate;
            case LEGS -> Items.iron_leggings;
            case FEET -> Items.iron_boots;
        });
    }

    private static void drawExample(SlotAccessory slot, int x, int y) {
        ItemStack example = getExample(slot);
        if (example == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        RenderHelper.enableGUIStandardItemLighting();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        ITEMS.renderItemIntoGUI(mc.fontRenderer, mc.getTextureManager(), example, x, y);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        Gui.drawRect(x, y, x + 16, y + 16, SHADE);
        GL11.glColor4f(1, 1, 1, 1);
    }

    /** What the mouse says without an item: the name of an empty slot, or what the eye does. */
    public static String getTooltip(GuiContainer gui, int x, int y) {
        if (!isOpen(gui)) return null;
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        for (Cell cell : CELLS) {
            if (cell.isOverEye(x, y)) return StatCollector.translateToLocal(
                PlayerAccessories.get(player)
                    .isHidden(cell.place) ? "gui.retromcrenewed.accessories.show"
                        : "gui.retromcrenewed.accessories.hide");
            if (!cell.isOver(x, y) || cell.shown.getHasStack()) continue;
            return cell.accessory == null ? null : getName(cell.accessory.getType());
        }
        return null;
    }

    /** Types of other mods without a text are shown as they are. */
    private static String getName(String type) {
        String key = "slot.retromcrenewed." + type;
        return StatCollector.canTranslate(key) ? StatCollector.translateToLocal(key) : type;
    }
}
