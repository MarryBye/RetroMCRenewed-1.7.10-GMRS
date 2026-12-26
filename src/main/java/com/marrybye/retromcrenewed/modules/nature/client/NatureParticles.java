package com.marrybye.retromcrenewed.modules.nature.client;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.client.particle.ParticleSprite;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSprites;

final class NatureParticles {

    private NatureParticles() {}

    /** FallingLeavesParticle, whose motion is that of FallingParticle. */
    static final class Leaf extends ParticleSprite {

        private static final int LIFETIME = 300;
        private static final double ACCELERATION = 0.0025D;

        private final IIcon icon;
        private final boolean cherry;
        private final double strength;
        private final double fall;
        private final double flowX;
        private final double flowZ;
        private final double swirlPeriod;
        private final float spin;
        private float turnSpeed;
        private float turn;
        private float lastTurn;

        static Leaf cherry(World world, double x, double y, double z) {
            return new Leaf(world, x, y, z, pick(world, ParticleSprites.CHERRY_LEAF), true);
        }

        static Leaf poplar(World world, double x, double y, double z, int color) {
            return new Leaf(world, x, y, z, pick(world, ParticleSprites.POPLAR_LEAF[color]), false);
        }

        /** Falls like that of the poplar. */
        static Leaf of(World world, double x, double y, double z, IIcon[][] pictures) {
            return new Leaf(world, x, y, z, pick(world, pictures), false);
        }

        static Leaf tinted(World world, double x, double y, double z, int color) {
            Leaf leaf = new Leaf(world, x, y, z, pick(world, ParticleSprites.LEAF), false);
            leaf.setRBGColorF((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F);
            return leaf;
        }

        private static IIcon[] pick(World world, IIcon[][] icons) {
            return icons[world.rand.nextInt(icons.length)];
        }

        private Leaf(World world, double x, double y, double z, IIcon[] icons, boolean cherry) {
            super(world, x, y, z, icons);
            this.icon = icons[0];
            this.cherry = cherry;
            this.strength = cherry ? 2 : 10;
            this.fall = (cherry ? 0.25D : 0.07D) * 1.2D * ACCELERATION;
            this.motionX = this.motionZ = 0;
            this.motionY = cherry ? 0 : -0.021D;
            this.particleMaxAge = LIFETIME;
            this.size = (cherry ? 1 : 2) * (this.rand.nextBoolean() ? 0.05F : 0.075F);
            this.setSize(this.size, this.size);
            this.setPosition(x, y, z);
            this.turnSpeed = (float) Math.toRadians(this.rand.nextBoolean() ? -30 : 30);
            this.spin = (float) Math.toRadians(this.rand.nextBoolean() ? -5 : 5);
            float chance = this.rand.nextFloat();
            this.flowX = Math.cos(Math.toRadians(chance * 60)) * this.strength;
            this.flowZ = Math.sin(Math.toRadians(chance * 60)) * this.strength;
            this.swirlPeriod = Math.toRadians(1000 + chance * 3000);
        }

        @Override
        public void onUpdate() {
            this.prevPosX = this.posX;
            this.prevPosY = this.posY;
            this.prevPosZ = this.posZ;
            if (this.particleAge++ >= LIFETIME) {
                this.setDead();
                return;
            }
            double age = Math.min((double) this.particleAge / LIFETIME, 1);
            if (this.cherry) {
                double flow = Math.pow(age, 1.25D);
                this.motionX += this.flowX * flow * ACCELERATION;
                this.motionZ += this.flowZ * flow * ACCELERATION;
            } else {
                this.motionX += age * Math.cos(age * this.swirlPeriod) * this.strength * ACCELERATION;
                this.motionZ += age * Math.sin(age * this.swirlPeriod) * this.strength * ACCELERATION;
            }
            this.motionY -= this.fall;
            this.turnSpeed += this.spin / 20;
            this.lastTurn = this.turn;
            this.turn += this.turnSpeed / 20;
            this.moveEntity(this.motionX, this.motionY, this.motionZ);
            if (this.onGround || this.particleAge > 1 && (this.motionX == 0 || this.motionZ == 0)) this.setDead();
        }

        @Override
        public void renderParticle(Tessellator tessellator, float partialTicks, float rotationX, float rotationXZ,
            float rotationZ, float rotationYZ, float rotationXY) {
            float angle = this.lastTurn + (this.turn - this.lastTurn) * partialTicks;
            float cos = MathHelper.cos(angle) * this.size;
            float sin = MathHelper.sin(angle) * this.size;
            // The right and the upper side of the picture as the camera sees it, turned.
            float rightX = rotationX * cos + rotationYZ * sin;
            float rightY = rotationXZ * sin;
            float rightZ = rotationZ * cos + rotationXY * sin;
            float upX = rotationYZ * cos - rotationX * sin;
            float upY = rotationXZ * cos;
            float upZ = rotationXY * cos - rotationZ * sin;
            double x = this.prevPosX + (this.posX - this.prevPosX) * partialTicks - interpPosX;
            double y = this.prevPosY + (this.posY - this.prevPosY) * partialTicks - interpPosY;
            double z = this.prevPosZ + (this.posZ - this.prevPosZ) * partialTicks - interpPosZ;
            tessellator.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
            for (int corner = 0; corner < 4; corner++) {
                int right = corner < 2 ? -1 : 1;
                int up = corner == 1 || corner == 2 ? 1 : -1;
                tessellator.addVertexWithUV(
                    x + rightX * right + upX * up,
                    y + rightY * right + upY * up,
                    z + rightZ * right + upZ * up,
                    right < 0 ? this.icon.getMaxU() : this.icon.getMinU(),
                    up < 0 ? this.icon.getMaxV() : this.icon.getMinV());
            }
        }
    }

