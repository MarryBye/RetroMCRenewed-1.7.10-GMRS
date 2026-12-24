package com.marrybye.retromcrenewed.mixins.early.commands;

import java.util.Set;

import net.minecraft.command.CommandHandler;
import net.minecraft.command.ICommand;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CommandHandler.class)
public interface CommandHandlerAccessor {

    @Accessor("commandSet")
    Set<ICommand> commands$getCommands();
}
