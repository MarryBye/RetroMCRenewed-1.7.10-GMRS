package com.marrybye.retromcrenewed.modules.nether.client;

import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.client.particle.ParticleSprite;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSprites;

/** Particles of 26.4 that the Nether needs. */
final class NetherParticles {

    private static final int FULL_BRIGHT = 0xF000F0;

    private NetherParticles() {}

    /** FlameParticle. */
    static final class Flame extends ParticleSprite {

        private final float fullSize;

        Flame(World world, double x, double y, double z) {
            super(world, x, y, z, ParticleSprites.SOUL_FLAME);
            this.motionX *= 0.01D;
            this.motionY *= 0.01D;
            this.motionZ *= 0.01D;
            this.friction = 0.96F;
            this.noClip = true;
            this.fullSize = this.size;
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

    /** DripParticle with the numbers of the obsidian tear: it hangs, falls and lies. */
    static final class Tear extends ParticleSprite {

        private static final int HANGS = 0;
        private static final int FALLS = 1;
        private static final int LIES = 2;
        private static final IIcon[][] ICONS = { ParticleSprites.DRIP_HANG, ParticleSprites.DRIP_FALL,
            ParticleSprites.DRIP_LAND };

        private final int state;

        Tear(World world, double x, double y, double z) {
            this(world, x, y, z, HANGS);
        }

        private Tear(World world, double x, double y, double z, int state) {
            super(world, x, y, z, ICONS[state]);
            this.state = state;
            this.motionX = this.motionY = this.motionZ = 0;
            this.setSize(0.01F, 0.01F);
            this.setRBGColorF(0.51171875F, 0.03125F, 0.890625F);
            this.gravity = 0;
            float random = this.rand.nextFloat() * 0.8F + 0.2F;
            this.particleMaxAge = state == HANGS ? 100 : (int) ((state == FALLS ? 64 : 28) / random);
        }

        @Override
        public void onUpdate() {
            // The gravity of 26.4 is not multiplied with 0.04 for these.
            this.motionY -= this.state == HANGS ? 0.06D * 0.01D : this.state == FALLS ? 0.01D : 0.06D;
            super.onUpdate();
            if (this.state == HANGS) {
                this.motionY *= 0.02D;
                if (this.isDead) this.next(FALLS);
            } else if (this.state == FALLS && this.onGround) {
                this.setDead();
                this.next(LIES);
            }
        }

        private void next(int state) {
            NetherClientModule.show(new Tear(this.worldObj, this.posX, this.posY, this.posZ, state));
        }

        @Override
        public int getBrightnessForRender(float partialTicks) {
            return FULL_BRIGHT;
        }
    }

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
