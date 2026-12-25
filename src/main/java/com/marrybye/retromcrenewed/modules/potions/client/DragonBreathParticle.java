package com.marrybye.retromcrenewed.modules.potions.client;

import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.client.particle.ParticleSprite;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSprites;

/** DragonBreathParticle of 26.4. */
final class DragonBreathParticle extends ParticleSprite {

    DragonBreathParticle(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
        super(world, x, y, z, ParticleSprites.DRAGON_BREATH);
        this.motionX = motionX;
        this.motionY = motionY;
        this.motionZ = motionZ;
        this.friction = 0.96F;
        this.particleRed = 0.7176471F + this.rand.nextFloat() * (0.8745098F - 0.7176471F);
        this.particleGreen = 0;
        this.particleBlue = 0.8235294F + this.rand.nextFloat() * (0.9764706F - 0.8235294F);
        this.size *= 0.75F;
        this.grows = true;
        this.noClip = true;
        this.particleMaxAge = (int) (20 / (this.rand.nextFloat() * 0.8D + 0.2D));
    }

    /** It rises at the same speed all the time. */
    @Override
    public void onUpdate() {
        double rise = this.motionY;
        super.onUpdate();
        this.motionY = rise;
    }
}
