package com.marrybye.retromcrenewed.common.client.particle;

import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/** FlameParticle of 26.4. */
public final class FlameParticle extends ParticleSprite {

    private final float fullSize;

    public FlameParticle(World world, double x, double y, double z, IIcon[] flame) {
        this(world, x, y, z, flame, 1);
    }

    public FlameParticle(World world, double x, double y, double z, IIcon[] flame, float scale) {
        super(world, x, y, z, flame);
        this.motionX *= 0.01D;
        this.motionY *= 0.01D;
        this.motionZ *= 0.01D;
        this.friction = 0.96F;
        this.noClip = true;
        this.fullSize = this.size * scale;
        this.size = this.fullSize;
        this.particleMaxAge = (int) (8 / (this.rand.nextFloat() * 0.8D + 0.2D)) + 4;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        float age = (float) this.particleAge / this.particleMaxAge;
        this.size = this.fullSize * (1 - age * age * 0.5F);
    }

    @Override
    public int getBrightnessForRender(float partialTicks) {
        float age = Math.min((this.particleAge + partialTicks) / this.particleMaxAge, 1);
        int light = super.getBrightnessForRender(partialTicks);
        int block = Math.min((light & 255) + (int) (age * 15 * 16), 240);
        return block | light & 0xFF0000;
    }
}
