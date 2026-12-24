package com.marrybye.retromcrenewed.api.chat;

import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import com.marrybye.retromcrenewed.common.chat.ClickActions;
import com.marrybye.retromcrenewed.common.chat.Texts;

/** Texts that do something when they are clicked in the chat. Mods and servers can use it for their own messages. */
public final class ClickableText {

    private ClickableText() {}

    /** Runs a command, or says something if the text has no slash. */
    public static IChatComponent run(IChatComponent text, String command, IChatComponent tooltip) {
        return with(text, ClickEvent.Action.RUN_COMMAND, command, tooltip);
    }

    /** Puts a command into the chat field. */
    public static IChatComponent suggest(IChatComponent text, String command, IChatComponent tooltip) {
        return with(text, ClickEvent.Action.SUGGEST_COMMAND, command, tooltip);
    }

    /** Coordinates in brackets that lead there, as /locate shows them. The height can be "~". */
    public static IChatComponent coordinates(int x, String y, int z) {
        IChatComponent text = new ChatComponentText("[").appendSibling(Texts.tr("chat.coordinates", x, y, z))
            .appendText("]");
        text.getChatStyle()
            .setColor(EnumChatFormatting.GREEN);
        return suggest(text, "/tp @s " + x + " " + y + " " + z, Texts.tr("chat.coordinates.tooltip"));
    }

    /** ComponentUtils.copyOnClickText of 26.4. 1.7.10 has no event for it, so ClickActions adds one. */
    public static IChatComponent copyOnClick(String value) {
        IChatComponent text = new ChatComponentText("[" + value + "]");
        text.getChatStyle()
            .setColor(EnumChatFormatting.GREEN);
        return with(text, ClickActions.COPY_TO_CLIPBOARD, value, Texts.tr("chat.copy.click"));
    }

    private static IChatComponent with(IChatComponent text, ClickEvent.Action action, String value,
        IChatComponent tooltip) {
        text.getChatStyle()
            .setChatClickEvent(new ClickEvent(action, value));
        if (tooltip != null) text.getChatStyle()
            .setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, tooltip));
        return text;
    }
}
