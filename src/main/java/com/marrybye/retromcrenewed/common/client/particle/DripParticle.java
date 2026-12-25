package com.marrybye.retromcrenewed.common.client.particle;

import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/** DripParticle of 26.4: a drop that hangs, falls and lies. */
public final class DripParticle extends ParticleSprite {

    private static final int HANGS = 0;
    private static final int FALLS = 1;
    private static final int LIES = 2;
    private static final IIcon[][] ICONS = { ParticleSprites.DRIP_HANG, ParticleSprites.DRIP_FALL,
        ParticleSprites.DRIP_LAND };
    private static final int FULL_BRIGHT = 0xF000F0;

    /** What drips. */
    public enum Kind {

        OBSIDIAN_TEAR(0x8208E3, 0.01F, 64, 28, null),
        HONEY(0x9F8215, 0.01F, 64, 128, "retromcrenewed:block.beehive.drip"),
        /** It only falls. */
        NECTAR(0xEBC7B8, 0.007F, 16, 0, null);

        private final int color;
        private final float gravity;
        private final int fallTime;
        private final int lieTime;
        private final String sound;

        Kind(int color, float gravity, int fallTime, int lieTime, String sound) {
            this.color = color;
            this.gravity = gravity;
            this.fallTime = fallTime;
            this.lieTime = lieTime;
            this.sound = sound;
        }
    }

    private final Kind kind;
    private final int state;

    public DripParticle(World world, double x, double y, double z, Kind kind) {
        this(world, x, y, z, kind, kind.lieTime == 0 ? FALLS : HANGS);
    }

    private DripParticle(World world, double x, double y, double z, Kind kind, int state) {
        super(world, x, y, z, ICONS[state]);
        this.kind = kind;
        this.state = state;
        this.motionX = this.motionY = this.motionZ = 0;
        this.setSize(0.01F, 0.01F);
        this.setRBGColorF((kind.color >> 16) / 255F, (kind.color >> 8 & 255) / 255F, (kind.color & 255) / 255F);
        this.gravity = 0;
        float random = this.rand.nextFloat() * 0.8F + 0.2F;
        this.particleMaxAge = state == HANGS ? 100 : (int) ((state == FALLS ? kind.fallTime : kind.lieTime) / random);
    }

    @Override
    public void onUpdate() {
        // The gravity of 26.4 is not multiplied with 0.04 for these.
        this.motionY -= this.state == HANGS ? 0.06D * 0.01D : this.state == FALLS ? this.kind.gravity : 0.06D;
        super.onUpdate();
        if (this.state == HANGS) {
            this.motionY *= 0.02D;
            if (this.isDead) this.next(FALLS);
        } else if (this.state == FALLS && this.onGround && this.kind.lieTime > 0) {
            this.setDead();
            this.next(LIES);
            if (this.kind.sound != null) this.worldObj.playSound(
                this.posX,
                this.posY,
                this.posZ,
                this.kind.sound,
                0.3F + this.rand.nextFloat() * 0.7F,
                1,
                false);
        }
    }

    private void next(int state) {
        ParticleSpriteBatch.add(new DripParticle(this.worldObj, this.posX, this.posY, this.posZ, this.kind, state));
    }

    @Override
    public int getBrightnessForRender(float partialTicks) {
        return this.kind == Kind.OBSIDIAN_TEAR ? FULL_BRIGHT : super.getBrightnessForRender(partialTicks);
    }
}
