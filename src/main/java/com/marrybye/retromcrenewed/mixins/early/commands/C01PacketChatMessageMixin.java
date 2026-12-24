package com.marrybye.retromcrenewed.mixins.early.commands;

import net.minecraft.network.play.client.C01PacketChatMessage;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.marrybye.retromcrenewed.modules.commands.CommandsModule;

/** Messages have up to 256 letters in 26.4. Servers without this mod would disconnect the player for more than 100. */
@Mixin(C01PacketChatMessage.class)
public class C01PacketChatMessageMixin {

    @ModifyConstant(method = "<init>(Ljava/lang/String;)V", constant = @Constant(intValue = 100))
    private static int commands$sent(int length) {
        return CommandsModule.getInstance()
            .getMaxMessage();
    }

    @ModifyConstant(method = "readPacketData", constant = @Constant(intValue = 100))
    private int commands$received(int length) {
        return 256;
    }
}
