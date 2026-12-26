package com.marrybye.retromcrenewed.modules.accessories.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.gui.CursorType;
import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.common.client.gui.GuiSprite;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotCell;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotOutline;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotPanels;
import com.marrybye.retromcrenewed.modules.accessories.AccessoriesConfig;
import com.marrybye.retromcrenewed.modules.accessories.AccessoryItems;
import com.marrybye.retromcrenewed.modules.accessories.BodyPart;
import com.marrybye.retromcrenewed.modules.accessories.PlayerAccessories;
import com.marrybye.retromcrenewed.modules.accessories.SlotAccessory;
import com.marrybye.retromcrenewed.modules.accessories.network.AccessoriesNetwork;
import com.marrybye.retromcrenewed.modules.accessories.network.HidePlace;

/**
 * Opens over a slot for armour: cosmetic armour next to it and the accessories of that part of the body on the sides
 * that the player has chosen, see {@link AccessoryRows}. The slots are those of the container all the time and only get
 * a place here.
 */
public final class AccessoryPanel implements SlotPanels.Source {

    private static final int FIRST_ARMOR = 5;
    private static final int SIZE = 18;
    private static final int EYE_WIDTH = 9;
    private static final int EYE_HEIGHT = 7;
    private static final GuiSprite SHOWN = GuiSprite.own("container/shown", EYE_WIDTH, EYE_HEIGHT, 0);
    private static final GuiSprite HIDDEN = GuiSprite.own("container/hidden", EYE_WIDTH, EYE_HEIGHT, 0);

    /** With an eye that hides what is worn. */
    private static final class WornCell extends SlotCell {

        /** One of ours, or null for the armour. */
        private final SlotAccessory accessory;
        private final int place;
        private final boolean hasEye;

        WornCell(Slot shown, SlotAccessory accessory, int place, boolean hasEye) {
            super(shown);
            this.accessory = accessory;
            this.place = place;
            this.hasEye = hasEye;
        }

        private int getEyeX() {
            return getX() + 17 - EYE_WIDTH;
        }

        private boolean isOverEye(int x, int y) {
            return this.hasEye && this.slot.getHasStack()
                && contains(getEyeX(), getY() - 1, EYE_WIDTH, EYE_HEIGHT, x, y);
        }

        @Override
        public boolean isOver(int x, int y) {
            return super.isOver(x, y) && !isOverEye(x, y);
        }

        private boolean isHidden() {
            return PlayerAccessories.get(Minecraft.getMinecraft().thePlayer)
                .isHidden(this.place);
        }

        @Override
        protected void drawEmpty() {
            if (this.accessory == null) return;
            if (this.accessory.isCosmetic()) {
                Minecraft.getMinecraft()
                    .getTextureManager()
                    .bindTexture(TextureMap.locationItemsTexture);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                RenderItem.getInstance()
                    .renderIcon(getX(), getY(), ItemArmor.func_94602_b(this.place), 16, 16);
                GL11.glDisable(GL11.GL_BLEND);
                return;
            }
            String type = this.accessory.getType();
            ItemStack example = this.accessory.isBauble() ? AccessoryItems.getBauble(type)
                : AccessoryItems.getExample(type);
            if (example != null) SlotOutline.draw(example, getX(), getY());
        }

        @Override
        protected void drawFront(int mouseX, int mouseY) {
            if (!this.hasEye || !this.slot.getHasStack()) return;
            (isHidden() ? HIDDEN : SHOWN).draw(getEyeX(), getY() - 1, EYE_WIDTH, EYE_HEIGHT);
            if (isOverEye(mouseX, mouseY)) Cursors.request(CursorType.POINTING_HAND);
        }

        @Override
        protected boolean click(GuiContainer gui, int x, int y, int button) {
            if (button != 0 || !isOverEye(x, y)) return false;
            Minecraft mc = Minecraft.getMinecraft();
            boolean hide = !isHidden();
            PlayerAccessories.get(mc.thePlayer)
                .setHidden(this.place, hide);
            AccessoriesNetwork.INSTANCE.sendToServer(new HidePlace(this.place, hide));
            mc.getSoundHandler()
                .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1));
            return true;
        }

        /** The name of an empty slot, or what the eye does. */
        @Override
        protected String getTooltip(int x, int y) {
            if (isOverEye(x, y)) return StatCollector.translateToLocal(
                isHidden() ? "gui.retromcrenewed.accessories.show" : "gui.retromcrenewed.accessories.hide");
            if (this.accessory == null || !isOver(x, y) || this.slot.getHasStack()) return null;
            // Types of other mods without a text are shown as they are.
            String key = "slot.retromcrenewed." + this.accessory.getType();
            return StatCollector.canTranslate(key) ? StatCollector.translateToLocal(key) : this.accessory.getType();
        }

        @Override
        protected void release() {
            if (this.accessory != null) this.slot.xDisplayPosition = this.slot.yDisplayPosition = SlotAccessory.NOWHERE;
        }
    }

    private static boolean isInventory(GuiContainer gui) {
        return gui instanceof GuiInventory || gui instanceof GuiContainerCreative creative
            && creative.func_147056_g() == CreativeTabs.tabInventory.getTabIndex();
    }

    @Override
    public List<SlotCell> open(GuiContainer gui, Slot armor, Slot below) {
        if (!isInventory(gui)) return null;
        List<Slot> shown = gui.inventorySlots.inventorySlots;
        int part = shown.indexOf(armor) - FIRST_ARMOR;
        if (part < 0 || part >= BodyPart.values().length) return null;
        List<Slot> slots = Minecraft.getMinecraft().thePlayer.inventoryContainer.inventorySlots;
        List<SlotCell> cells = new ArrayList<>();
        List<Slot> accessories = new ArrayList<>();
        Slot cosmetic = null;
        for (int i = 0; i < slots.size() && i < shown.size(); i++) {
            if (!(slots.get(i) instanceof SlotAccessory slot) || !slot.isAvailable()
                || slot.getPart() != BodyPart.values()[part]) continue;
            Slot place = shown.get(i);
            if (slot.isCosmetic()) cosmetic = place;
            else accessories.add(place);
            cells.add(new WornCell(place, slot, slot.place, slot.canHide()));
        }
        if (cells.isEmpty()) return null;
        int left = ((SlotPanels.Screen) gui).common$getLeft() + armor.xDisplayPosition;
        AccessoryRows rows = new AccessoryRows(
            AccessoriesConfig.panelSide,
            cosmetic != null,
            accessories.size(),
            left / SIZE,
            (gui.width - left) / SIZE - 1);
        if (cosmetic != null) put(cosmetic, armor, rows.getCosmeticColumn(), 0);
        for (int i = 0; i < accessories.size(); i++) put(accessories.get(i), armor, rows.getColumn(i), rows.getRow(i));
        cells.add(new WornCell(armor, null, part, true));
        return cells;
    }

    private static void put(Slot slot, Slot armor, int column, int row) {
        slot.xDisplayPosition = armor.xDisplayPosition + SIZE * column;
        slot.yDisplayPosition = armor.yDisplayPosition + SIZE * row;
    }
}
