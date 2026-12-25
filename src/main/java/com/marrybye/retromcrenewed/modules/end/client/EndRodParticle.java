package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.client.particle.ParticleSprite;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSprites;

/** EndRodParticle of 26.4. */
final class EndRodParticle extends ParticleSprite {

    private static final int FULL_BRIGHT = 0xF000F0;
    private static final float RED = 0xF2 / 255F;
    private static final float GREEN = 0xDE / 255F;
    private static final float BLUE = 0xC9 / 255F;

    EndRodParticle(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
        super(world, x, y, z, ParticleSprites.GLITTER);
        this.motionX = motionX;
        this.motionY = motionY;
        this.motionZ = motionZ;
        this.friction = 0.91F;
        this.gravity = 0.0125F;
        this.size *= 0.75F;
        this.noClip = true;
        this.particleMaxAge = 60 + this.rand.nextInt(12);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        int half = this.particleMaxAge / 2;
        if (this.particleAge <= half) return;
        this.setAlphaF(1 - (float) (this.particleAge - half) / this.particleMaxAge);
        this.particleRed += (RED - this.particleRed) * 0.2F;
        this.particleGreen += (GREEN - this.particleGreen) * 0.2F;
        this.particleBlue += (BLUE - this.particleBlue) * 0.2F;
    }

    @Override
    public int getBrightnessForRender(float partialTicks) {
        return FULL_BRIGHT;
    }
}
