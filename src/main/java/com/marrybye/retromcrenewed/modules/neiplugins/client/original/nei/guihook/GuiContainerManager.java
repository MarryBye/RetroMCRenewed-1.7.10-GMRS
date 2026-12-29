package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.guihook;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import com.marrybye.retromcrenewed.common.client.gui.ItemIcon;
import com.marrybye.retromcrenewed.common.client.gui.SelfDrawnScreens;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.lib.gui.GuiDraw;

public class GuiContainerManager {

    public GuiContainer window;
    public List<IContainerTooltipHandler> instanceTooltipHandlers = new ArrayList<>();
    public static RenderItem drawItems = new RenderItem();
    public static final LinkedList<IContainerTooltipHandler> tooltipHandlers = new LinkedList<>();
    public static final LinkedList<IContainerInputHandler> inputHandlers = new LinkedList<>();
    public static final LinkedList<IContainerDrawHandler> drawHandlers = new LinkedList<>();
    public static final LinkedList<IContainerObjectHandler> objectHandlers = new LinkedList<>();
    public static final LinkedList<IContainerSlotClickHandler> slotClickHandlers = new LinkedList<>();

    public GuiContainerManager(GuiContainer screen) {
        this.window = screen;
    }

    public static GuiContainerManager getManager() {
        return getManager(Minecraft.getMinecraft().currentScreen instanceof GuiContainer gui ? gui : null);
    }

    public static GuiContainerManager getManager(GuiContainer gui) {
        return gui == null ? null : new GuiContainerManager(gui);
    }

    public static void addTooltipHandler(IContainerTooltipHandler handler) {
        tooltipHandlers.add(handler);
    }

    public static void addInputHandler(IContainerInputHandler handler) {
        inputHandlers.add(handler);
    }

    public static void addDrawHandler(IContainerDrawHandler handler) {
        drawHandlers.add(handler);
    }

    public static void addObjectHandler(IContainerObjectHandler handler) {
        objectHandlers.add(handler);
    }

    public static void addSlotClickHandler(IContainerSlotClickHandler handler) {
        slotClickHandlers.add(handler);
    }

    public static FontRenderer getFontRenderer(ItemStack stack) {
        FontRenderer font = stack == null || stack.getItem() == null ? null
            : stack.getItem()
                .getFontRenderer(stack);
        return font == null ? Minecraft.getMinecraft().fontRenderer : font;
    }

    @SuppressWarnings("unchecked")
    public static List<String> itemDisplayNameMultiline(ItemStack stack, GuiContainer gui, boolean includeHandlers) {
        Minecraft mc = Minecraft.getMinecraft();
        return stack.getTooltip(mc.thePlayer, mc.gameSettings.advancedItemTooltips);
    }

    public static String itemDisplayNameShort(ItemStack stack) {
        return stack.getRarity().rarityColor + stack.getDisplayName();
    }

    /** Screens that draw everything themselves, as those of ModularUI, leave the tooltips of their slots to this. */
    public void renderToolTips(int mouseX, int mouseY) {
        List<String> lines = new ArrayList<>();
        if (shouldShowTooltip(this.window) && !SelfDrawnScreens.covers(this.window, mouseX, mouseY)) {
            for (IContainerTooltipHandler handler : tooltipHandlers)
                lines = handler.handleTooltip(this.window, mouseX, mouseY, lines);
            ItemStack stack = lines.isEmpty() ? getStackMouseOver(this.window) : null;
            if (stack != null) lines = itemDisplayNameMultiline(stack, this.window, true);
        }
        drawPagedTooltip(getFontRenderer(null), mouseX, mouseY, lines);
    }

    public static boolean shouldShowTooltip(GuiContainer window) {
        return Minecraft.getMinecraft().thePlayer.inventory.getItemStack() == null;
    }

    public static void drawPagedTooltip(FontRenderer font, int x, int y, List<String> lines) {
        GuiDraw.drawMultilineTip(font, x, y, lines);
    }

    /** Not Enough Items says here how many stacks a large amount is. */
    public static void applyItemCountDetails(List<String> lines, ItemStack stack) {}

    public static String fluidAmountDetails(FluidStack fluid) {
        return null;
    }

    public boolean lastKeyTyped(int key, char letter) {
        return false;
    }

    public static ItemStack getStackMouseOver(GuiContainer window) {
        Slot slot = getSlotMouseOver(window);
        return slot == null ? null : slot.getStack();
    }

    public static Slot getSlotMouseOver(GuiContainer window) {
        return ((com.marrybye.retromcrenewed.mixins.early.emi.client.GuiContainerAccessor) window).getTheSlot();
    }

    public static void drawItem(int x, int y, ItemStack stack) {
        ItemIcon.draw(stack, x, y);
    }

    public static void drawItem(int x, int y, ItemStack stack, FontRenderer font) {
        drawItem(x, y, stack);
    }

    public void renderSlotUnderlay(Slot slot) {
        for (IContainerDrawHandler handler : drawHandlers) handler.renderSlotUnderlay(this.window, slot);
    }

    public void renderSlotOverlay(Slot slot) {
        for (IContainerDrawHandler handler : drawHandlers) handler.renderSlotOverlay(this.window, slot);
    }

    public static void enable3DRender() {
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_LIGHTING);
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_DEPTH_TEST);
    }

    public static void enable2DRender() {
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_LIGHTING);
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_DEPTH_TEST);
    }
}
