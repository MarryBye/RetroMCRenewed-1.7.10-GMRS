package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.Collections;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.ResponseTracker;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;

final class KillCommand {

    private KillCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            Commands.command("kill", CommandSource.GAMEMASTERS)
                .executes(
                    c -> kill(
                        c.getSource(),
                        Collections.singletonList(
                            c.getSource()
                                .getEntityOrThrow())))
                .then(
                    Commands.argument("targets", EntityArgument.entities())
                        .executes(c -> kill(c.getSource(), EntityArgument.getEntities(c, "targets")))));
    }

    private static int kill(CommandSource source, List<? extends Entity> victims) {
        ResponseTracker<Entity> tracker = new ResponseTracker<>();
        for (Entity entity : victims) {
            kill(entity);
            tracker.track(entity);
        }
        return tracker.sendFeedback(
            source,
            true,
            entity -> Texts.tr("commands.kill.success.single", Commands.name(entity)),
            count -> Texts.tr("commands.kill.success.multiple", count));
    }

    private static void kill(Entity entity) {
        if (!(entity instanceof EntityLivingBase living)) {
            entity.setDead();
            return;
        }
        living.attackEntityFrom(DamageSource.outOfWorld, Float.MAX_VALUE);
        if (living.isEntityAlive()) {
            // Some mobs, such as the dragon, take no damage of this kind.
            living.setHealth(0.0F);
            living.onDeath(DamageSource.outOfWorld);
        }
    }
}
