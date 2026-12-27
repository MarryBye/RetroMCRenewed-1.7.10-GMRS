package com.marrybye.retromcrenewed.common.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;

import org.lwjgl.input.Mouse;

import com.marrybye.retromcrenewed.common.compat.OtherMod;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * The mouse wheel in screens. The lists of 1.7.10 look for it while they are drawn, when the screen has usually taken
 * the event already; here they get it from the screen, at once and without easing as in 26.4.
 */
public final class Wheel {

    /** Something that scrolls as long as the mouse is over it. */
    public interface IList {

        /** @param steps how far the wheel was turned, positive is away from the player */
        boolean scroll(int mouseX, int mouseY, float steps);
    }

    /** What LWJGL counts for one step of the wheel. lwjgl3ify counts 1. */
    private static final float STEP = OtherMod.LWJGL3IFY.isLoaded() ? 1.0F : 120.0F;

    /** The lists of the last frame. */
    private static final List<IList> LISTS = new ArrayList<>();

    static {
        MinecraftForge.EVENT_BUS.register(new Wheel());
    }

    private Wheel() {}

    /** Turns a number of {@link Mouse#getEventDWheel} into steps. Touchpads send parts of a step. */
    public static float steps(int delta) {
        return delta / STEP;
    }

    /** Has to be called whenever the list is drawn. */
    public static void drawn(IList list) {
        LISTS.add(list);
    }

    /** The lists of the last frame. Those of Forge are no GuiSlot. */
    public static List<IList> getLists() {
        return LISTS;
    }

    /** Gives the current event of the mouse to the list below it, and returns whether there is one. */
    public static boolean handle(GuiScreen screen) {
        int delta = Mouse.getEventDWheel();
        if (delta == 0 || LISTS.isEmpty()) return false;
        Minecraft minecraft = Minecraft.getMinecraft();
        int x = Mouse.getEventX() * screen.width / minecraft.displayWidth;
        int y = screen.height - Mouse.getEventY() * screen.height / minecraft.displayHeight - 1;
        for (int i = LISTS.size() - 1; i >= 0; i--) if (LISTS.get(i)
            .scroll(x, y, steps(delta))) return true;
        return false;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void beforeDrawing(GuiScreenEvent.DrawScreenEvent.Pre event) {
        LISTS.clear();
    }

    @SubscribeEvent
    public void onOpen(GuiScreenEvent.InitGuiEvent.Pre event) {
        LISTS.clear();
    }
}
