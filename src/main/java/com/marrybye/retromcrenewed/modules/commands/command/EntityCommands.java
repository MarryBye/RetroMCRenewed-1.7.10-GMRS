package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.IChatComponent;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.arguments.FloatArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.arguments.StringArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.EntityTags;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.ResponseTracker;
import com.marrybye.retromcrenewed.modules.commands.Suggest;
import com.marrybye.retromcrenewed.modules.commands.arguments.ChoiceArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;

/** Short commands for entities: /tag, /ride and /damage. */
final class EntityCommands {

    private static final SimpleCommandExceptionType ERROR_ADD = Errors.simple("commands.tag.add.failed");
    private static final SimpleCommandExceptionType ERROR_REMOVE = Errors.simple("commands.tag.remove.failed");

    private static final DynamicCommandExceptionType ERROR_NOT_RIDING = Errors.dynamic("commands.ride.not_riding");
    private static final Dynamic2CommandExceptionType ERROR_ALREADY_RIDING = Errors
        .dynamic2("commands.ride.already_riding");
    private static final Dynamic2CommandExceptionType ERROR_MOUNT = Errors
        .dynamic2("commands.ride.mount.failure.generic");
    private static final SimpleCommandExceptionType ERROR_PLAYER = Errors
        .simple("commands.ride.mount.failure.cant_ride_players");
    private static final SimpleCommandExceptionType ERROR_LOOP = Errors.simple("commands.ride.mount.failure.loop");
    private static final SimpleCommandExceptionType ERROR_DIMENSION = Errors
        .simple("commands.ride.mount.failure.wrong_dimension");

    private static final SimpleCommandExceptionType ERROR_INVULNERABLE = Errors.simple("commands.damage.invulnerable");
    private static final Map<String, DamageSource> DAMAGE_TYPES = new LinkedHashMap<>();

    static {
        DAMAGE_TYPES.put("generic", DamageSource.generic);
        DAMAGE_TYPES.put("in_fire", DamageSource.inFire);
        DAMAGE_TYPES.put("on_fire", DamageSource.onFire);
        DAMAGE_TYPES.put("lava", DamageSource.lava);
        DAMAGE_TYPES.put("in_wall", DamageSource.inWall);
        DAMAGE_TYPES.put("drown", DamageSource.drown);
        DAMAGE_TYPES.put("starve", DamageSource.starve);
        DAMAGE_TYPES.put("cactus", DamageSource.cactus);
        DAMAGE_TYPES.put("fall", DamageSource.fall);
        DAMAGE_TYPES.put("out_of_world", DamageSource.outOfWorld);
        DAMAGE_TYPES.put("magic", DamageSource.magic);
        DAMAGE_TYPES.put("wither", DamageSource.wither);
        DAMAGE_TYPES.put("falling_anvil", DamageSource.anvil);
        DAMAGE_TYPES.put("falling_block", DamageSource.fallingBlock);
    }

