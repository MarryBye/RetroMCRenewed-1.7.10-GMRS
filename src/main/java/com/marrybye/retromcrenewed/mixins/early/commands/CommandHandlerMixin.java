package com.marrybye.retromcrenewed.mixins.early.commands;

import net.minecraft.command.CommandHandler;
import net.minecraft.command.ICommandSender;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.ModernCommand;

@Mixin(CommandHandler.class)
public class CommandHandlerMixin {

    /** Unknown commands get the error of 26.4, which shows where the mistake is. */
    @Inject(method = "executeCommand", at = @At("HEAD"), cancellable = true)
    private void commands$explainUnknown(ICommandSender sender, String command, CallbackInfoReturnable<Integer> cir) {
        if (Commands.explainUnknown((CommandHandler) (Object) this, sender, command)) cir.setReturnValue(0);
    }

    @ModifyReturnValue(method = "executeCommand", at = @At("RETURN"))
    private int commands$countSuccesses(int counted) {
        return ModernCommand.takeResult(counted);
    }
}
