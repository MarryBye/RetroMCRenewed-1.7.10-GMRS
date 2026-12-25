package com.marrybye.retromcrenewed.mixins.early.menu.client;

import java.util.UUID;

import net.minecraft.network.ServerStatusResponse;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** Servers put texts into the list of players, some of them with ids that are none. */
@Mixin(ServerStatusResponse.PlayerCountData.Serializer.class)
public abstract class PlayerCountDataMixin {

    @WrapOperation(
        method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/network/ServerStatusResponse$PlayerCountData;",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/UUID;fromString(Ljava/lang/String;)Ljava/util/UUID;",
            remap = false))
    private UUID menu$readId(String id, Operation<UUID> original) {
        try {
            return original.call(id);
        } catch (IllegalArgumentException e) {
            return new UUID(0L, 0L);
        }
    }
}
