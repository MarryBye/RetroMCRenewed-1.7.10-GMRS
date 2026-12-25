package com.marrybye.retromcrenewed.migrator;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.Properties;

/** Texts in the language of the computer, or in English. */
final class Messages {

    private static final Properties TEXTS = new Properties();

    static {
        load("en");
        load(
            Locale.getDefault()
                .getLanguage());
    }

    private Messages() {}

    private static void load(String language) {
        try (InputStream in = Messages.class.getResourceAsStream("/messages_" + language + ".properties")) {
            if (in != null) TEXTS.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    static String get(String key, Object... values) {
        return MessageFormat.format(TEXTS.getProperty(key, key), values);
    }
}