    /** FireflyParticle. */
    static final class Firefly extends ParticleSprite {

        Firefly(World world, double x, double y, double z) {
            super(world, x, y, z, ParticleSprites.FIREFLY);
            this.friction = 0.96F;
            this.size *= 0.75F * 1.5F;
            this.particleMaxAge = 200 + this.rand.nextInt(101);
            this.particleAlpha = 0;
            this.motionX = this.motionY = this.motionZ = 0;
        }

        private float getProgress(float partialTicks) {
            return Math.min((this.particleAge + partialTicks) / this.particleMaxAge, 1);
        }

        private static float fade(float progress, float in, float out) {
            if (progress >= 1 - in) return (1 - progress) / in;
            return progress <= out ? progress / out : 1;
        }

        @Override
        public int getBrightnessForRender(float partialTicks) {
            return (int) (255 * fade(this.getProgress(partialTicks), 0.1F, 0.3F));
        }

        @Override
        public void onUpdate() {
            super.onUpdate();
            if (!this.worldObj.isAirBlock(
                MathHelper.floor_double(this.posX),
                MathHelper.floor_double(this.posY),
                MathHelper.floor_double(this.posZ))) {
                this.setDead();
                return;
            }
            this.particleAlpha = fade(this.getProgress(0), 0.3F, 0.5F);
            if (this.rand.nextFloat() > 0.95F || this.particleAge == 1) {
                this.motionX = -0.05D + 0.1D * this.rand.nextFloat();
                this.motionY = -0.05D + 0.1D * this.rand.nextFloat();
                this.motionZ = -0.05D + 0.1D * this.rand.nextFloat();
            }
        }
    }

    /** BlockMarker: the picture of an invisible block. */
    static final class Marker extends ParticleSprite {

        Marker(World world, double x, double y, double z, IIcon icon) {
            super(world, x, y, z, new IIcon[] { icon });
            this.motionX = this.motionY = this.motionZ = 0;
            this.noClip = true;
            this.particleMaxAge = 80;
            this.size = 0.5F;
        }
    }
}
