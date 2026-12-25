package com.marrybye.retromcrenewed.modules.copper.client;

import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.client.particle.ParticleSprite;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSprites;

/** GlowParticle of 26.4: wax, scraped off oxide and sparks. */
final class GlowParticle extends ParticleSprite {

    GlowParticle(World world, double x, double y, double z, double motionX, double motionY, double motionZ, int color,
        int age) {
        super(world, x, y, z, ParticleSprites.GLOW);
        this.motionX = motionX;
        this.motionY = motionY;
        this.motionZ = motionZ;
        this.friction = 0.96F;
        this.noClip = true;
        this.size *= 0.75F;
        this.particleMaxAge = age;
        this.setRBGColorF((color >> 16) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F);
    }

    @Override
    public int getBrightnessForRender(float partialTicks) {
        float age = Math.min((this.particleAge + partialTicks) / this.particleMaxAge, 1);
        int light = super.getBrightnessForRender(partialTicks);
        return Math.min((light & 255) + (int) (age * 15 * 16), 240) | light & 0xFF0000;
    }
}
