package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.arguments.DoubleArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.builder.ArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.builder.RequiredArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.IdTable;
import com.marrybye.retromcrenewed.modules.commands.Ids;
import com.marrybye.retromcrenewed.modules.commands.Suggest;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.NameArgument;

/** Attributes have the names of 26.4 as well as those of 1.7.10. */
final class AttributeCommand {

    private static final DynamicCommandExceptionType ERROR_NOT_LIVING = Errors
        .dynamic("commands.attribute.failed.entity");
    private static final Dynamic2CommandExceptionType ERROR_NO_ATTRIBUTE = Errors
        .dynamic2("commands.attribute.failed.no_attribute");
    private static final Dynamic3CommandExceptionType ERROR_NO_MODIFIER = Errors
        .dynamic3("commands.attribute.failed.no_modifier");
    private static final Dynamic3CommandExceptionType ERROR_PRESENT = Errors
        .dynamic3("commands.attribute.failed.modifier_already_present");

    private static final String[] OPERATIONS = { "add_value", "add_multiplied_base", "add_multiplied_total" };

    private interface Reader {

        int read(CommandContext<CommandSource> context, double scale) throws CommandSyntaxException;
    }

    private AttributeCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        RequiredArgumentBuilder<CommandSource, Double> value = Commands
            .argument("value", DoubleArgumentType.doubleArg());
        for (int i = 0; i < OPERATIONS.length; i++) {
            int operation = i;
            value.then(
                Commands.literal(OPERATIONS[i])
                    .executes(c -> addModifier(c, operation)));
        }
        dispatcher.register(
            Commands.command("attribute", CommandSource.GAMEMASTERS)
                .then(
                    Commands.argument("target", EntityArgument.entity())
                        .then(
                            Commands.argument("attribute", new NameArgument(NameArgument.Kind.ID))
                                .suggests(AttributeCommand::suggestAttributes)
                                .then(withScale(Commands.literal("get"), AttributeCommand::getValue))
                                .then(
                                    Commands.literal("base")
                                        .then(
                                            Commands.literal("set")
                                                .then(
                                                    Commands.argument("value", DoubleArgumentType.doubleArg())
                                                        .executes(AttributeCommand::setBase)))
                                        .then(withScale(Commands.literal("get"), AttributeCommand::getBase))
                                        .then(
                                            Commands.literal("reset")
                                                .executes(AttributeCommand::resetBase)))
                                .then(
                                    Commands.literal("modifier")
                                        .then(
                                            Commands.literal("add")
                                                .then(
                                                    Commands.argument("id", new NameArgument(NameArgument.Kind.ID))
                                                        .then(value)))
                                        .then(
                                            Commands.literal("remove")
                                                .then(modifierId().executes(AttributeCommand::removeModifier)))
                                        .then(
                                            Commands.literal("value")
                                                .then(
                                                    Commands.literal("get")
                                                        .then(
                                                            withScale(
                                                                modifierId(),
                                                                AttributeCommand::getModifier))))))));
    }

    private static ArgumentBuilder<CommandSource, ?> withScale(ArgumentBuilder<CommandSource, ?> parent,
        Reader reader) {
        return parent.executes(c -> reader.read(c, 1.0))
            .then(
                Commands.argument("scale", DoubleArgumentType.doubleArg())
                    .executes(c -> reader.read(c, DoubleArgumentType.getDouble(c, "scale"))));
    }

    private static RequiredArgumentBuilder<CommandSource, String> modifierId() {
        return Commands.argument("id", new NameArgument(NameArgument.Kind.ID))
            .suggests((c, builder) -> {
                List<String> ids = new ArrayList<>();
                for (AttributeModifier modifier : modifiers(attribute(c))) ids.add(id(modifier));
                return Suggest.ids(ids, builder);
            });
    }

    @SuppressWarnings("unchecked")
    private static Collection<IAttributeInstance> attributes(Entity entity) throws CommandSyntaxException {
        if (!(entity instanceof EntityLivingBase living)) throw ERROR_NOT_LIVING.create(Commands.name(entity));
        return living.getAttributeMap()
            .getAllAttributes();
    }

    /** generic.maxHealth is max_health since 1.21. */
    private static String modernName(IAttributeInstance attribute) {
        String name = attribute.getAttribute()
            .getAttributeUnlocalizedName();
        if (name.equals("zombie.spawnReinforcements")) return "minecraft:spawn_reinforcements";
        return "minecraft:" + IdTable.snakeCase(name.substring(name.lastIndexOf('.') + 1));
    }

    private static CompletableFuture<Suggestions> suggestAttributes(CommandContext<CommandSource> context,
        SuggestionsBuilder builder) throws CommandSyntaxException {
        Set<String> ids = new LinkedHashSet<>();
        for (Entity entity : EntityArgument.getOptionalEntities(context, "target"))
            for (IAttributeInstance attribute : attributes(entity)) ids.add(modernName(attribute));
        return Suggest.ids(ids, builder);
    }

    private static IAttributeInstance attribute(CommandContext<CommandSource> context) throws CommandSyntaxException {
        Entity target = EntityArgument.getEntity(context, "target");
        String name = NameArgument.get(context, "attribute");
        for (IAttributeInstance attribute : attributes(target)) {
            if (modernName(attribute).equals(Ids.withNamespace(name)) || attribute.getAttribute()
                .getAttributeUnlocalizedName()
                .equalsIgnoreCase(name)) return attribute;
        }
        throw ERROR_NO_ATTRIBUTE.create(Commands.name(target), name);
    }

    private static IChatComponent describe(IAttributeInstance attribute) {
        return new ChatComponentTranslation(
            "attribute.name." + attribute.getAttribute()
                .getAttributeUnlocalizedName());
    }

    private static IChatComponent target(CommandContext<CommandSource> context) throws CommandSyntaxException {
        return Commands.name(EntityArgument.getEntity(context, "target"));
    }

    @SuppressWarnings("unchecked")
    private static Collection<AttributeModifier> modifiers(IAttributeInstance attribute) {
        return attribute.func_111122_c();
    }

    /** Modifiers of 1.7.10 have a name and an unique number, those of 26.4 only a name. */
    private static String id(AttributeModifier modifier) {
        return "minecraft:" + IdTable.snakeCase(
            modifier.getName()
                .replace(' ', '_')
                .replaceFirst("^minecraft:", ""));
    }

    private static AttributeModifier modifier(CommandContext<CommandSource> context, IAttributeInstance attribute)
        throws CommandSyntaxException {
        String id = Ids.withNamespace(NameArgument.get(context, "id"));
        for (AttributeModifier modifier : modifiers(attribute)) if (id(modifier).equals(id)) return modifier;
        throw ERROR_NO_MODIFIER.create(describe(attribute), target(context), id);
    }

    private static int answer(CommandContext<CommandSource> context, String key, Object... args) {
        context.getSource()
            .sendSuccess(Texts.tr("commands.attribute." + key + ".success", args), false);
        return 1;
    }

    private static int getValue(CommandContext<CommandSource> context, double scale) throws CommandSyntaxException {
        IAttributeInstance attribute = attribute(context);
        double value = attribute.getAttributeValue();
        answer(context, "value.get", describe(attribute), target(context), value);
        return (int) (value * scale);
    }

    private static int getBase(CommandContext<CommandSource> context, double scale) throws CommandSyntaxException {
        IAttributeInstance attribute = attribute(context);
        double value = attribute.getBaseValue();
        answer(context, "base_value.get", describe(attribute), target(context), value);
        return (int) (value * scale);
    }

    private static int setBase(CommandContext<CommandSource> context) throws CommandSyntaxException {
        IAttributeInstance attribute = attribute(context);
        double value = DoubleArgumentType.getDouble(context, "value");
        attribute.setBaseValue(value);
        return answer(context, "base_value.set", describe(attribute), target(context), value);
    }

    private static int resetBase(CommandContext<CommandSource> context) throws CommandSyntaxException {
        IAttributeInstance attribute = attribute(context);
        // A new entity of the same kind knows its own values.
        Entity target = EntityArgument.getEntity(context, "target");
        double value = attribute.getAttribute()
            .getDefaultValue();
        String type = EntityList.getEntityString(target);
        Entity fresh = type == null ? null : EntityList.createEntityByName(type, target.worldObj);
        if (fresh != null) for (IAttributeInstance other : attributes(fresh)) if (other.getAttribute()
            .getAttributeUnlocalizedName()
            .equals(
                attribute.getAttribute()
                    .getAttributeUnlocalizedName()))
            value = other.getBaseValue();
        attribute.setBaseValue(value);
        return answer(context, "base_value.reset", describe(attribute), target(context), value);
    }

    private static int getModifier(CommandContext<CommandSource> context, double scale) throws CommandSyntaxException {
        IAttributeInstance attribute = attribute(context);
        AttributeModifier modifier = modifier(context, attribute);
        answer(context, "modifier.value.get", id(modifier), describe(attribute), target(context), modifier.getAmount());
        return (int) (modifier.getAmount() * scale);
    }

    private static int addModifier(CommandContext<CommandSource> context, int operation) throws CommandSyntaxException {
        IAttributeInstance attribute = attribute(context);
        String id = Ids.withNamespace(NameArgument.get(context, "id"));
        for (AttributeModifier modifier : modifiers(attribute))
            if (id(modifier).equals(id)) throw ERROR_PRESENT.create(id, describe(attribute), target(context));
        attribute.applyModifier(new AttributeModifier(id, DoubleArgumentType.getDouble(context, "value"), operation));
        return answer(context, "modifier.add", id, describe(attribute), target(context));
    }

    private static int removeModifier(CommandContext<CommandSource> context) throws CommandSyntaxException {
        IAttributeInstance attribute = attribute(context);
        AttributeModifier modifier = modifier(context, attribute);
        attribute.removeModifier(modifier);
        return answer(context, "modifier.remove", id(modifier), describe(attribute), target(context));
    }
}
