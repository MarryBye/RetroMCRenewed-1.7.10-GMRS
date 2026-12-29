package com.marrybye.retromcrenewed.common.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.gui.slots.InventoryTabs;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotPanels;
import com.marrybye.retromcrenewed.mixins.early.common.client.DrawScreenEventAccessor;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Containers whose mod draws and clicks everything itself, like all those of ModularUI. {@link GuiContainer#drawScreen}
 * never runs in them, and with it neither the buttons of the bags nor the lists of EMI, which hang on it. Whether a
 * screen is such a one shows by itself while it is drawn.
 */
public final class SelfDrawnScreens {

    /** Something beside the window of every container. */
    public interface Guest {

        void draw(int mouseX, int mouseY, float partialTicks);

        /** Whether the current event of the mouse is for the guest only. */
        boolean onMouse();

        /** Whether letters are for the guest now. */
        boolean isTyping();

        boolean onKey();
    }

    /** No place of any screen. */
    private static final int AWAY = -10000;
    private static final List<Guest> GUESTS = new ArrayList<>();
    /** Whether the container draws itself as usual, in this frame. */
    private static boolean isOrdinary;
    private static boolean hasGuests;
    private static GuiScreen selfDrawn;
    /** The button whose click was for a panel. */
    private static int clicked = -1;
    /** Where the mouse is, also while the screen is told something else. */
    private static int realMouseX;

    static {
        MinecraftForge.EVENT_BUS.register(new SelfDrawnScreens());
    }

    private SelfDrawnScreens() {}

    public static void add(Guest guest) {
        GUESTS.add(guest);
    }

    /** From the container itself, whenever it is drawn as usual. */
    public static void onOrdinaryDrawing() {
        isOrdinary = true;
        DrawnAreas.end();
        selfDrawn = null;
    }

    public static boolean isOne(GuiScreen screen) {
        return screen != null && screen == selfDrawn;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void beforeDrawing(GuiScreenEvent.DrawScreenEvent.Pre event) {
        isOrdinary = false;
        hasGuests = false;
        realMouseX = event.mouseX;
        if (event.gui != selfDrawn) selfDrawn = null;
        else {
            GuiContainer gui = (GuiContainer) event.gui;
            updatePanels(gui, event.mouseX, event.mouseY);
            DrawnAreas.begin(gui, ((SlotPanels.Screen) gui).common$getWindow());
            // Otherwise the slots below a panel light up and show the tooltips of their items.
            if (covers(gui, event.mouseX, event.mouseY)) ((DrawScreenEventAccessor) event).retromc$setMouseX(AWAY);
        }
    }

    /** Before the tooltips, for those that did not ask for it earlier. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void afterDrawing(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (isOrdinary || !(event.gui instanceof GuiContainer gui) || gui != Minecraft.getMinecraft().currentScreen)
            return;
        drawGuests(gui, event.mouseX, event.mouseY, event.renderPartialTicks);
        int x = event.mouseX - ((SlotPanels.Screen) gui).common$getLeft();
        int y = event.mouseY - ((SlotPanels.Screen) gui).common$getTop();
        SlotPanels.drawTooltip(gui, x, y);
        InventoryTabs.drawTooltip(gui, x, y);
        DrawnAreas.finish(gui);
    }

    /**
     * Such mods know Not Enough Items and leave it room between their window and their tooltips. The guests come at
     * this moment as well, otherwise after everything else.
     */
    public static void drawGuests(GuiContainer gui, int mouseX, int mouseY, float partialTicks) {
        if (isOrdinary || hasGuests) return;
        if (mouseX == AWAY) mouseX = realMouseX;
        hasGuests = true;
        DrawnAreas.end();
        if (selfDrawn != gui) {
            selfDrawn = gui;
            updatePanels(gui, mouseX, mouseY);
        }
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glColor4f(1, 1, 1, 1);
        for (Guest guest : GUESTS) guest.draw(mouseX, mouseY, partialTicks);
        int left = ((SlotPanels.Screen) gui).common$getLeft();
        int top = ((SlotPanels.Screen) gui).common$getTop();
        // Over the items of the slots, below the one that the mouse holds.
        GL11.glTranslatef(left, top, 200);
        InventoryTabs.draw(gui, mouseX - left, mouseY - top);
        SlotPanels.draw(gui, mouseX - left, mouseY - top);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }

    private static void updatePanels(GuiContainer gui, int mouseX, int mouseY) {
        InventoryTabs.update(gui);
        SlotPanels.Screen window = (SlotPanels.Screen) gui;
        SlotPanels.update(gui, mouseX - window.common$getLeft(), mouseY - window.common$getTop());
    }

    /** Whether something of ours lies over the slots at this place of the screen. */
    public static boolean covers(GuiContainer gui, int mouseX, int mouseY) {
        SlotPanels.Screen window = (SlotPanels.Screen) gui;
        int x = mouseX - window.common$getLeft();
        int y = mouseY - window.common$getTop();
        return isOne(gui) && (SlotPanels.covers(gui, x, y) || InventoryTabs.covers(gui, x, y));
    }

    /** Gives the current event of the mouse to what is over the screen, before the screen itself asks for it. */
    public static boolean handleMouse(GuiScreen screen) {
        if (!isOne(screen) || !(screen instanceof GuiContainer gui)) return false;
        Minecraft minecraft = Minecraft.getMinecraft();
        SlotPanels.Screen window = (SlotPanels.Screen) gui;
        int mouseX = Mouse.getEventX() * screen.width / minecraft.displayWidth;
        int mouseY = screen.height - Mouse.getEventY() * screen.height / minecraft.displayHeight - 1;
        int x = mouseX - window.common$getLeft();
        int y = mouseY - window.common$getTop();
        int button = Mouse.getEventButton();
        int wheel = Mouse.getEventDWheel();
        if (button >= 0 && !Mouse.getEventButtonState()) {
            if (button == 0) InventoryTabs.release();
            if (button == clicked) {
                clicked = -1;
                return true;
            }
        }
        if (button < 0 && wheel == 0 && InventoryTabs.drag(gui, y)) return true;
        if (covers(gui, mouseX, mouseY)) {
            if (wheel != 0) InventoryTabs.scroll(gui, x, y, wheel);
            if (button >= 0 && Mouse.getEventButtonState()
                && (SlotPanels.click(gui, x, y, button) || InventoryTabs.click(gui, x, y, button))) clicked = button;
            return button >= 0 || wheel != 0;
        }
        for (Guest guest : GUESTS) if (guest.onMouse()) return true;
        return false;
    }

    /** Other keys reach the guests as usual, if the screen does not need them itself. */
    public static boolean handleKey(GuiScreen screen) {
        if (!isOne(screen)) return false;
        for (Guest guest : GUESTS) if (guest.isTyping() && guest.onKey()) return true;
        return false;
    }
}
