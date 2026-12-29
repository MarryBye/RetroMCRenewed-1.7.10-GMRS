package com.marrybye.retromcrenewed.mixins.early.tweaks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.common.spawn.NaturalSpawner;
import com.marrybye.retromcrenewed.modules.tweaks.LeafDecay;
import com.marrybye.retromcrenewed.modules.tweaks.SleepPercentage;
import com.marrybye.retromcrenewed.modules.tweaks.TweaksConfig;
import com.marrybye.retromcrenewed.modules.tweaks.debug.DebugSpeed;

/**
 * Lets a part of the players skip the night. With the default of 100 percent the vanilla code runs unchanged. Et
 * Futurum
 * has the same game rule, but it never lowers the flag and lets one rested player skip the night: the count here
 * decides.
 */
@Mixin(WorldServer.class)
public abstract class MixinWorldServer {

    @Shadow
    private boolean allPlayersSleeping;

    /**
     * {@code /retromc spawnspeed} repeats the whole pass, so every rule and cap of natural spawning still applies.
     */
    @WrapOperation(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/SpawnerAnimals;findChunksForSpawning(Lnet/minecraft/world/WorldServer;ZZZ)I"))
    private int tweaks$repeatSpawning(SpawnerAnimals spawner, WorldServer world, boolean hostile, boolean peaceful,
        boolean animals, Operation<Integer> original) {
        int result = tweaks$spawn(spawner, world, hostile, peaceful, animals, original);
        int factor = DebugSpeed.getSpawns();
        if (factor > 1 && !world.playerEntities.isEmpty()) {
            DebugSpeed.repeat(
                factor - 1,
                () -> tweaks$spawn(spawner, world, hostile, peaceful, DebugSpeed.isAnimalTurn(), original));
        }
        return result;
    }

    /** The spawner of the game knows nothing of mobs in water and lava, so ours runs for them in any case. */
    @Unique
    private static int tweaks$spawn(SpawnerAnimals spawner, WorldServer world, boolean hostile, boolean peaceful,
        boolean animals, Operation<Integer> original) {
        boolean isModern = TweaksConfig.isModernSpawning();
        int result = NaturalSpawner.run(world, hostile, peaceful, animals, !isModern);
        return isModern ? result
            : result + NaturalSpawner.runOther(() -> original.call(spawner, world, hostile, peaceful, animals));
    }

    /** Mods copy the search for logs into their leaves, so it is easier to change what comes before it. */
    @WrapOperation(
        method = { "func_147456_g", "tickUpdates", "scheduleBlockUpdateWithPriority" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;updateTick(Lnet/minecraft/world/World;IIILjava/util/Random;)V"))
    private void tweaks$keepLeaves(Block block, World world, int x, int y, int z, Random random,
        Operation<Void> original) {
        if (!LeafDecay.keep(world, block, x, y, z)) original.call(block, world, x, y, z, random);
    }

    @Inject(method = "updateAllPlayersSleepingFlag", at = @At("RETURN"))
    private void tweaks$countSleepers(CallbackInfo ci) {
        World world = (World) (Object) this;
        if (!TweaksConfig.isEnabled() || world.playerEntities.isEmpty()) return;
        int percentage = SleepPercentage.get(world);
        if (percentage == SleepPercentage.DEFAULT) return;
        this.allPlayersSleeping = SleepPercentage.areEnoughSleeping(world, percentage, false);
    }

    @Inject(method = "areAllPlayersAsleep", at = @At("HEAD"), cancellable = true)
    private void tweaks$enoughAsleep(CallbackInfoReturnable<Boolean> cir) {
        if (!this.allPlayersSleeping || !TweaksConfig.isEnabled()) return;
        World world = (World) (Object) this;
        int percentage = SleepPercentage.get(world);
        if (percentage == SleepPercentage.DEFAULT) return;
        cir.setReturnValue(SleepPercentage.areEnoughSleeping(world, percentage, true));
    }
}
