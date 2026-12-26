package com.marrybye.retromcrenewed.modules.music.client;

import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.ITickableSound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

/** A song that is dull and quieter while the player is under water. 26.4 does not do that. */
public final class MusicSound extends PositionedSoundRecord implements ITickableSound {

    /** Ticks from clear to dull and back. */
    private static final float FADE = 30;
    private static final float QUIETER = 0.4F;

    /** The songs for under water are clear there. */
    private final boolean isAlwaysClear;
    private float dullness;

    public MusicSound(ResourceLocation sound) {
        super(sound, 1, 1, 0, 0, 0);
        this.isAlwaysClear = Music.isUnderWater(sound);
        this.field_147666_i = ISound.AttenuationType.NONE;
        // A song that begins there does not have to become dull first.
        this.setDullness(this.isDull() ? 1 : 0);
    }

    private boolean isDull() {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        return MusicConfig.muffleUnderWater && !this.isAlwaysClear
            && player != null
            && player.isInsideOfMaterial(Material.water);
    }

    private void setDullness(float value) {
        this.dullness = value;
        this.volume = 1 - QUIETER * value;
    }

    @Override
    public void update() {
        float step = 1 / FADE;
        this.setDullness(this.isDull() ? Math.min(1, this.dullness + step) : Math.max(0, this.dullness - step));
        LowPass.apply(this, this.dullness);
    }

    @Override
    public boolean isDonePlaying() {
        return false;
    }
}
