package com.marrybye.retromcrenewed.common.block;

import net.minecraft.block.Block;

import com.marrybye.retromcrenewed.RetroMCRenewed;

/** 26.4 block sounds: separate events for breaking, stepping and placing. */
public final class ModernSound extends Block.SoundType {

    private final String prefix;
    private final String step;

    /** @param name the events are called {@code block.<name>.break}, {@code .step} and {@code .place} */
    public ModernSound(String name) {
        this(name, null);
    }

    /** @param step the sound of steps, for blocks that 26.4 gives none of their own */
    public ModernSound(String name, Block.SoundType step) {
        super(name, 1.0F, 1.0F);
        this.prefix = RetroMCRenewed.MODID + ":block." + name;
        this.step = step == null ? this.prefix + ".step" : step.getStepResourcePath();
    }

    @Override
    public String getBreakSound() {
        return this.prefix + ".break";
    }

    @Override
    public String getStepResourcePath() {
        return this.step;
    }

    @Override
    public String func_150496_b() {
        return this.prefix + ".place";
    }
}
