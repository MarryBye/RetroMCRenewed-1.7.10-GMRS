package com.marrybye.retromcrenewed.mixins.late.combat;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.api.combat.ICombatPlayer;
import com.marrybye.retromcrenewed.modules.combat.CombatConfig;
import com.marrybye.retromcrenewed.modules.combat.CombatManager;
import com.marrybye.retromcrenewed.modules.combat.MovementAccess;
import com.marrybye.retromcrenewed.modules.combat.WeaponRegistry;
import com.marrybye.retromcrenewed.modules.combat.compat.TiCAttackContext;

@Pseudo
@Mixin(targets = "tconstruct.library.tools.AbilityHelper", remap = false)
public abstract class MixinAbilityHelper {

    @WrapOperation(
        method = "onLeftClickEntity(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/entity/Entity;Ltconstruct/library/tools/ToolCore;I)Z",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z",
            remap = true),
        remap = false)
    private static boolean combat$scaleTiCDamage(Entity target, DamageSource source, float amount,
        Operation<Boolean> original) {
        EntityPlayer player = source != null && source.getEntity() instanceof EntityPlayer
            ? (EntityPlayer) source.getEntity()
            : null;
        if (player instanceof ICombatPlayer) {
            ICombatPlayer combatPlayer = (ICombatPlayer) player;
            float charge = combatPlayer.getCooledAttackStrength(0.5F);
            TiCAttackContext context = TiCAttackContext.get();
            context.charge = charge;
            context.baseDamage = amount;
            context.attempted = true;
            context.succeeded = false;
            context.sprinting = player.isSprinting();
            boolean previousHandled = combatPlayer.isAttackScalingHandled();
            combatPlayer.setAttackScalingHandled(true);
            try {
                float scaledAmount = amount;
                if (CombatConfig.enableAttackCooldown && CombatConfig.enableDamageScaling) {
                    scaledAmount = CombatManager.getScaledDamage(amount, charge);
                }
                // 26.4 resets the attack strength ticker before applying the hit.
                combatPlayer.resetAttackCooldown();
                CombatManager.syncCooldownToClient(player);
                boolean result = original.call(target, source, scaledAmount);
                context.succeeded = result;
                return result;
            } finally {
                combatPlayer.setAttackScalingHandled(previousHandled);
            }
        }
        return original.call(target, source, amount);
    }

    @WrapOperation(
        method = "onLeftClickEntity(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/entity/Entity;Ltconstruct/library/tools/ToolCore;I)Z",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/EntityLivingBase;isPotionActive(Lnet/minecraft/potion/Potion;)Z",
            remap = true),
        remap = false)
    private static boolean combat$modifyTiCBlindness(EntityLivingBase attacker, Potion potion,
        Operation<Boolean> original) {
        boolean active = original.call(attacker, potion);
        if (active) return true;
        if (potion == Potion.blindness && attacker instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) attacker;
            if (player instanceof ICombatPlayer) {
                float charge = ((ICombatPlayer) player).getCooledAttackStrength(0.5F);
                boolean isFullyCharged = !CombatConfig.enableAttackCooldown || charge > 0.9F;
                if (!isFullyCharged || player.isSprinting()) {
                    return true; // pretend blindness is active to cancel critical hit
                }
            }
        }
        return false;
    }

    @Inject(
        method = "onLeftClickEntity(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/entity/Entity;Ltconstruct/library/tools/ToolCore;I)Z",
        at = @At("RETURN"),
        remap = false)
    private static void combat$afterTiCAttack(ItemStack stack, EntityLivingBase attacker, Entity target,
        @Coerce Object tool, int slot, CallbackInfoReturnable<Boolean> cir) {
        TiCAttackContext context = TiCAttackContext.get();
        boolean attempted = context.attempted;
        boolean success = cir.getReturnValue() && context.succeeded;
        boolean sprinting = context.sprinting;
        float charge = context.charge;
        float baseDamage = context.baseDamage;
        context.attempted = false;
        context.succeeded = false;
        if (!attempted || !(attacker instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) attacker;
        if (!(player instanceof ICombatPlayer)) {
            return;
        }
        if (!success) {
            if (!CombatManager.consumeShieldBlocked(player)) {
                playAttackSound(player, "retromcrenewed:entity.player.attack.nodamage");
            }
            return;
        }
        boolean isFullyCharged = !CombatConfig.enableAttackCooldown || charge > 0.9F;
        boolean knockbackAttack = sprinting && (isFullyCharged || !CombatConfig.enableKnockbackScaling);
        boolean isCritical = player.fallDistance > 0.0F && !player.onGround
            && !player.isOnLadder()
            && !player.isInWater()
            && !player.isPotionActive(Potion.blindness)
            && player.ridingEntity == null
            && !sprinting
            && isFullyCharged
            && target instanceof EntityLivingBase;
        double maxSweepSpeed = player.getAIMoveSpeed() * 2.5D;
        double movementSq = MovementAccess.getLastHorizontalMoveSq(player);
        boolean slowEnoughForSweep = movementSq < maxSweepSpeed * maxSweepSpeed;
        boolean sweep = CombatConfig.enableSweepAttack && isFullyCharged
            && !isCritical
            && !knockbackAttack
            && player.onGround
            && slowEnoughForSweep
            && WeaponRegistry.canSweep(stack);

        // 26.4 plays the knockback sound in addition to the strong hit sound.
        if (knockbackAttack) {
            playAttackSound(player, "retromcrenewed:entity.player.attack.knockback");
        }
        if (isCritical) {
            playAttackSound(player, "retromcrenewed:entity.player.attack.crit");
        } else if (!sweep) {
            playAttackSound(
                player,
                isFullyCharged ? "retromcrenewed:entity.player.attack.strong"
                    : "retromcrenewed:entity.player.attack.weak");
        }
        if (sweep) {
            CombatManager.performSweepAttack(player, target, stack, charge, baseDamage);
        }
    }

    @WrapOperation(
        method = "calcKnockback",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;isSprinting()Z", remap = true),
        remap = false)
    private static boolean combat$scaleTiCSprintKnockback(Entity attacker, Operation<Boolean> original) {
        if (!original.call(attacker)) {
            return false;
        }
        TiCAttackContext context = TiCAttackContext.get();
        return !CombatConfig.enableAttackCooldown || !CombatConfig.enableKnockbackScaling
            || !context.attempted
            || context.charge > 0.9F;
    }

    @WrapOperation(
        method = "onLeftClickEntity(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/entity/Entity;Ltconstruct/library/tools/ToolCore;I)Z",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayer;addExhaustion(F)V",
            remap = true),
        remap = false)
    private static void combat$modernTiCAttackExhaustion(EntityPlayer player, float exhaustion,
        Operation<Void> original) {
        original.call(player, CombatConfig.enableModernHungerExhaustion && exhaustion == 0.3F ? 0.1F : exhaustion);
    }

    private static void playAttackSound(EntityPlayer player, String sound) {
        if (player.worldObj != null && !player.worldObj.isRemote) {
            player.worldObj.playSoundAtEntity(player, sound, 1.0F, 1.0F);
        }
    }
}
