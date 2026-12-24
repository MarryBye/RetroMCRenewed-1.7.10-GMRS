package com.marrybye.retromcrenewed.modules.commands.arguments;

import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.common.ForgeHooks;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.TextParser;
import com.marrybye.retromcrenewed.modules.commands.selector.EntitySelector;
import com.marrybye.retromcrenewed.modules.commands.selector.EntitySelectorParser;

/** The rest of the line. Selectors in it become names if the sender may use them. */
public final class MessageArgument extends ModArgument<MessageArgument.Text> {

    public static final class Text {

        private final String text;

        Text(String text) {
            this.text = text;
        }

        IChatComponent resolve(CommandSource source) throws CommandSyntaxException {
            IChatComponent result = new ChatComponentText("");
            StringReader reader = new StringReader(this.text);
            int plain = 0;
            while (source.allowsSelectors() && reader.canRead()) {
                int start = reader.getCursor();
                if (reader.read() != '@' || !reader.canRead() || "parsen".indexOf(reader.peek()) < 0) continue;
                reader.setCursor(start);
                EntitySelector selector = new EntitySelectorParser(reader, true).parse();
                addText(result, this.text.substring(plain, start));
                result.appendSibling(TextParser.joinNames(selector.findEntities(source)));
                plain = reader.getCursor();
            }
            addText(result, this.text.substring(plain));
            return result;
        }

        private static void addText(IChatComponent result, String text) {
            if (!text.isEmpty()) result.appendSibling(ForgeHooks.newChatWithLinks(text));
        }
    }

    public static IChatComponent get(CommandContext<CommandSource> context, String name) throws CommandSyntaxException {
        return context.getArgument(name, Text.class)
            .resolve(context.getSource());
    }

    @Override
    public Text parse(StringReader reader) {
        String text = reader.getRemaining();
        reader.setCursor(reader.getTotalLength());
        return new Text(text);
    }
}
