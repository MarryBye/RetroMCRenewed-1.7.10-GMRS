package com.marrybye.retromcrenewed.mixins.early.village;

import com.marrybye.retromcrenewed.modules.village.trade.ZombieVillagers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.village.trade.VillagerTradeManager;

@Mixin(EntityZombie.class)
public abstract class MixinEntityZombie {

    @Unique
    private EntityVillager village$capturedVillager;

    @Inject(method = "onKillEntity", at = @At("HEAD"))
    private void village$beforeKill(EntityLivingBase target, CallbackInfo ci) {
        this.village$capturedVillager = null;
        EntityZombie self = (EntityZombie) (Object) this;
        if (self.worldObj != null && !self.worldObj.isRemote && target instanceof EntityVillager) {
            this.village$capturedVillager = (EntityVillager) target;
            VillagerTradeManager.onVillagerDeath((EntityVillager) target);
        }
    }

    @Redirect(
        method = "onKillEntity",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"))
    private boolean village$captureZombieSpawn(World world, Entity entity) {
        if (entity instanceof EntityZombie && this.village$capturedVillager != null) {
            VillagerTradeManager.captureVillagerForZombie((EntityZombie) entity, this.village$capturedVillager);
        }
        this.village$capturedVillager = null;
        return world.spawnEntityInWorld(entity);
    }

    @Inject(method = "interact", at = @At("HEAD"))
    private void village$storeCuringPlayer(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        EntityZombie self = (EntityZombie) (Object) this;
        if (self.worldObj == null || self.worldObj.isRemote) {
            return;
        }
        ItemStack held = player.getCurrentEquippedItem();
        if (held != null && held.getItem() == Items.golden_apple
            && held.getItemDamage() == 0
            && self.isVillager()
            && self.isPotionActive(Potion.weakness)) {
            self.getEntityData()
                .setString(
                    "VTB_CuringPlayer",
                    player.getUniqueID()
                        .toString());
        }
    }

    @Inject(method = "setVillager", at = @At("TAIL"))
    private void village$showClothes(boolean isVillager, CallbackInfo ci) {
        EntityZombie self = (EntityZombie) (Object) this;
        if (isVillager && self.addedToChunk && !self.worldObj.isRemote) ZombieVillagers.sendToTracking(self);
    }

    @Inject(method = "getLivingSound", at = @At("HEAD"), cancellable = true)
    private void village$livingSound(CallbackInfoReturnable<String> cir) {
        this.village$sound("ambient", cir);
    }

    @Inject(method = "getHurtSound", at = @At("HEAD"), cancellable = true)
    private void village$hurtSound(CallbackInfoReturnable<String> cir) {
        this.village$sound("hurt", cir);
    }

    @Inject(method = "getDeathSound", at = @At("HEAD"), cancellable = true)
    private void village$deathSound(CallbackInfoReturnable<String> cir) {
        this.village$sound("death", cir);
    }

    @Unique
    private void village$sound(String name, CallbackInfoReturnable<String> cir) {
        if (((EntityZombie) (Object) this).isVillager()) {
            cir.setReturnValue("retromcrenewed:entity.zombie_villager." + name);
        }
    }

    @Redirect(
        method = "convertToVillager",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"))
    private boolean village$restoreVillagerOnCure(World world, Entity entity) {
        if (entity instanceof EntityVillager) {
            VillagerTradeManager.applyZombieSnapshotOnCure((EntityVillager) entity, (EntityZombie) (Object) this);
        }
        return world.spawnEntityInWorld(entity);
    }
}
