package com.marrybye.retromcrenewed.common.client.gui.tooltip;

import java.awt.Rectangle;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntSupplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import org.lwjgl.BufferUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.common.client.gui.Clip;
import com.marrybye.retromcrenewed.common.client.gui.GuiSprite;
import com.marrybye.retromcrenewed.common.client.gui.Wheel;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotHints;
import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadAction;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadConfig;
import com.marrybye.retromcrenewed.common.client.input.gamepad.InputModeManager;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Draws every tooltip: those of the game and other mods, of our screens and of EMI. They stay on the screen, break long
 * lines, can be scrolled if they are higher than the screen, and have beside them what the keys do and what the player
 * wears instead. The module "tooltips" sets the options.
 */
public final class Tooltips {

    public static final KeyBinding COMPARE = new KeyBinding(
        "key.retromcrenewed.compare",
        Keyboard.KEY_LSHIFT,
        "key.categories.inventory");

    private static final GuiSprite BACKGROUND = GuiSprite.own("tooltip/background", 100, 100, 10);
    private static final GuiSprite FRAME = GuiSprite.own("tooltip/frame", 100, 100, 10);
    /** The pictures have this much around the tooltip. */
    private static final int SPRITE_MARGIN = 8;
    /** Between the frame and the text. */
    private static final int BORDER = 4;
    private static final int AFTER_TITLE = 2;
    private static final int SCROLL_BAR = 3;
    private static final int SCROLL_GROOVE = 0x50FFFFFF;
    private static final int SCROLL_HANDLE = 0xFFC8C8D8;
    private static final float DEPTH = 300;
    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);

    private static final TooltipScroll SCROLL = new TooltipScroll();
    private static final List<Consumer<Rectangle>> LISTENERS = new ArrayList<>();
    private static BooleanSupplier replacesOthers = () -> false;
    private static BooleanSupplier hasHints = () -> false;
    private static BooleanSupplier hasComparison = () -> false;
    private static IntSupplier percent = () -> 100;
    /** Of the tooltip that is drawn now, whose places are in units of this size. */
    private static float size = 1;
    /** What the last description that was asked for is about, and its first line. */
    private static ItemStack described;
    private static String describedName;

    static {
        MinecraftForge.EVENT_BUS.register(new Tooltips());
    }

    private Tooltips() {}

    /** @param replacesGame whether the tooltips of the game and of other mods are drawn here as well */
    public static void setOptions(BooleanSupplier replacesGame, BooleanSupplier showsHints, BooleanSupplier compares,
        IntSupplier percentOfSize) {
        percent = percentOfSize;
        replacesOthers = replacesGame;
        hasHints = showsHints;
        hasComparison = compares;
    }

    public static boolean replacesOthers() {
        return replacesOthers.getAsBoolean();
    }

    /** Gets every place on the screen that a tooltip covers. */
    public static void addListener(Consumer<Rectangle> listener) {
        LISTENERS.add(listener);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void beforeScreen(GuiScreenEvent.DrawScreenEvent.Pre event) {
        SCROLL.start();
        described = null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDescribed(ItemTooltipEvent event) {
        described = event.itemStack;
        describedName = event.toolTip.isEmpty() ? null : event.toolTip.get(0);
    }

    /** The current event of the mouse. Returns whether it has scrolled a tooltip. */
    public static boolean handleWheel() {
        int delta = Mouse.getEventDWheel();
        if (delta == 0 || !SCROLL.isNeeded()) return false;
        SCROLL.scroll(Wheel.steps(delta));
        return true;
    }

    /** @param steps above 0 for up */
    public static boolean scroll(float steps) {
        if (!SCROLL.isNeeded()) return false;
        SCROLL.scroll(steps);
        return true;
    }

    /** In place of the method of the game, which leaves these states behind. */
    public static void drawForGame(List<String> lines, int x, int y, FontRenderer font) {
        if (lines.isEmpty()) return;
        // Other tooltips on the way describe other items.
        ItemStack stack = describedName != null && lines.get(0) != null
            && lines.get(0)
                .contains(describedName) ? described : null;
        draw(toParts(lines, font), x, y, false, stack, findHints(stack));
        RenderHelper.enableStandardItemLighting();
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
    }

    private static ControlHints findHints(ItemStack stack) {
        ControlHints hints = new ControlHints();
        if (!hasHints.getAsBoolean() || stack == null
            || !(Minecraft.getMinecraft().currentScreen instanceof GuiContainer gui)) return hints;
        Slot slot = SlotHints.findSlot(gui);
        // Lists of other mods beside the window have tooltips as well.
        if (slot != null && SlotHints.shows(slot, stack)) SlotHints.describe(gui, slot, hints);
        return hints;
    }

    private static List<ITooltipPart> toParts(List<String> lines, FontRenderer font) {
        List<ITooltipPart> parts = new ArrayList<>();
        for (String line : lines) if (line != null) parts.add(new TextPart(line, font));
        return parts;
    }

    public static void draw(List<String> lines, int mouseX, int mouseY) {
        draw(toParts(lines, Minecraft.getMinecraft().fontRenderer), mouseX, mouseY, false, null, new ControlHints());
    }

    /**
     * @param prefersLeft where there is room on both sides of the mouse
     * @param stack       what the tooltip is about, or null
     */
    public static void draw(List<ITooltipPart> parts, int mouseX, int mouseY, boolean prefersLeft, ItemStack stack,
        ControlHints hints) {
        if (parts.isEmpty()) return;
        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution window = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        size = TooltipLayout.getSize(percent.getAsInt(), window.getScaleFactor());
        MATRIX.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, MATRIX);
        // Some screens draw relative to their window.
        int shiftX = Math.round(MATRIX.get(12));
        int shiftY = Math.round(MATRIX.get(13));
        TooltipLayout layout = new TooltipLayout(
            (int) (window.getScaledWidth() / size),
            (int) (window.getScaledHeight() / size),
            Math.round((mouseX + shiftX) / size),
            Math.round((mouseY + shiftY) / size),
            prefersLeft);
        EntityPlayer player = mc.thePlayer;
        List<ItemStack> worn = stack == null || player == null || !hasComparison.getAsBoolean()
            ? Collections.emptyList()
            : Comparison.find(player, stack);
        boolean isComparing = !worn.isEmpty() && isCompareHeld();
        if (!worn.isEmpty() && !isComparing && hasHints.getAsBoolean()) {
            String compare = StatCollector.translateToLocal("retromcrenewed.tooltip.compare");
            hints.key(COMPARE, compare);
            hints.gamepad(GamepadAction.COMPARE, compare);
        }

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
        GL11.glPushMatrix();
        GL11.glTranslatef(-shiftX, -shiftY, DEPTH);
        GL11.glScalef(size, size, 1);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        drawFirst(layout, parts);
        if (isComparing) for (ItemStack other : worn) drawOther(layout, player, stack, other);
        if (hasHints.getAsBoolean() && !hints.isEmpty()) {
            Rectangle place = layout.placeNext(hints.getWidth(), hints.getHeight());
            if (place != null) {
                hints.draw(place.x, place.y, place.x * size < mouseX + shiftX);
                tellListeners(place);
            }
        }
        GL11.glPopMatrix();
        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }

    private static boolean isCompareHeld() {
        return InputModeManager.isGamepadMode() ? InputModeManager.state()
            .isBindingDown(GamepadConfig.binding(GamepadAction.COMPARE)) : KeyBindingExt.isHeld(COMPARE);
    }

    private static List<ITooltipPart> wrap(List<ITooltipPart> parts, int width) {
        // Pictures cannot be broken, so text may be as wide as they are.
        int room = width;
        for (ITooltipPart part : parts) if (!(part instanceof TextPart)) room = Math.max(room, part.getWidth());
        List<ITooltipPart> wrapped = new ArrayList<>();
        for (ITooltipPart part : parts) {
            if (part instanceof TextPart text) wrapped.addAll(TextPart.wrap(text.getText(), text.getFont(), room));
            else wrapped.add(part);
        }
        return wrapped;
    }

    private static int getWidth(List<ITooltipPart> parts) {
        int width = 0;
        for (ITooltipPart part : parts) width = Math.max(width, part.getWidth());
        return width;
    }

    private static int getHeight(List<ITooltipPart> parts) {
        // The last line of text ends without a gap.
        int height = parts.size() > 1 ? AFTER_TITLE - 2 : -2;
        for (ITooltipPart part : parts) height += part.getHeight();
        return height;
    }

    private static void drawFirst(TooltipLayout layout, List<ITooltipPart> parts) {
        List<ITooltipPart> lines = wrap(parts, layout.getWidest() - 2 * BORDER - SCROLL_BAR);
        int height = getHeight(lines);
        int visible = Math.min(height, layout.getHighest() - 2 * BORDER);
        int width = getWidth(lines) + (visible < height ? SCROLL_BAR : 0);
        Rectangle place = layout.placeFirst(width + 2 * BORDER, visible + 2 * BORDER);
        int hidden = SCROLL.update(getSubject(parts), height, visible);
        drawFrame(place);
        int x = place.x + BORDER;
        int y = place.y + BORDER;
        if (visible == height) {
            drawParts(lines, x, y);
            return;
        }
        Rectangle shown = toScreen(new Rectangle(place.x, y, place.width, visible));
        Clip.draw(shown.x, shown.y, shown.width, shown.height, () -> drawParts(lines, x, y - hidden));
        int bar = place.x + place.width - SCROLL_BAR;
        int handle = Math.max(8, visible * visible / height);
        int top = y + (visible - handle) * hidden / (height - visible);
        Gui.drawRect(bar, y, bar + 1, y + visible, SCROLL_GROOVE);
        Gui.drawRect(bar, top, bar + 1, top + handle, SCROLL_HANDLE);
    }

    private static Object getSubject(List<ITooltipPart> parts) {
        return parts.get(0) instanceof TextPart text ? text.getText()
            : parts.get(0)
                .getClass();
    }

    private static void drawOther(TooltipLayout layout, EntityPlayer player, ItemStack stack, ItemStack worn) {
        boolean isHeld = worn == player.getHeldItem();
        List<String> lines = new ArrayList<>();
        lines.add(
            EnumChatFormatting.GOLD
                + StatCollector.translateToLocal("retromcrenewed.tooltip." + (isHeld ? "held" : "worn")));
        lines.addAll(getDescription(player, worn));
        List<String> differences = Comparison.describe(player, stack, worn);
        if (!differences.isEmpty()) {
            lines.add("");
            lines.add(EnumChatFormatting.GOLD + StatCollector.translateToLocal("retromcrenewed.tooltip.difference"));
            lines.addAll(differences);
        }
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        List<ITooltipPart> parts = wrap(toParts(lines, font), layout.getWidest() * 2 / 3);
        Rectangle place = layout.placeNext(getWidth(parts) + 2 * BORDER, getHeight(parts) + 2 * BORDER);
        if (place == null) return;
        drawFrame(place);
        drawParts(parts, place.x + BORDER, place.y + BORDER);
    }

    /** As the game shows it. */
    @SuppressWarnings("unchecked")
    private static List<String> getDescription(EntityPlayer player, ItemStack stack) {
        List<String> lines = stack.getTooltip(player, Minecraft.getMinecraft().gameSettings.advancedItemTooltips);
        for (int i = 0; i < lines.size(); i++)
            lines.set(i, (i == 0 ? stack.getRarity().rarityColor : EnumChatFormatting.GRAY) + lines.get(i));
        return lines;
    }

    private static void drawFrame(Rectangle place) {
        int x = place.x - SPRITE_MARGIN;
        int y = place.y - SPRITE_MARGIN;
        int width = place.width + 2 * SPRITE_MARGIN;
        int height = place.height + 2 * SPRITE_MARGIN;
        BACKGROUND.draw(x, y, width, height);
        FRAME.draw(x, y, width, height);
        tellListeners(place);
    }

    private static void tellListeners(Rectangle place) {
        Rectangle covered = toScreen(place);
        LISTENERS.forEach(listener -> listener.accept(covered));
    }

    private static Rectangle toScreen(Rectangle place) {
        int left = (int) Math.floor(place.x * size);
        int top = (int) Math.floor(place.y * size);
        return new Rectangle(
            left,
            top,
            (int) Math.ceil((place.x + place.width) * size) - left,
            (int) Math.ceil((place.y + place.height) * size) - top);
    }

    private static void drawParts(List<ITooltipPart> parts, int x, int y) {
        for (int i = 0; i < parts.size(); i++) {
            parts.get(i)
                .draw(x, y);
            y += parts.get(i)
                .getHeight() + (i == 0 ? AFTER_TITLE : 0);
        }
    }
}
