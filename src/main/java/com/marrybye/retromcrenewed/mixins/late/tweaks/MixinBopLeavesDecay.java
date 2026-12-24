package com.marrybye.retromcrenewed.mixins.late.tweaks;

import java.util.Random;

import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.tweaks.LeafDecay;
import com.marrybye.retromcrenewed.modules.tweaks.TweaksConfig;

/**
 * The crowns of the large Biomes O' Plenty trees, such as the cherries, are wider than the four blocks its leaves
 * survive from a log. Freshly generated trees therefore lost a part of their crown. The hook sits at the head because
 * Hodgepodge replaces the rest of the method with its own search of the same four blocks.
 */
@Pseudo
@Mixin(
    targets = { "biomesoplenty.common.blocks.BlockBOPLeaves", "biomesoplenty.common.blocks.BlockBOPColorizedLeaves",
        "biomesoplenty.common.blocks.BlockBOPAppleLeaves", "biomesoplenty.common.blocks.BlockBOPPersimmonLeaves" })
public class MixinBopLeavesDecay {

    /** Bit of leaves placed by a player, which never decay. */
    private static final int PERSISTENT = 4;
    /** Bit of leaves that wait for a check. */
    private static final int CHECK_DECAY = 8;

    @Inject(
        method = { "updateTick(Lnet/minecraft/world/World;IIILjava/util/Random;)V",
            "func_149674_a(Lnet/minecraft/world/World;IIILjava/util/Random;)V" },
        at = @At("HEAD"),
        cancellable = true,
        remap = false,
        require = 0)
    private void tweaks$keepConnectedLeaves(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        if (world.isRemote || !TweaksConfig.isEnabled() || !TweaksConfig.isLeavesModernDecay()) return;
        int metadata = world.getBlockMetadata(x, y, z);
        if ((metadata & CHECK_DECAY) == 0 || (metadata & PERSISTENT) != 0) return;
        if (!LeafDecay.isAreaLoaded(world, x, y, z)) {
            ci.cancel();
        } else if (LeafDecay.isConnectedToLog(world, x, y, z)) {
            world.setBlockMetadataWithNotify(x, y, z, metadata & ~CHECK_DECAY, 4);
            ci.cancel();
        }
    }
}
