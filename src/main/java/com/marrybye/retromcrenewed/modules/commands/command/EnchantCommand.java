package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.List;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.arguments.IntegerArgumentType;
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

final class EnchantCommand {

    private static final DynamicCommandExceptionType ERROR_NOT_LIVING = Errors
        .dynamic("commands.enchant.failed.entity");
    private static final DynamicCommandExceptionType ERROR_NO_ITEM = Errors.dynamic("commands.enchant.failed.itemless");
    private static final DynamicCommandExceptionType ERROR_INCOMPATIBLE = Errors
        .dynamic("commands.enchant.failed.incompatible");
    private static final Dynamic2CommandExceptionType ERROR_LEVEL = Errors.dynamic2("commands.enchant.failed.level");
    private static final SimpleCommandExceptionType ERROR_NOTHING = Errors.simple("commands.enchant.failed");

    private EnchantCommand() {}

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            Commands.command("enchant", CommandSource.GAMEMASTERS)
                .then(
                    Commands.argument("targets", EntityArgument.entities())
                        .then(
                            Commands.argument("enchantment", new GameIdArgument(GameIdArgument.Kind.ENCHANTMENT))
                                .executes(c -> enchant(c, 1))
                                .then(
                                    Commands.argument("level", IntegerArgumentType.integer(0))
                                        .executes(c -> enchant(c, IntegerArgumentType.getInteger(c, "level")))))));
    }

    private static int enchant(CommandContext<CommandSource> context, int level) throws CommandSyntaxException {
        Enchantment enchantment = (Enchantment) context.getArgument("enchantment", Object.class);
        if (level > enchantment.getMaxLevel()) throw ERROR_LEVEL.create(level, enchantment.getMaxLevel());
        List<? extends Entity> targets = EntityArgument.getEntities(context, "targets");
        ResponseTracker<Entity> tracker = new ResponseTracker<>();
        for (Entity entity : targets) {
            CommandSyntaxException error = null;
            if (!(entity instanceof EntityLivingBase living)) {
                error = ERROR_NOT_LIVING.create(Commands.name(entity));
            } else if (living.getHeldItem() == null) {
                error = ERROR_NO_ITEM.create(Commands.name(entity));
            } else if (!isCompatible(enchantment, living.getHeldItem())) {
                error = ERROR_INCOMPATIBLE.create(
                    living.getHeldItem()
                        .getDisplayName());
            } else {
                living.getHeldItem()
                    .addEnchantment(enchantment, level);
                tracker.track(entity);
            }
            if (error != null && targets.size() == 1) throw error;
        }
        IChatComponent name = new ChatComponentText(enchantment.getTranslatedName(level));
        name.getChatStyle()
            .setColor(EnumChatFormatting.GRAY);
        return tracker.sendFeedback(
            context.getSource(),
            true,
            ERROR_NOTHING,
            entity -> Texts.tr("commands.enchant.success.single", name, Commands.name(entity)),
            count -> Texts.tr("commands.enchant.success.multiple", name, count));
    }

    private static boolean isCompatible(Enchantment enchantment, ItemStack stack) {
        if (!enchantment.canApply(stack)) return false;
        for (Object id : EnchantmentHelper.getEnchantments(stack)
            .keySet()) {
            Enchantment other = Enchantment.enchantmentsList[(Integer) id];
            if (other != null && (other == enchantment || !other.canApplyTogether(enchantment)
                || !enchantment.canApplyTogether(other))) return false;
        }
        return true;
    }
}
