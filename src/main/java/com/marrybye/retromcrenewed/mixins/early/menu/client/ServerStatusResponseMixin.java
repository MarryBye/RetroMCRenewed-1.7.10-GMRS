package com.marrybye.retromcrenewed.mixins.early.menu.client;

import java.lang.reflect.Type;

import net.minecraft.network.ServerStatusResponse;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** One part of the answer that cannot be read does not make the server unreachable, as in ServerStatus of 26.4. */
@Mixin(ServerStatusResponse.Serializer.class)
public abstract class ServerStatusResponseMixin {

    @WrapOperation(
        method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/network/ServerStatusResponse;",
        at = @At(
            value = "INVOKE",
            target = "Lcom/google/gson/JsonDeserializationContext;deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;)Ljava/lang/Object;",
            remap = false))
    private Object menu$readPart(JsonDeserializationContext context, JsonElement json, Type type,
        Operation<Object> original) {
        try {
            return original.call(context, json, type);
        } catch (JsonParseException e) {
            return type == IChatComponent.class ? new ChatComponentText("") : null;
        }
    }
}
