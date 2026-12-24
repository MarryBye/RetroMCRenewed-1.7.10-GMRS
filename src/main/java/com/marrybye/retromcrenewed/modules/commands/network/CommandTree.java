package com.marrybye.retromcrenewed.modules.commands.network;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.marrybye.retromcrenewed.common.brigadier.arguments.ArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.builder.ArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.builder.LiteralArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.builder.RequiredArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.tree.ArgumentCommandNode;
import com.marrybye.retromcrenewed.common.brigadier.tree.CommandNode;
import com.marrybye.retromcrenewed.common.brigadier.tree.LiteralCommandNode;
import com.marrybye.retromcrenewed.common.brigadier.tree.RootCommandNode;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;
import com.marrybye.retromcrenewed.modules.commands.arguments.ArgumentTypes;

import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

/**
 * The commands that a player may use, as ClientboundCommandsPacket of 26.4 sends them. With them the client reads and
 * suggests commands by itself.
 */
public final class CommandTree {

    private static final int TYPE = 3;
    private static final int LITERAL = 1;
    private static final int ARGUMENT = 2;
    private static final int EXECUTABLE = 4;
    private static final int REDIRECT = 8;
    private static final int SUGGESTIONS = 16;

    private CommandTree() {}

    public static byte[] write(RootCommandNode<CommandSource> root, CommandSource source) {
        Map<CommandNode<CommandSource>, Integer> numbers = new LinkedHashMap<>();
        Deque<CommandNode<CommandSource>> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            CommandNode<CommandSource> node = queue.poll();
            if (numbers.containsKey(node)) continue;
            numbers.put(node, numbers.size());
            queue.addAll(usable(node, source));
            if (node.getRedirect() != null) queue.add(node.getRedirect());
        }
        ByteBuf out = Unpooled.buffer();
        ByteBufUtils.writeVarInt(out, numbers.size(), 5);
        for (CommandNode<CommandSource> node : numbers.keySet()) write(out, node, numbers, source);
        byte[] bytes = new byte[out.readableBytes()];
        out.readBytes(bytes);
        return bytes;
    }

    private static List<CommandNode<CommandSource>> usable(CommandNode<CommandSource> node, CommandSource source) {
        List<CommandNode<CommandSource>> result = new ArrayList<>();
        for (CommandNode<CommandSource> child : node.getChildren()) if (child.canUse(source)) result.add(child);
        return result;
    }

    private static void write(ByteBuf out, CommandNode<CommandSource> node,
        Map<CommandNode<CommandSource>, Integer> numbers, CommandSource source) {
        ArgumentCommandNode<CommandSource, ?> argument = node instanceof ArgumentCommandNode
            ? (ArgumentCommandNode<CommandSource, ?>) node
            : null;
        boolean asksServer = argument != null && argument.getCustomSuggestions() != null;
        int flags = argument != null ? ARGUMENT : node instanceof LiteralCommandNode ? LITERAL : 0;
        if (node.getCommand() != null) flags |= EXECUTABLE;
        if (node.getRedirect() != null) flags |= REDIRECT;
        if (asksServer) flags |= SUGGESTIONS;
        out.writeByte(flags);
        List<CommandNode<CommandSource>> children = usable(node, source);
        ByteBufUtils.writeVarInt(out, children.size(), 5);
        for (CommandNode<CommandSource> child : children) ByteBufUtils.writeVarInt(out, numbers.get(child), 5);
        if (node.getRedirect() != null) ByteBufUtils.writeVarInt(out, numbers.get(node.getRedirect()), 5);
        if ((flags & TYPE) != 0) ByteBufUtils.writeUTF8String(out, node.getName());
        if (argument != null) ArgumentTypes.write(out, argument.getType());
    }

    private static final class Entry {

        int flags;
        int[] children;
        int redirect = -1;
        String name;
        ArgumentType<?> type;
        CommandNode<SuggestionContext> node;
    }

    public static RootCommandNode<SuggestionContext> read(byte[] bytes) {
        ByteBuf in = Unpooled.wrappedBuffer(bytes);
        Entry[] entries = new Entry[ByteBufUtils.readVarInt(in, 5)];
        for (int i = 0; i < entries.length; i++) {
            Entry entry = entries[i] = new Entry();
            entry.flags = in.readByte();
            entry.children = new int[ByteBufUtils.readVarInt(in, 5)];
            for (int j = 0; j < entry.children.length; j++) entry.children[j] = ByteBufUtils.readVarInt(in, 5);
            if ((entry.flags & REDIRECT) != 0) entry.redirect = ByteBufUtils.readVarInt(in, 5);
            if ((entry.flags & TYPE) != 0) entry.name = ByteBufUtils.readUTF8String(in);
            if ((entry.flags & TYPE) == ARGUMENT) entry.type = ArgumentTypes.read(in);
        }
        return (RootCommandNode<SuggestionContext>) resolve(entries, 0);
    }

    private static CommandNode<SuggestionContext> resolve(Entry[] entries, int number) {
        Entry entry = entries[number];
        if (entry.node != null) return entry.node;
        if ((entry.flags & TYPE) == 0) {
            entry.node = new RootCommandNode<>();
        } else {
            ArgumentBuilder<SuggestionContext, ?> builder = entry.type == null
                ? LiteralArgumentBuilder.literal(entry.name)
                : argument(entry);
            if (entry.redirect >= 0) builder.redirect(resolve(entries, entry.redirect));
            if ((entry.flags & EXECUTABLE) != 0) builder.executes(context -> 0);
            entry.node = builder.build();
        }
        for (int child : entry.children) entry.node.addChild(resolve(entries, child));
        return entry.node;
    }

    private static ArgumentBuilder<SuggestionContext, ?> argument(Entry entry) {
        RequiredArgumentBuilder<SuggestionContext, ?> builder = RequiredArgumentBuilder
            .argument(entry.name, entry.type);
        if ((entry.flags & SUGGESTIONS) != 0) builder.suggests(
            (context, suggestions) -> context.getSource()
                .customSuggestion(context));
        return builder;
    }
}
