package com.marrybye.retromcrenewed.mixins.early.offhand;

import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S04PacketEntityEquipment;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.marrybye.retromcrenewed.common.entity.Offhand;

@Mixin(EntityPlayerMP.class)
public class EntityPlayerMPMixin {

    @Unique
    private ItemStack offhand$shown;

    /** Items are used while the hands are exchanged, but the client is told what they really hold. */
    @WrapMethod(method = "sendContainerAndContentsToPlayer")
    private void offhand$sendRealItems(Container container, List<ItemStack> items, Operation<Void> original) {
        EntityPlayerMP player = (EntityPlayerMP) (Object) this;
        if (!Offhand.isActive(player)) original.call(container, items);
        else Offhand.run(player, false, () -> original.call(container, container.getInventory()));
    }

    /** Other players see the item, as they see the armour. */
    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void offhand$showItem(CallbackInfo ci) {
        EntityPlayerMP player = (EntityPlayerMP) (Object) this;
        ItemStack stack = Offhand.getItem(player);
        if (ItemStack.areItemStacksEqual(stack, this.offhand$shown)) return;
        this.offhand$shown = ItemStack.copyItemStack(stack);
        player.getServerForPlayer()
            .getEntityTracker()
            .func_151247_a(player, new S04PacketEntityEquipment(player.getEntityId(), Offhand.EQUIPMENT_SLOT, stack));
    }
}