    private EntityCommands() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            Commands.command("tag", CommandSource.GAMEMASTERS)
                .then(
                    Commands.argument("targets", EntityArgument.entities())
                        .then(
                            Commands.literal("add")
                                .then(
                                    Commands.argument("name", StringArgumentType.word())
                                        .executes(c -> changeTag(c, true))))
                        .then(
                            Commands.literal("remove")
                                .then(
                                    Commands.argument("name", StringArgumentType.word())
                                        .suggests((c, builder) -> Suggest.strings(tags(c), builder))
                                        .executes(c -> changeTag(c, false))))
                        .then(
                            Commands.literal("list")
                                .executes(EntityCommands::listTags))));
        dispatcher.register(
            Commands.command("ride", CommandSource.GAMEMASTERS)
                .then(
                    Commands.argument("target", EntityArgument.entity())
                        .then(
                            Commands.literal("mount")
                                .then(
                                    Commands.argument("vehicle", EntityArgument.entity())
                                        .executes(EntityCommands::mount)))
                        .then(
                            Commands.literal("dismount")
                                .executes(EntityCommands::dismount))));
        // Damage at a place, "at <location>", needs types of damage that know a place.
        dispatcher.register(
            Commands.command("damage", CommandSource.GAMEMASTERS)
                .then(
                    Commands.argument("target", EntityArgument.entity())
                        .then(
                            Commands.argument("amount", FloatArgumentType.floatArg(0.0F))
                                .executes(c -> damage(c, DamageSource.generic))
                                .then(
                                    Commands
                                        .argument(
                                            "damageType",
                                            new ChoiceArgument(
                                                "argument.id.unknown",
                                                new ArrayList<>(DAMAGE_TYPES.keySet())))
                                        .executes(c -> damage(c, DAMAGE_TYPES.get(type(c))))
                                        .then(
                                            Commands.literal("by")
                                                .then(
                                                    Commands.argument("entity", EntityArgument.entity())
                                                        .executes(c -> damageBy(c, "entity"))
                                                        .then(
                                                            Commands.literal("from")
                                                                .then(
                                                                    Commands.argument("cause", EntityArgument.entity())
                                                                        .executes(c -> damageBy(c, "cause"))))))))));
    }

    private static Set<String> tags(CommandContext<CommandSource> context) throws CommandSyntaxException {
        Set<String> tags = new LinkedHashSet<>();
        for (Entity entity : EntityArgument.getOptionalEntities(context, "targets"))
            tags.addAll(EntityTags.get(entity));
        return tags;
    }

    private static int changeTag(CommandContext<CommandSource> context, boolean add) throws CommandSyntaxException {
        String name = StringArgumentType.getString(context, "name");
        ResponseTracker<Entity> tracker = new ResponseTracker<>();
        for (Entity entity : EntityArgument.getEntities(context, "targets"))
            tracker.track(entity, add ? EntityTags.add(entity, name) : EntityTags.remove(entity, name));
        String key = add ? "commands.tag.add.success." : "commands.tag.remove.success.";
        return tracker.sendFeedback(
            context.getSource(),
            true,
            add ? ERROR_ADD : ERROR_REMOVE,
            entity -> Texts.tr(key + "single", name, Commands.name(entity)),
            count -> Texts.tr(key + "multiple", name, count));
    }

    private static int listTags(CommandContext<CommandSource> context) throws CommandSyntaxException {
        List<? extends Entity> entities = EntityArgument.getEntities(context, "targets");
        Set<String> tags = tags(context);
        IChatComponent text;
        if (entities.size() == 1) {
            IChatComponent name = Commands.name(entities.get(0));
            text = tags.isEmpty() ? Texts.tr("commands.tag.list.single.empty", name)
                : Texts.tr("commands.tag.list.single.success", name, tags.size(), Commands.list(tags));
        } else {
            text = tags.isEmpty() ? Texts.tr("commands.tag.list.multiple.empty", entities.size())
                : Texts.tr("commands.tag.list.multiple.success", entities.size(), tags.size(), Commands.list(tags));
        }
        context.getSource()
            .sendSuccess(text, false);
        return tags.size();
    }

    private static int mount(CommandContext<CommandSource> context) throws CommandSyntaxException {
        Entity target = EntityArgument.getEntity(context, "target");
        Entity vehicle = EntityArgument.getEntity(context, "vehicle");
        if (target.ridingEntity != null)
            throw ERROR_ALREADY_RIDING.create(Commands.name(target), Commands.name(target.ridingEntity));
        if (vehicle instanceof EntityPlayer) throw ERROR_PLAYER.create();
        for (Entity rider = target; rider != null; rider = rider.riddenByEntity)
            if (rider == vehicle) throw ERROR_LOOP.create();
        if (target.worldObj != vehicle.worldObj) throw ERROR_DIMENSION.create();
        // Only one can ride in 1.7.10.
        if (vehicle.riddenByEntity == null) target.mountEntity(vehicle);
        if (target.ridingEntity != vehicle) throw ERROR_MOUNT.create(Commands.name(target), Commands.name(vehicle));
        context.getSource()
            .sendSuccess(Texts.tr("commands.ride.mount.success", Commands.name(target), Commands.name(vehicle)), true);
        return 1;
    }

    private static int dismount(CommandContext<CommandSource> context) throws CommandSyntaxException {
        Entity target = EntityArgument.getEntity(context, "target");
        Entity vehicle = target.ridingEntity;
        if (vehicle == null) throw ERROR_NOT_RIDING.create(Commands.name(target));
        target.mountEntity(null);
        context.getSource()
            .sendSuccess(
                Texts.tr("commands.ride.dismount.success", Commands.name(target), Commands.name(vehicle)),
                true);
        return 1;
    }

    private static String type(CommandContext<CommandSource> context) {
        return context.getArgument("damageType", String.class);
    }

    private static int damageBy(CommandContext<CommandSource> context, String causeName) throws CommandSyntaxException {
        Entity direct = EntityArgument.getEntity(context, "entity");
        Entity cause = EntityArgument.getEntity(context, causeName);
        DamageSource plain = DAMAGE_TYPES.get(type(context));
        DamageSource source = new EntityDamageSourceIndirect(plain.getDamageType(), direct, cause);
        if (plain.isUnblockable()) source.setDamageBypassesArmor();
        if (plain.isFireDamage()) source.setFireDamage();
        if (plain.isMagicDamage()) source.setMagicDamage();
        if (plain.canHarmInCreative()) source.setDamageAllowedInCreativeMode();
        return damage(context, source);
    }

    private static int damage(CommandContext<CommandSource> context, DamageSource source)
        throws CommandSyntaxException {
        Entity target = EntityArgument.getEntity(context, "target");
        float amount = FloatArgumentType.getFloat(context, "amount");
        if (!target.attackEntityFrom(source, amount)) throw ERROR_INVULNERABLE.create();
        context.getSource()
            .sendSuccess(Texts.tr("commands.damage.success", amount, Commands.name(target)), true);
        return 1;
    }
}
