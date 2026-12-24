package com.marrybye.retromcrenewed.mixins.early.village;

import net.minecraft.entity.IMerchant;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.village.VillageConfig;
import com.marrybye.retromcrenewed.modules.village.container.ContainerVillager;
import com.marrybye.retromcrenewed.modules.village.trade.VillagerTradeManager;

@Mixin(EntityPlayerMP.class)
public abstract class MixinEntityPlayerMP {

    @Redirect(
        method = "displayGUIMerchant",
        at = @At(value = "NEW", target = "net/minecraft/inventory/ContainerMerchant"))
    private ContainerMerchant village$redirectContainerMerchant(InventoryPlayer inv, IMerchant merchant, World world) {
        if (!VillageConfig.enableTrading) {
            return new ContainerMerchant(inv, merchant, world);
        }
        return new ContainerVillager(inv, merchant, world);
    }

    @Inject(method = "displayGUIMerchant", at = @At("HEAD"))
    private void village$beforeDisplayGUIMerchant(IMerchant merchant, String title, CallbackInfo ci) {
        EntityPlayerMP player = (EntityPlayerMP) (Object) this;
        if (VillageConfig.enableTrading && merchant instanceof net.minecraft.entity.passive.EntityVillager) {
            net.minecraft.entity.passive.EntityVillager villager = (net.minecraft.entity.passive.EntityVillager) merchant;
            if (VillagerTradeManager.isCustomizableVillager(villager)) {
                VillagerTradeManager.ensureInitialized(villager);
                VillagerTradeManager.updateSpecialPrices(villager, player);
            }
        }
    }

    @Inject(method = "displayGUIMerchant", at = @At("TAIL"))
    private void village$afterDisplayGUIMerchant(IMerchant merchant, String title, CallbackInfo ci) {
        EntityPlayerMP player = (EntityPlayerMP) (Object) this;
        if (VillageConfig.enableTrading && player.openContainer instanceof ContainerVillager) {
            ((ContainerVillager) player.openContainer).sendSyncPacket(player);
        }
    }
}
