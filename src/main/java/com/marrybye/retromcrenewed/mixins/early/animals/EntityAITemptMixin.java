package com.marrybye.retromcrenewed.mixins.early.animals;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.PathNavigate;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.animals.AnimalsConfig;
import com.marrybye.retromcrenewed.modules.animals.Temptation;

/** TemptGoal of 26.4 for all animals that use the one of 1.7.10, also of other mods. */
@Mixin(EntityAITempt.class)
public class EntityAITemptMixin {

    @Shadow
    private EntityCreature temptedEntity;
    @Shadow
    private EntityPlayer temptingPlayer;
    @Shadow
    private int delayTemptCounter;
    @Shadow
    private Item field_151484_k;

    @Unique
    private final Temptation animals$way = new Temptation();

    @Inject(method = "shouldExecute", at = @At("HEAD"), cancellable = true)
    private void animals$findPlayer(CallbackInfoReturnable<Boolean> cir) {
        if (!AnimalsConfig.modernTemptation) return;
        if (this.delayTemptCounter > 0) {
            this.delayTemptCounter--;
            cir.setReturnValue(false);
            return;
        }
        this.temptingPlayer = Temptation.findPlayer(this.temptedEntity, this::animals$isFood);
        cir.setReturnValue(this.temptingPlayer != null);
    }

    /** A goal of 1.7.10 has one item, though most animals eat more than one. */
    @Unique
    private boolean animals$isFood(ItemStack stack) {
        if (stack == null) return false;
        if (stack.getItem() == this.field_151484_k) return true;
        return this.temptedEntity instanceof EntityAnimal animal
            && animal.isBreedingItem(new ItemStack(this.field_151484_k))
            && animal.isBreedingItem(stack);
    }

    @ModifyConstant(method = "resetTask", constant = @Constant(intValue = 100))
    private int animals$restShorter(int ticks) {
        return AnimalsConfig.modernTemptation ? Temptation.REST : ticks;
    }

    @WrapOperation(
        method = "updateTask",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/pathfinding/PathNavigate;tryMoveToEntityLiving(Lnet/minecraft/entity/Entity;D)Z"))
    private boolean animals$follow(PathNavigate navigator, Entity player, double speed, Operation<Boolean> original) {
        if (!AnimalsConfig.modernTemptation) return original.call(navigator, player, speed);
        this.animals$way.follow(this.temptedEntity, (EntityPlayer) player, speed);
        return true;
    }
}
