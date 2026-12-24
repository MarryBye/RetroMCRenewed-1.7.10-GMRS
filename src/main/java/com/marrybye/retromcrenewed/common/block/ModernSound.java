package com.marrybye.retromcrenewed.common.block;

import net.minecraft.block.Block;

import com.marrybye.retromcrenewed.RetroMCRenewed;

/** 26.4 block sounds: separate events for breaking, stepping and placing. */
public final class ModernSound extends Block.SoundType {

    private final String prefix;

    /** @param name the events are called {@code block.<name>.break}, {@code .step} and {@code .place} */
    public ModernSound(String name) {
        super(name, 1.0F, 1.0F);
        this.prefix = RetroMCRenewed.MODID + ":block." + name;
    }

    @Override
    public String getBreakSound() {
        return this.prefix + ".break";
    }

    @Override
    public String getStepResourcePath() {
        return this.prefix + ".step";
    }

    @Override
    public String func_150496_b() {
        return this.prefix + ".place";
    }
}
