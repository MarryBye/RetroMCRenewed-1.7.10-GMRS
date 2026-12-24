package com.marrybye.retromcrenewed.modules.commands.network;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.IChatComponent;

import com.marrybye.retromcrenewed.common.brigadier.context.StringRange;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestion;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandsModule;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public final class SuggestionReply implements IMessage {

    /** As in 26.4. */
    private static final int MAX_SUGGESTIONS = 1000;

    private int id;
    private Suggestions suggestions;

    public SuggestionReply() {}

    public SuggestionReply(int id, Suggestions suggestions) {
        this.id = id;
        this.suggestions = suggestions;
    }

    @Override
    public void fromBytes(ByteBuf in) {
        this.id = in.readInt();
        StringRange range = new StringRange(in.readInt(), in.readInt());
        List<Suggestion> list = new ArrayList<>();
        for (int i = in.readShort(); i > 0; i--) {
            String text = ByteBufUtils.readUTF8String(in);
            String tooltip = ByteBufUtils.readUTF8String(in);
            list.add(
                new Suggestion(
                    range,
                    text,
                    tooltip.isEmpty() ? null : Texts.message(IChatComponent.Serializer.func_150699_a(tooltip))));
        }
        this.suggestions = new Suggestions(range, list);
    }

    @Override
    public void toBytes(ByteBuf out) {
        out.writeInt(this.id);
        out.writeInt(
            this.suggestions.getRange()
                .getStart());
        out.writeInt(
            this.suggestions.getRange()
                .getEnd());
        List<Suggestion> list = this.suggestions.getList();
        int count = Math.min(list.size(), MAX_SUGGESTIONS);
        out.writeShort(count);
        for (Suggestion suggestion : list.subList(0, count)) {
            ByteBufUtils.writeUTF8String(out, suggestion.getText());
            ByteBufUtils.writeUTF8String(
                out,
                suggestion.getTooltip() == null ? ""
                    : IChatComponent.Serializer.func_150696_a(Texts.fromMessage(suggestion.getTooltip())));
        }
    }

    public static final class Handler implements IMessageHandler<SuggestionReply, IMessage> {

        @Override
        public IMessage onMessage(SuggestionReply message, MessageContext context) {
            CommandsModule.getInstance()
                .receiveSuggestions(message.id, message.suggestions);
            return null;
        }
    }
}
