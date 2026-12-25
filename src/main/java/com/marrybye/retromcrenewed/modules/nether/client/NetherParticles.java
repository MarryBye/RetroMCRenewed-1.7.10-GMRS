package com.marrybye.retromcrenewed.modules.nether.client;

import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.client.particle.ParticleSprite;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSprites;

/** Particles of 26.4 that the Nether needs. */
final class NetherParticles {

    private NetherParticles() {}

    /** ReversePortalParticle. */
    static final class ReversePortal extends ParticleSprite {

        private final float fullSize;
        private final double speed;

        ReversePortal(World world, double x, double y, double z, double speed) {
            super(world, x, y, z, ParticleSprites.GENERIC[world.rand.nextInt(ParticleSprites.GENERIC.length)]);
            this.speed = speed;
            this.motionX = this.motionY = this.motionZ = 0;
            this.fullSize = 0.1F * (this.rand.nextFloat() * 0.2F + 0.5F) * 1.5F;
            this.particleMaxAge = 60 + this.rand.nextInt(2);
            float bright = this.rand.nextFloat() * 0.6F + 0.4F;
            this.setRBGColorF(bright * 0.9F, bright * 0.3F, bright);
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
            float age = (float) this.particleAge / this.particleMaxAge;
            this.setPosition(this.posX, this.posY + this.speed * age, this.posZ);
            this.size = this.fullSize * (1 - age / 1.5F);
        }
    }

    /** AshParticle and WhiteAshParticle. */
    static final class Ash extends ParticleSprite {

        Ash(World world, double x, double y, double z, boolean white) {
            super(world, x, y, z, ParticleSprites.GENERIC[0]);
            this.motionX *= 0.1D;
            this.motionY *= -0.1D;
            this.motionZ *= 0.1D;
            if (white) {
                this.motionX += this.spread() * -1.9D * this.spread() * 0.1D;
                this.motionY += this.rand.nextFloat() * -0.5D * this.rand.nextFloat() * 0.5D;
                this.motionZ += this.spread() * -1.9D * this.spread() * 0.1D;
                this.setRBGColorF(0xBA / 255F, 0xB1 / 255F, 0xC2 / 255F);
            } else {
                float grey = this.rand.nextFloat() * 0.5F;
                this.setRBGColorF(grey, grey, grey);
            }
            this.friction = 0.96F;
            this.gravity = white ? 0.0125F : 0.1F;
            this.noClip = true;
            this.grows = true;
            this.size *= 0.75F;
            this.particleMaxAge = Math.max((int) (20 / (this.rand.nextFloat() * 0.8D + 0.2D)), 1);
        }

        private float spread() {
            return 2 * this.rand.nextFloat() - 1;
        }
    }

    /** SuspendedParticle of the crimson and the warped forest. */
    static final class Spore extends ParticleSprite {

        Spore(World world, double x, double y, double z, boolean crimson) {
            super(world, x, y - 0.125D, z, ParticleSprites.GENERIC[0]);
            if (crimson) this.setRBGColorF(0.9F, 0.4F, 0.5F);
            else {
                this.motionY += this.rand.nextFloat() * -1.9D * this.rand.nextFloat() * 0.1D;
                this.setRBGColorF(0.1F, 0.1F, 0.3F);
            }
            this.friction = 1;
            this.gravity = 0;
            this.noClip = true;
            this.size *= this.rand.nextFloat() * 0.6F + 0.6F;
            this.particleMaxAge = (int) (16 / (this.rand.nextFloat() * 0.8D + 0.2D));
        }
    }
}
