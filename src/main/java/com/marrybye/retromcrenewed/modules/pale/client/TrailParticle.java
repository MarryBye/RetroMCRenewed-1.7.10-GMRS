package com.marrybye.retromcrenewed.modules.pale.client;

import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.client.particle.ParticleSprite;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSprites;

/** TrailParticle of 26.4: arrives at its target with its last tick. */
final class TrailParticle extends ParticleSprite {

    private static final int FULL_LIGHT = 0xF000F0;

    private final double toX;
    private final double toY;
    private final double toZ;

    TrailParticle(World world, double x, double y, double z, double toX, double toY, double toZ, int color, int ticks) {
        super(world, x, y, z, ParticleSprites.GENERIC[0]);
        this.toX = toX;
        this.toY = toY;
        this.toZ = toZ;
        this.size = 0.26F;
        this.particleMaxAge = ticks;
        float shade = 0.875F + this.rand.nextFloat() * 0.25F;
        this.setRBGColorF(
            Math.min((color >> 16 & 255) / 255F * shade, 1),
            Math.min((color >> 8 & 255) / 255F * shade, 1),
            Math.min((color & 255) / 255F * shade, 1));
    }

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        if (this.particleAge++ >= this.particleMaxAge) {
            this.setDead();
            return;
        }
        double part = 1D / (this.particleMaxAge - this.particleAge + 1);
        this.setPosition(
            this.posX + (this.toX - this.posX) * part,
            this.posY + (this.toY - this.posY) * part,
            this.posZ + (this.toZ - this.posZ) * part);
    }

    @Override
    public int getBrightnessForRender(float partialTicks) {
        return FULL_LIGHT;
    }
}
