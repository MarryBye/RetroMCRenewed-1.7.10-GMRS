package com.marrybye.retromcrenewed.modules.emi;

import java.util.Collections;
import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.modules.emi.network.EmiNetwork;
import com.marrybye.retromcrenewed.modules.emi.network.ViewMessage;
import com.marrybye.retromcrenewed.modules.emi.network.ViewMessage.View;

/** {@code /emi view recipe <id>|tree} and {@code /emi tree goal|resolution <id>}, for clickable texts of map makers. */
public class CommandEmi extends CommandBase {

    @Override
    public String getCommandName() {
        return "emi";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "commands.emi.usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        View view = args.length < 2 ? null : find(args[0], args[1]);
        if (view == null || args.length != (view.hasRecipe() ? 3 : 2)) {
            throw new WrongUsageException(getCommandUsage(sender));
        }
        ResourceLocation recipe = view.hasRecipe() ? new ResourceLocation(args[2]) : null;
        EmiNetwork.CHANNEL.sendTo(new ViewMessage(view, recipe), getCommandSenderAsPlayer(sender));
    }

    private static View find(String group, String name) {
        return switch (group + " " + name) {
            case "view recipe" -> View.RECIPE;
            case "view tree" -> View.TREE;
            case "tree goal" -> View.TREE_GOAL;
            case "tree resolution" -> View.TREE_RESOLUTION;
            default -> null;
        };
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length == 1) return getListOfStringsMatchingLastWord(args, "view", "tree");
        if (args.length == 2 && args[0].equals("view")) return getListOfStringsMatchingLastWord(args, "recipe", "tree");
        if (args.length == 2 && args[0].equals("tree"))
            return getListOfStringsMatchingLastWord(args, "goal", "resolution");
        return Collections.emptyList();
    }
}
