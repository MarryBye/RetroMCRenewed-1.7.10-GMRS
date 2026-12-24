package com.marrybye.retromcrenewed.modules.commands;

import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;

import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;

/** Who types a command: the player on the client, or the source of the command on the server. */
public interface SuggestionContext {

    Collection<String> onlinePlayerNames();

    /** The entity that the player looks at. */
    default Collection<String> selectedEntities() {
        return Collections.emptyList();
    }

    Collection<String> allTeams();

    Collection<String> availableSounds();

    default Collection<TextCoordinates> relevantCoordinates() {
        return Collections.singleton(TextCoordinates.DEFAULT_GLOBAL);
    }

    default Collection<TextCoordinates> absoluteCoordinates() {
        return Collections.singleton(TextCoordinates.DEFAULT_GLOBAL);
    }

    boolean allowsSelectors();

    /** Asks the server, which knows more than the client. */
    CompletableFuture<Suggestions> customSuggestion(CommandContext<?> context);

    final class TextCoordinates {

        public static final TextCoordinates DEFAULT_LOCAL = new TextCoordinates("^", "^", "^");
        public static final TextCoordinates DEFAULT_GLOBAL = new TextCoordinates("~", "~", "~");

        final String x;
        final String y;
        final String z;

        public TextCoordinates(String x, String y, String z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }
}
