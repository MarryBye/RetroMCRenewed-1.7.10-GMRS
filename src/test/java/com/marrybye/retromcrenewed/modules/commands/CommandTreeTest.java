package com.marrybye.retromcrenewed.modules.commands;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.junit.Before;
import org.junit.Test;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.arguments.IntegerArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.builder.LiteralArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.builder.RequiredArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestion;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.tree.LiteralCommandNode;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.GameModeArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.PositionArgument;
import com.marrybye.retromcrenewed.modules.commands.network.CommandTree;

/** What a client offers after it got the commands from the server. */
public class CommandTreeTest {

    private static final SuggestionContext PLAYER = new SuggestionContext() {

        @Override
        public Collection<String> onlinePlayerNames() {
            return Collections.singleton("Steve");
        }

        @Override
        public Collection<String> allTeams() {
            return Collections.emptyList();
        }

        @Override
        public Collection<String> availableSounds() {
            return Collections.emptyList();
        }

        @Override
        public boolean allowsSelectors() {
            return true;
        }

        @Override
        public CompletableFuture<Suggestions> customSuggestion(CommandContext<?> context) {
            return Suggestions.empty();
        }
    };

    private CommandDispatcher<SuggestionContext> client;

    @Before
    public void sendTree() {
        CommandDispatcher<CommandSource> server = new CommandDispatcher<>();
        server.register(
            LiteralArgumentBuilder.<CommandSource>literal("gamemode")
                .then(
                    RequiredArgumentBuilder.<CommandSource, Object>argument("gamemode", cast(new GameModeArgument()))
                        .executes(context -> 1)
                        .then(
                            RequiredArgumentBuilder
                                .<CommandSource, Object>argument("target", cast(EntityArgument.players()))
                                .executes(context -> 1))));
        LiteralCommandNode<CommandSource> teleport = server.register(
            LiteralArgumentBuilder.<CommandSource>literal("teleport")
                .then(
                    RequiredArgumentBuilder.<CommandSource, Object>argument("location", cast(PositionArgument.vec3()))
                        .executes(context -> 1)));
        server.register(
            LiteralArgumentBuilder.<CommandSource>literal("tp")
                .redirect(teleport));
        server.register(
            LiteralArgumentBuilder.<CommandSource>literal("count")
                .then(
                    RequiredArgumentBuilder
                        .<CommandSource, Integer>argument("number", IntegerArgumentType.integer(1, 64))));
        server.register(
            LiteralArgumentBuilder.<CommandSource>literal("hidden")
                .requires(source -> false));
        this.client = new CommandDispatcher<>(CommandTree.read(CommandTree.write(server.getRoot(), null)));
    }

    @SuppressWarnings("unchecked")
    private static com.marrybye.retromcrenewed.common.brigadier.arguments.ArgumentType<Object> cast(
        com.marrybye.retromcrenewed.common.brigadier.arguments.ArgumentType<?> type) {
        return (com.marrybye.retromcrenewed.common.brigadier.arguments.ArgumentType<Object>) type;
    }

    private List<String> suggest(String input) {
        List<String> texts = new ArrayList<>();
        for (Suggestion suggestion : this.client.getCompletionSuggestions(this.client.parse(input, PLAYER))
            .join()
            .getList()) texts.add(suggestion.getText());
        return texts;
    }

    @Test
    public void suggestsCommandsThatMayBeUsed() {
        assertTrue(suggest("").contains("gamemode"));
        assertFalse(suggest("").contains("hidden"));
    }

    @Test
    public void suggestsModesByName() {
        assertTrue(suggest("gamemode ").contains("creative"));
        assertEquals(Collections.singletonList("creative"), suggest("gamemode cr"));
    }

    @Test
    public void suggestsPlayersAndSelectors() {
        List<String> targets = suggest("gamemode creative ");
        assertTrue(targets.contains("Steve"));
        assertTrue(targets.contains("@a"));
        assertTrue(suggest("gamemode creative @a[").contains("distance="));
        assertTrue(suggest("gamemode creative @a[gamemode=").contains("creative"));
    }

    @Test
    public void followsRedirects() {
        assertTrue(suggest("tp ").contains("~ ~ ~"));
    }

    @Test
    public void keepsLimitsOfNumbers() {
        assertTrue(
            this.client.parse("count 64", PLAYER)
                .getExceptions()
                .isEmpty());
        assertFalse(
            this.client.parse("count 65", PLAYER)
                .getExceptions()
                .isEmpty());
    }
}
