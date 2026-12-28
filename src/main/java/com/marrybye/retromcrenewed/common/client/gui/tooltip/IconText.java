package com.marrybye.retromcrenewed.common.client.gui.tooltip;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadButton;
import com.marrybye.retromcrenewed.common.client.input.gamepad.InputModeManager;
import com.marrybye.retromcrenewed.common.text.FormatCodes;

/**
 * Text with pictures of what to press in place of words like "right mouse button": {@code {mouse.left}},
 * {@code {mouse.right}}, {@code {mouse.middle}}, {@code {mouse.wheel}} and {@code {pad.NORTH}}. Tooltips and the
 * screens of options draw them; everywhere else the text has to be drawn with this class.
 */
public final class IconText {

    private static final Pattern ICON = Pattern.compile("\\{(?:mouse\\.(left|right|middle|wheel)|pad\\.([A-Z_]+))}");
    private static final String[] MOUSE = { "left", "right", "middle" };
    private static final int GAP = 1;
    private static final char CODE = '§';

    private IconText() {}

    public static boolean hasIcons(String text) {
        return text != null && text.indexOf('{') >= 0
            && ICON.matcher(text)
                .find();
    }

    /** @param button 0 for the left, 1 for the right and 2 for the middle one */
    public static String mouse(int button) {
        return "{mouse." + MOUSE[button] + "}";
    }

    public static String gamepad(GamepadButton button) {
        return "{pad." + button.name() + "}";
    }

    /** What is set for the key, with a picture if it is on the mouse. */
    public static String key(KeyBinding key) {
        int button = key.getKeyCode() + 100;
        return button < 0 || button >= MOUSE.length ? KeyBindingExt.displayName(key)
            : KeyBindingExt.getModifier(key)
                .formatWithLabel(mouse(button));
    }

    private static ControlIcon getIcon(Matcher found) {
        if (found.group(2) != null) return ControlIcon.gamepad(GamepadButton.valueOf(found.group(2)));
        for (int i = 0; i < MOUSE.length; i++) if (MOUSE[i].equals(found.group(1))) return ControlIcon.mouse(i);
        return ControlIcon.wheel();
    }

    /** For what cannot draw pictures. */
    public static String toWords(String text) {
        if (!hasIcons(text)) return text;
        Matcher found = ICON.matcher(text);
        StringBuffer words = new StringBuffer();
        while (found.find()) found.appendReplacement(
            words,
            Matcher.quoteReplacement(
                found.group(2) == null ? StatCollector.translateToLocal("retromcrenewed.key.mouse." + found.group(1))
                    : InputModeManager.activeStyle()
                        .label(GamepadButton.valueOf(found.group(2)))));
        return found.appendTail(words)
            .toString();
    }

    public static int getWidth(String text, FontRenderer font) {
        if (!hasIcons(text)) return font.getStringWidth(text);
        Matcher found = ICON.matcher(text);
        int width = 0;
        int end = 0;
        while (found.find()) {
            width += font.getStringWidth(text.substring(end, found.start())) + getIcon(found).getWidth() + GAP;
            end = found.end();
        }
        return width + font.getStringWidth(text.substring(end));
    }

    public static void draw(String text, int x, int y, int color, boolean hasShadow, FontRenderer font) {
        if (!hasIcons(text)) {
            font.drawString(text, x, y, color, hasShadow);
            return;
        }
        Matcher found = ICON.matcher(text);
        int end = 0;
        while (found.find()) {
            x = drawPart(text, end, found.start(), x, y, color, hasShadow, font);
            ControlIcon icon = getIcon(found);
            GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
            icon.draw(x, y - 2);
            GL11.glPopAttrib();
            GL11.glColor4f(1, 1, 1, 1);
            x += icon.getWidth() + GAP;
            end = found.end();
        }
        drawPart(text, end, text.length(), x, y, color, hasShadow, font);
    }

    private static int drawPart(String text, int start, int end, int x, int y, int color, boolean hasShadow,
        FontRenderer font) {
        String part = text.substring(start, end);
        if (part.isEmpty()) return x;
        font.drawString(FormatCodes.last(text.substring(0, start)) + part, x, y, color, hasShadow);
        return x + font.getStringWidth(part);
    }

    /** As much of the text as fits, never a part of a picture. */
    public static String trim(String text, int width, FontRenderer font) {
        if (!hasIcons(text)) return font.trimStringToWidth(text, width);
        return text.substring(0, countFitting(text, width, part -> getWidth(part, font)));
    }

    public static List<String> wrap(String text, int width, FontRenderer font) {
        return wrap(text, width, part -> getWidth(part, font));
    }

    static List<String> wrap(String text, int width, ToIntFunction<String> measure) {
        List<String> lines = new ArrayList<>();
        String codes = "";
        for (String line : text.split("\n", -1)) {
            String left = codes + line;
            while (true) {
                int end = countFitting(left, width, measure);
                if (end >= left.length()) break;
                int space = left.charAt(end) == ' ' ? end : left.lastIndexOf(' ', end);
                // Languages without spaces, and words that are too long.
                if (space <= 0) space = end;
                String shown = left.substring(0, space);
                lines.add(shown);
                left = FormatCodes.last(shown)
                    + (left.charAt(space) == ' ' ? left.substring(space + 1) : left.substring(space));
            }
            lines.add(left);
            codes = FormatCodes.last(left);
        }
        return lines;
    }

    /** At least one letter or picture. */
    private static int countFitting(String text, int width, ToIntFunction<String> measure) {
        int end = 0;
        int used = 0;
        boolean isFirst = true;
        Matcher found = ICON.matcher(text);
        while (end < text.length()) {
            int next = end + 1;
            if (text.charAt(end) == CODE && next < text.length()) {
                end += 2;
                continue;
            }
            if (text.charAt(end) == '{' && found.find(end) && found.start() == end) next = found.end();
            used += measure.applyAsInt(text.substring(end, next));
            if (used > width && !isFirst) return end;
            isFirst = false;
            end = next;
        }
        return end;
    }
}
