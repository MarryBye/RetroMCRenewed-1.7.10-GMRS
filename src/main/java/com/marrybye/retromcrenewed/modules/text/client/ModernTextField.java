package com.marrybye.retromcrenewed.modules.text.client;

import java.util.function.Consumer;

/** What the {@code EditBox} of 26.4 has and the text field of 1.7.10 lacks. Every {@code GuiTextField} is one. */
public interface ModernTextField {

    /** Gives a part of the text its colours. */
    interface Formatter {

        /**
         * @param text   the part that is drawn
         * @param offset where it starts in the whole text
         * @return the same letters with formatting codes, or null to leave them as they are
         */
        String format(String text, int offset);
    }

    void text$setFormatter(Formatter formatter);

    /** Called after every change of the text, whoever makes it. */
    void text$setResponder(Consumer<String> responder);

    /** Grey text after the end of the input, or null. */
    void text$setSuggestion(String suggestion);

    /** Where a letter would be if the text was not scrolled. */
    int text$getScreenX(int index);
}
