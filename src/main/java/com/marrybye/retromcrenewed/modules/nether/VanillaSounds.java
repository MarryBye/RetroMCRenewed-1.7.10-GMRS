package com.marrybye.retromcrenewed.modules.nether;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import com.marrybye.retromcrenewed.common.block.ModernSound;

/** Since 1.16 the old blocks of the Nether have sounds of their own. */
final class VanillaSounds {

    private VanillaSounds() {}

    static void init() {
        if (!NetherConfig.modernSounds) return;
        set("netherrack", Blocks.netherrack);
        set("soul_sand", Blocks.soul_sand);
        set("nether_ore", Blocks.quartz_ore);
        set("nether_bricks", Blocks.nether_brick, Blocks.nether_brick_fence, Blocks.nether_brick_stairs);
    }

    private static void set(String sound, Block... blocks) {
        for (Block block : blocks) block.setStepSound(new ModernSound(sound));
    }
}
