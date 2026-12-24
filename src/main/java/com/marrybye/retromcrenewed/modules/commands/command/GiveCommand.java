package com.marrybye.retromcrenewed.modules.commands.command;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.arguments.IntegerArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.ResponseTracker;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.ItemArgument;
import com.marrybye.retromcrenewed.modules.commands.item.ItemInput;

final class GiveCommand {

    private static final int MAX_STACKS = 100;
    private static final Dynamic2CommandExceptionType ERROR_TOO_MANY = Errors
        .dynamic2("commands.give.failed.toomanyitems");

    private GiveCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            Commands.command("give", CommandSource.GAMEMASTERS)
                .then(
                    Commands.argument("targets", EntityArgument.players())
                        .then(
                            Commands.argument("item", new ItemArgument())
                                .executes(c -> give(c, 1))
                                .then(
                                    Commands.argument("count", IntegerArgumentType.integer(1))
                                        .executes(c -> give(c, IntegerArgumentType.getInteger(c, "count")))))));
    }

    private static int give(CommandContext<CommandSource> context, int count) throws CommandSyntaxException {
        ItemInput input = ItemArgument.get(context, "item");
        ItemStack example = input.createStack(1);
        int stackSize = Math.max(1, example.getMaxStackSize());
        if (count > stackSize * MAX_STACKS)
            throw ERROR_TOO_MANY.create(stackSize * MAX_STACKS, example.func_151000_E());
        ResponseTracker<EntityPlayerMP> tracker = new ResponseTracker<>();
        for (EntityPlayerMP player : EntityArgument.getPlayers(context, "targets")) {
            for (int remaining = count; remaining > 0;) {
                int size = Math.min(stackSize, remaining);
                remaining -= size;
                ItemStack stack = input.createStack(size);
                if (player.inventory.addItemStackToInventory(stack) && stack.stackSize <= 0) {
                    // Only for the look of picking something up.
                    EntityItem shown = player.dropPlayerItemWithRandomChoice(input.createStack(1), false);
                    if (shown != null) {
                        shown.func_145797_a("");
                        shown.delayBeforeCanPickup = Integer.MAX_VALUE;
                        shown.age = shown.lifespan - 1;
                    }
                    player.worldObj.playSoundAtEntity(
                        player,
                        "random.pop",
                        0.2F,
                        ((player.getRNG()
                            .nextFloat()
                            - player.getRNG()
                                .nextFloat())
                            * 0.7F + 1.0F) * 2.0F);
                    player.inventoryContainer.detectAndSendChanges();
                } else {
                    EntityItem drop = player.dropPlayerItemWithRandomChoice(stack, false);
                    if (drop != null) {
                        drop.delayBeforeCanPickup = 0;
                        drop.func_145797_a(player.getCommandSenderName());
                    }
                }
            }
            tracker.track(player);
        }
        return tracker.sendFeedback(
            context.getSource(),
            true,
            player -> Texts.tr("commands.give.success.single", count, example.func_151000_E(), Commands.name(player)),
            players -> Texts.tr("commands.give.success.multiple", count, example.func_151000_E(), players));
    }
}
