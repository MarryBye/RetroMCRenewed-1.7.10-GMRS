package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.arguments.IntegerArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.builder.ArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.ResponseTracker;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.GameIdArgument;

/** Without the option to hide particles, which effects of 1.7.10 do not have. */
final class EffectCommand {

    /** The client of 1.7.10 shows this as a time without end. */
    private static final int INFINITE = Integer.MAX_VALUE;

    private static final Dynamic2CommandExceptionType ERROR_GIVE = Errors
        .dynamic2("commands.effect.give.failed.single");
    private static final Dynamic2CommandExceptionType ERROR_GIVE_MULTIPLE = Errors
        .dynamic2("commands.effect.give.failed.multiple");
    private static final SimpleCommandExceptionType ERROR_CLEAR_ALL = Errors
        .simple("commands.effect.clear.everything.failed");
    private static final DynamicCommandExceptionType ERROR_CLEAR = Errors
        .dynamic("commands.effect.clear.specific.failed.single");
    private static final DynamicCommandExceptionType ERROR_CLEAR_MULTIPLE = Errors
        .dynamic("commands.effect.clear.specific.failed.multiple");

    private EffectCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            Commands.command("effect", CommandSource.GAMEMASTERS)
                .then(
                    Commands.literal("clear")
                        .executes(
                            c -> clearAll(
                                c.getSource(),
                                Collections.singletonList(
                                    c.getSource()
                                        .getEntityOrThrow())))
                        .then(
                            Commands.argument("targets", EntityArgument.entities())
                                .executes(c -> clearAll(c.getSource(), EntityArgument.getEntities(c, "targets")))
                                .then(
                                    Commands.argument("effect", new GameIdArgument(GameIdArgument.Kind.EFFECT))
                                        .executes(EffectCommand::clear))))
                .then(
                    Commands.literal("give")
                        .then(
                            Commands.argument("targets", EntityArgument.entities())
                                .then(
                                    Commands.argument("effect", new GameIdArgument(GameIdArgument.Kind.EFFECT))
                                        .executes(c -> give(c, null, 0))
                                        .then(
                                            withAmplifier(
                                                Commands.argument("seconds", IntegerArgumentType.integer(1, 1000000)),
                                                c -> IntegerArgumentType.getInteger(c, "seconds")))
                                        .then(withAmplifier(Commands.literal("infinite"), c -> -1))))));
    }

    private static ArgumentBuilder<CommandSource, ?> withAmplifier(ArgumentBuilder<CommandSource, ?> duration,
        Function<CommandContext<CommandSource>, Integer> seconds) {
        return duration.executes(c -> give(c, seconds.apply(c), 0))
            .then(
                Commands.argument("amplifier", IntegerArgumentType.integer(0, 255))
                    .executes(c -> give(c, seconds.apply(c), IntegerArgumentType.getInteger(c, "amplifier"))));
    }

    private static Potion effect(CommandContext<CommandSource> context) {
        return (Potion) context.getArgument("effect", Object.class);
    }

    private static int give(CommandContext<CommandSource> context, Integer seconds, int amplifier)
        throws CommandSyntaxException {
        Potion effect = effect(context);
        int duration = effect.isInstant() ? 1 : seconds == null ? 600 : seconds < 0 ? INFINITE : seconds * 20;
        ResponseTracker<Entity> tracker = new ResponseTracker<>();
        for (Entity entity : EntityArgument.getEntities(context, "targets")) {
            PotionEffect added = new PotionEffect(effect.id, duration, amplifier);
            tracker.track(entity, entity instanceof EntityLivingBase living && add(living, added));
        }
        if (tracker.totalValue() == 0) throw tracker.<CommandSyntaxException>forAll(
            entity -> ERROR_GIVE.create(1, Commands.name(entity)),
            count -> ERROR_GIVE_MULTIPLE.create(1, count));
        return tracker.sendFeedback(
            context.getSource(),
            true,
            entity -> Texts.tr("commands.effect.give.success.single", 1, Commands.name(entity)),
            count -> Texts.tr("commands.effect.give.success.multiple", 1, count));
    }

    private static boolean add(EntityLivingBase entity, PotionEffect effect) {
        if (!entity.isPotionApplicable(effect)) return false;
        PotionEffect old = entity.getActivePotionEffect(Potion.potionTypes[effect.getPotionID()]);
        if (old != null && (old.getAmplifier() > effect.getAmplifier()
            || old.getAmplifier() == effect.getAmplifier() && old.getDuration() >= effect.getDuration())) return false;
        entity.addPotionEffect(effect);
        return true;
    }

    private static int clearAll(CommandSource source, List<? extends Entity> entities) throws CommandSyntaxException {
        ResponseTracker<Entity> tracker = new ResponseTracker<>();
        for (Entity entity : entities) {
            boolean cleared = entity instanceof EntityLivingBase living && !living.getActivePotionEffects()
                .isEmpty();
            if (cleared) ((EntityLivingBase) entity).clearActivePotions();
            tracker.track(entity, cleared);
        }
        return tracker.sendFeedback(
            source,
            true,
            ERROR_CLEAR_ALL,
            entity -> Texts.tr("commands.effect.clear.everything.success.single", Commands.name(entity)),
            count -> Texts.tr("commands.effect.clear.everything.success.multiple", count));
    }

    private static int clear(CommandContext<CommandSource> context) throws CommandSyntaxException {
        Potion effect = effect(context);
        ResponseTracker<Entity> tracker = new ResponseTracker<>();
        for (Entity entity : EntityArgument.getEntities(context, "targets")) {
            boolean active = entity instanceof EntityLivingBase living && living.isPotionActive(effect);
            if (active) ((EntityLivingBase) entity).removePotionEffect(effect.id);
            tracker.track(entity, active);
        }
        if (tracker.totalValue() == 0) throw tracker.<CommandSyntaxException>forAll(
            entity -> ERROR_CLEAR.create(Commands.name(entity)),
            ERROR_CLEAR_MULTIPLE::create);
        return tracker.sendFeedback(
            context.getSource(),
            true,
            entity -> Texts.tr("commands.effect.clear.specific.success.single", 1, Commands.name(entity)),
            count -> Texts.tr("commands.effect.clear.specific.success.multiple", 1, count));
    }
}
