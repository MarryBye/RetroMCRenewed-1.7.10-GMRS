package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.arguments.IntegerArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Errors;
import com.marrybye.retromcrenewed.modules.commands.ResponseTracker;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;
import com.marrybye.retromcrenewed.modules.commands.arguments.ItemPredicateArgument;

final class ClearCommand {

    private static final DynamicCommandExceptionType ERROR_SINGLE = Errors.dynamic("clear.failed.single");
    private static final DynamicCommandExceptionType ERROR_MULTIPLE = Errors.dynamic("clear.failed.multiple");

    private ClearCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            Commands.command("clear", CommandSource.GAMEMASTERS)
                .executes(
                    c -> clear(
                        c.getSource(),
                        Collections.singletonList(
                            c.getSource()
                                .getPlayerOrThrow()),
                        stack -> true,
                        -1))
                .then(
                    Commands.argument("targets", EntityArgument.players())
                        .executes(c -> clear(c.getSource(), EntityArgument.getPlayers(c, "targets"), stack -> true, -1))
                        .then(
                            Commands.argument("item", new ItemPredicateArgument())
                                .executes(c -> clear(c, -1))
                                .then(
                                    Commands.argument("maxCount", IntegerArgumentType.integer(0))
                                        .executes(c -> clear(c, IntegerArgumentType.getInteger(c, "maxCount")))))));
    }

    private static int clear(CommandContext<CommandSource> context, int limit) throws CommandSyntaxException {
        return clear(
            context.getSource(),
            EntityArgument.getPlayers(context, "targets"),
            ItemPredicateArgument.get(context, "item"),
            limit);
    }

    /** Without a limit (-1) everything goes; with 0 the items are only counted. */
    private static int clear(CommandSource source, List<EntityPlayerMP> players, Predicate<ItemStack> filter, int limit)
        throws CommandSyntaxException {
        ResponseTracker<EntityPlayerMP> tracker = new ResponseTracker<>();
        for (EntityPlayerMP player : players) {
            int removed = clear(player.inventory, filter, limit, 0);
            if (player.openContainer == player.inventoryContainer || limit != 0) {
                removed = clear(((ContainerPlayer) player.inventoryContainer).craftMatrix, filter, limit, removed);
            }
            ItemStack offhand = Offhand.getItem(player);
            if (offhand != null && filter.test(offhand) && (limit <= 0 || removed < limit)) {
                int count = limit > 0 ? Math.min(offhand.stackSize, limit - removed) : offhand.stackSize;
                removed += count;
                if (limit != 0) {
                    offhand.stackSize -= count;
                    Offhand.setItem(player, offhand.stackSize > 0 ? offhand : null);
                }
            }
            ItemStack held = player.inventory.getItemStack();
            if (held != null && filter.test(held)) {
                int count = limit > 0 ? Math.min(held.stackSize, limit - removed) : held.stackSize;
                removed += count;
                if (limit != 0) {
                    held.stackSize -= count;
                    if (held.stackSize <= 0) player.inventory.setItemStack(null);
                    player.updateHeldItem();
                }
            }
            tracker.track(player, removed);
            if (limit != 0) player.openContainer.detectAndSendChanges();
            if (limit != 0) player.inventoryContainer.detectAndSendChanges();
        }
        if (tracker.totalValue() == 0) throw tracker.<CommandSyntaxException>forAll(
            player -> ERROR_SINGLE.create(Commands.name(player)),
            ERROR_MULTIPLE::create);
        String key = limit == 0 ? "commands.clear.test." : "commands.clear.success.";
        int total = tracker.totalValue();
        return tracker.sendFeedback(
            source,
            true,
            player -> Texts.tr(key + "single", total, Commands.name(player)),
            count -> Texts.tr(key + "multiple", total, count));
    }

    private static int clear(IInventory inventory, Predicate<ItemStack> filter, int limit, int removed) {
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack == null || !filter.test(stack)) continue;
            int count = limit > 0 ? Math.min(stack.stackSize, limit - removed) : stack.stackSize;
            removed += count;
            if (limit == 0 || count == 0) continue;
            if (count == stack.stackSize) inventory.setInventorySlotContents(slot, null);
            else stack.stackSize -= count;
        }
        return removed;
    }
}
