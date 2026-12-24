package com.marrybye.retromcrenewed.modules.commands;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;

/** Reads names like minecraft:stone. Mods of 1.7.10 also use capital letters, and spaces, which need quotes. */
public final class Ids {

    private Ids() {}

    public static String read(StringReader reader) throws CommandSyntaxException {
        if (reader.canRead() && reader.peek() == '"') return reader.readQuotedString();
        int start = reader.getCursor();
        while (reader.canRead() && isAllowed(reader.peek())) reader.skip();
        return reader.getString()
            .substring(start, reader.getCursor());
    }

    private static boolean isAllowed(char c) {
        return c > ' ' && "[]{}=,!\"'".indexOf(c) < 0;
    }

    public static String quoteIfRequired(String id) {
        for (int i = 0; i < id.length(); i++) {
            if (!isAllowed(id.charAt(i))) return '"' + id.replace("\\", "\\\\")
                .replace("\"", "\\\"") + '"';
        }
        return id;
    }

    public static String withNamespace(String id) {
        return id.indexOf(':') < 0 ? "minecraft:" + id : id;
    }
}
