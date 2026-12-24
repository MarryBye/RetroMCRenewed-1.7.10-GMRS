package com.marrybye.retromcrenewed.modules.commands.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.monster.IMob;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.GameIds;
import com.marrybye.retromcrenewed.modules.commands.arguments.GameIdArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.NbtArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.PositionArgument;
import com.marrybye.retromcrenewed.modules.commands.nbt.EntityData;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtHints;

final class SummonCommand {

    private static final SimpleCommandExceptionType ERROR_FAILED = Errors.simple("commands.summon.failed");
    private static final SimpleCommandExceptionType ERROR_PEACEFUL = Errors.simple("commands.summon.failed.peaceful");
    private static final SimpleCommandExceptionType ERROR_POSITION = Errors.simple("commands.summon.invalidPosition");

    private SummonCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            Commands.command("summon", CommandSource.GAMEMASTERS)
                .then(
                    Commands.argument("entity", new GameIdArgument(GameIdArgument.Kind.ENTITY))
                        .executes(
                            c -> summon(
                                c,
                                c.getSource()
                                    .getPosition(),
                                null))
                        .then(
                            Commands.argument("pos", PositionArgument.vec3())
                                .executes(c -> summon(c, PositionArgument.getVec3(c, "pos"), null))
                                .then(
                                    Commands
                                        .argument(
                                            "nbt",
                                            NbtArgument.compound(
                                                c -> NbtHints.entity(
                                                    GameIds.entities()
                                                        .id(type(c)))))
                                        .executes(
                                            c -> summon(
                                                c,
                                                PositionArgument.getVec3(c, "pos"),
                                                NbtArgument.getCompound(c, "nbt")))))));
    }

    private static Class<?> type(CommandContext<CommandSource> context) {
        return (Class<?>) context.getArgument("entity", Object.class);
    }

    private static int summon(CommandContext<CommandSource> context, Vec3 position, NBTTagCompound data)
        throws CommandSyntaxException {
        Entity entity = summon(context.getSource(), type(context), position, data);
        context.getSource()
            .sendSuccess(Texts.tr("commands.summon.success", Commands.name(entity)), true);
        return 1;
    }

    /** Without data, mobs get the equipment and looks that a spawn egg gives them. */
    static Entity summon(CommandSource source, Class<?> type, Vec3 position, NBTTagCompound data)
        throws CommandSyntaxException {
        World world = source.getWorld();
        double x = position.xCoord;
        double y = position.yCoord;
        double z = position.zCoord;
        if (!PositionArgument.isInBorder(x, z)) throw ERROR_POSITION.create();
        if (type == EntityLightningBolt.class) {
            Entity bolt = new EntityLightningBolt(world, x, y, z);
            world.addWeatherEffect(bolt);
            return bolt;
        }
        if (world.difficultySetting == EnumDifficulty.PEACEFUL && IMob.class.isAssignableFrom(type))
            throw ERROR_PEACEFUL.create();
        NBTTagCompound tag = data == null ? new NBTTagCompound() : (NBTTagCompound) data.copy();
        Object name = EntityList.classToStringMapping.get(type);
        if (name == null) throw ERROR_FAILED.create();
        tag.setString("id", (String) name);
        Entity entity = create(world, tag, x, y, z);
        if (entity == null) throw ERROR_FAILED.create();
        if (data == null && entity instanceof EntityLiving mob) mob.onSpawnWithEgg(null);
        world.spawnEntityInWorld(entity);
        Entity rider = entity;
        while (tag.hasKey("Riding", 10)) {
            tag = tag.getCompoundTag("Riding");
            Entity vehicle = create(world, tag, x, y, z);
            if (vehicle == null) break;
            world.spawnEntityInWorld(vehicle);
            rider.mountEntity(vehicle);
            rider = vehicle;
        }
        return entity;
    }

    private static Entity create(World world, NBTTagCompound tag, double x, double y, double z) {
        Class<?> modern = GameIds.entities()
            .get(tag.getString("id"));
        Object old = modern == null ? null : EntityList.classToStringMapping.get(modern);
        if (old != null) tag.setString("id", (String) old);
        Entity entity = EntityList.createEntityFromNBT(tag, world);
        if (entity == null) return null;
        EntityData.readTags(entity, tag);
        entity.setLocationAndAngles(x, y, z, entity.rotationYaw, entity.rotationPitch);
        return entity;
    }
}
