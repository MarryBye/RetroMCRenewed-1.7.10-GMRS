package com.marrybye.retromcrenewed.modules.emi.client;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.client.util.ITooltipFlag;
import com.marrybye.retromcrenewed.api.emi.shim.text.MutableText;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.shim.util.Formatting;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.common.client.gui.Wheel;
import com.marrybye.retromcrenewed.modules.emi.client.input.EmiInput;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiLog;
import com.marrybye.retromcrenewed.modules.emi.client.screen.EmiScreenManager;

import cpw.mods.fml.common.FMLCommonHandler;

public class RetroEMI {

    public static final RetroEMI instance = new RetroEMI();
    public final RenderItem itemRenderer;

    private RetroEMI() {
        if (!FMLCommonHandler.instance()
            .getSide()
            .isServer()) {
            itemRenderer = RenderItem.getInstance();
        } else {
            itemRenderer = null;
        }
    }

    public static boolean isSideLit(ItemStack item) {
        if (item.getItem() instanceof ItemBlock) {
            Block b = ((ItemBlock) item.getItem()).field_150939_a;
            return RenderBlocks.renderItemIn3d(b.getRenderType());
        }
        return false;
    }

    public static Collection<PotionEffect> getEffects(EmiStack stack) {
        if (stack.getItemStack()
            .getItem() instanceof ItemPotion p) {
            // Null for water and others without an effect.
            Collection<PotionEffect> effects = p.getEffects(stack.getItemStack());
            if (effects != null) return effects;
        }
        return Collections.emptyList();
    }

    public static final Set<Integer> heldButtons = new HashSet<>();

    public static boolean handleMouseInput() {
        try {
            Minecraft client = Minecraft.getMinecraft();
            GuiScreen screen = client.currentScreen;
            if (screen instanceof GuiContainer) {
                ScaledResolution sr = new ScaledResolution(client, client.displayWidth, client.displayHeight);
                double xScale = (sr.getScaledWidth_double() / client.displayWidth);
                double yScale = (sr.getScaledHeight_double() / client.displayHeight);
                double mx = Mouse.getEventX() * xScale;
                double my = (client.displayHeight - Mouse.getEventY()) * yScale;
                int button = Mouse.getEventButton();
                if (button == -1) {
                    for (Integer btn : heldButtons) {
                        if (EmiScreenManager
                            .mouseDragged(mx, my, btn, Mouse.getDX() * xScale, Mouse.getDY() * -yScale)) {
                            return true;
                        }
                    }
                } else {
                    if (Mouse.getEventButtonState()) {
                        heldButtons.add(button);
                        if (EmiScreenManager.mouseClicked(mx, my, button)) {
                            return true;
                        }
                    } else {
                        heldButtons.remove(button);
                        if (EmiScreenManager.mouseReleased(mx, my, button)) {
                            return true;
                        }
                    }
                }
                int dwheel = Mouse.getEventDWheel();
                if (dwheel != 0) {
                    if (EmiScreenManager.mouseScrolled(mx, my, Wheel.steps(dwheel))) {
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            EmiLog.error("Error while handling mouse event", e);
        }
        return false;
    }

    public static boolean handleKeyboardInput() {
        try {
            GuiScreen screen = Minecraft.getMinecraft().currentScreen;
            int k = Keyboard.getEventKey();
            char c = Keyboard.getEventCharacter();
            if (screen instanceof GuiContainer) {
                if (Keyboard.getEventKeyState() || k == 0 && Character.isDefined(c)) {
                    if (Keyboard.getEventCharacter() != 0 && !Character.isISOControl(Keyboard.getEventCharacter())) {
                        if (EmiScreenManager.search
                            .charTyped(Keyboard.getEventCharacter(), EmiInput.getCurrentModifiers())) {
                            return true;
                        }
                    }
                    if (EmiScreenManager.keyPressed(Keyboard.getEventKey(), 0, EmiInput.getCurrentModifiers())) {
                        return true;
                    }
                } else {}
            }
        } catch (Exception e) {
            EmiLog.error("Error while handling key press", e);
        }
        return false;
    }

    public static String translate(String s) {
        return translate(s, new Object[0]);
    }

    public static String translate(String s, Object... arg) {
        // The language files of 1.7.10 have one line for each text.
        return I18n.format(s, arg)
            .replace("\\n", "\n");
    }

    public static boolean hasTranslation(String s) {
        return !I18n.format(s)
            .equals(s);
    }

    public static List<Item> getAllItems() {
        List<Item> items = new ArrayList<>();
        ((Iterable<Item>) EmiPort.getItemRegistry()).forEach(items::add);
        return items;
    }

    public static int getScaledHeight(Minecraft client) {
        return client.displayHeight / EmiPort.getGuiScale(client);
    }

    public static int getScaledWidth(Minecraft client) {
        return client.displayWidth / EmiPort.getGuiScale(client);
    }

    public static List<Text> getItemToolTip(ItemStack stack, ITooltipFlag.TooltipFlags type) {
        try {
            List<String> rawTip = stack.getTooltip(Minecraft.getMinecraft().thePlayer, type.isAdvanced());
            List<Text> tip = rawTip.stream()
                .map(Text::literal)
                .map(t -> t.formatted(Formatting.GRAY))
                .collect(Collectors.toList());
            if (!tip.isEmpty()) {
                tip.set(
                    0,
                    ((MutableText) tip.get(0)).formatted(
                        Formatting.byName(
                            stack.getItem()
                                .getRarity(stack).rarityColor.name())));
            }
            return tip;
        } catch (Throwable e) {
            EmiLog.error("Error getting tooltip for " + stack, e);
            return Immutable.listOf(Text.literal(stack.getDisplayName()));
        }
    }

}
