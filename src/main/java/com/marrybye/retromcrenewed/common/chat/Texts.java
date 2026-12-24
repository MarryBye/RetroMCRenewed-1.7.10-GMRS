package com.marrybye.retromcrenewed.common.chat;

import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

import com.marrybye.retromcrenewed.common.brigadier.Message;

/** Texts of 26.4. Their keys have a prefix, because 1.7.10 and mods use some of them for other sentences. */
public final class Texts {

    private static final String PREFIX = "retromcrenewed.";

    private Texts() {}

    public static ChatComponentTranslation tr(String key, Object... args) {
        return new ChatComponentTranslation(PREFIX + key, args);
    }

    public static Message message(String key, Object... args) {
        return new TextMessage(tr(key, args));
    }

    public static Message message(IChatComponent text) {
        return new TextMessage(text);
    }

    public static IChatComponent fromMessage(Message message) {
        return message instanceof TextMessage text ? text.component : new ChatComponentText(message.getString());
    }

    private static final class TextMessage implements Message {

        private final IChatComponent component;

        TextMessage(IChatComponent component) {
            this.component = component;
        }

        @Override
        public String getString() {
            return this.component.getUnformattedText();
        }

        @Override
        public String toString() {
            return getString();
        }
    }
}
