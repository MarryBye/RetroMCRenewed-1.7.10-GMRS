package com.marrybye.retromcrenewed.mixins.early.offhand;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.server.S2FPacketSetSlot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.common.entity.Offhand;

@Mixin(NetHandlerPlayServer.class)
public class NetHandlerPlayServerMixin {

    @Shadow
    public EntityPlayerMP playerEntity;

    @WrapMethod(method = "processPlayerBlockPlacement")
    private void offhand$useItem(C08PacketPlayerBlockPlacement packet, Operation<Void> original) {
        Offhand.run(this.playerEntity, ((Offhand.Action) packet).offhand$isOffhand(), () -> original.call(packet));
    }

    @WrapMethod(method = "processUseEntity")
    private void offhand$useEntity(C02PacketUseEntity packet, Operation<Void> original) {
        Offhand.run(this.playerEntity, ((Offhand.Action) packet).offhand$isOffhand(), () -> original.call(packet));
    }

    /** The client is told what the hands really hold. */
    @WrapOperation(
        method = "processPlayerBlockPlacement",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/inventory/Container;detectAndSendChanges()V"))
    private void offhand$sendRealItems(Container container, Operation<Void> original) {
        Offhand.run(this.playerEntity, false, () -> original.call(container));
    }

    /** Only the inventory of the player has a slot for the second hand, whatever window is open. */
    @WrapOperation(
        method = "processPlayerBlockPlacement",
        at = @At(value = "NEW", target = "net/minecraft/network/play/server/S2FPacketSetSlot"))
    private S2FPacketSetSlot offhand$sendItem(int window, int slot, ItemStack stack,
        Operation<S2FPacketSetSlot> original) {
        return Offhand.isActive(this.playerEntity) ? original.call(0, Offhand.SCREEN_SLOT, stack)
            : original.call(window, slot, stack);
    }

    @Inject(method = "processAnimation", at = @At("RETURN"))
    private void offhand$swing(C0APacketAnimation packet, CallbackInfo ci) {
        if (packet.func_149421_d() == Offhand.SWING) Offhand.run(this.playerEntity, this.playerEntity::swingItem);
    }

    @Inject(method = "processPlayerDigging", at = @At("HEAD"), cancellable = true)
    private void offhand$exchange(C07PacketPlayerDigging packet, CallbackInfo ci) {
        if (packet.func_149506_g() != Offhand.EXCHANGE) return;
        ci.cancel();
        if (GameModes.isSpectator(this.playerEntity)) return;
        ItemStack stack = Offhand.getItem(this.playerEntity);
        Offhand.setItem(this.playerEntity, this.playerEntity.inventory.getCurrentItem());
        this.playerEntity.inventory.mainInventory[this.playerEntity.inventory.currentItem] = stack;
        this.playerEntity.clearItemInUse();
    }

    @ModifyExpressionValue(
        method = "processCreativeInventoryAction",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/InventoryPlayer;getHotbarSize()I"))
    private int offhand$allowSlot(int size) {
        return size + 1;
    }
}
