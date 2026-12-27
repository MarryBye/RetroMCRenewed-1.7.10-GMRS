package com.marrybye.retromcrenewed.mixins.early.carry;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C10PacketCreativeInventoryAction;
import net.minecraft.network.play.server.S09PacketHeldItemChange;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.network.play.server.S32PacketConfirmTransaction;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.carry.Carrier;

/** Whoever carries a block has no hand free. A client of ours does not send these packets, unless it was too fast. */
@Mixin(NetHandlerPlayServer.class)
public class NetHandlerPlayServerMixin {

    @Shadow
    public EntityPlayerMP playerEntity;

    /** Whether the packet is refused. The client is told what is true, as it may have run ahead. */
    @Unique
    private boolean carry$refuse(CallbackInfo ci) {
        if (!Carrier.isCarrying(this.playerEntity)) return false;
        ci.cancel();
        return true;
    }

    @Unique
    private void carry$sendBlock(int x, int y, int z) {
        this.playerEntity.playerNetServerHandler
            .sendPacket(new S23PacketBlockChange(x, y, z, this.playerEntity.worldObj));
    }

    @Inject(method = "processPlayerDigging", at = @At("HEAD"), cancellable = true)
    private void carry$refuseDigging(C07PacketPlayerDigging packet, CallbackInfo ci) {
        if (!carry$refuse(ci)) return;
        int action = packet.func_149506_g();
        // The others drop, use or exchange items.
        if (action <= 2) carry$sendBlock(packet.func_149505_c(), packet.func_149503_d(), packet.func_149502_e());
    }

    @Inject(method = "processPlayerBlockPlacement", at = @At("HEAD"), cancellable = true)
    private void carry$refuseUse(C08PacketPlayerBlockPlacement packet, CallbackInfo ci) {
        if (!carry$refuse(ci)) return;
        if (packet.func_149568_f() != 255)
            carry$sendBlock(packet.func_149576_c(), packet.func_149571_d(), packet.func_149570_e());
        this.playerEntity.sendContainerToPlayer(this.playerEntity.inventoryContainer);
    }

    @Inject(method = "processUseEntity", at = @At("HEAD"), cancellable = true)
    private void carry$refuseEntity(C02PacketUseEntity packet, CallbackInfo ci) {
        carry$refuse(ci);
    }

    @Inject(method = "processHeldItemChange", at = @At("HEAD"), cancellable = true)
    private void carry$refuseOtherItem(C09PacketHeldItemChange packet, CallbackInfo ci) {
        if (carry$refuse(ci)) this.playerEntity.playerNetServerHandler
            .sendPacket(new S09PacketHeldItemChange(this.playerEntity.inventory.currentItem));
    }

    @Inject(method = "processClickWindow", at = @At("HEAD"), cancellable = true)
    private void carry$refuseClick(C0EPacketClickWindow packet, CallbackInfo ci) {
        if (!carry$refuse(ci)) return;
        this.playerEntity.playerNetServerHandler
            .sendPacket(new S32PacketConfirmTransaction(packet.func_149548_c(), packet.func_149547_f(), false));
        this.playerEntity.sendContainerToPlayer(this.playerEntity.openContainer);
    }

    @Inject(method = "processCreativeInventoryAction", at = @At("HEAD"), cancellable = true)
    private void carry$refuseCreative(C10PacketCreativeInventoryAction packet, CallbackInfo ci) {
        if (carry$refuse(ci)) this.playerEntity.sendContainerToPlayer(this.playerEntity.inventoryContainer);
    }
}
