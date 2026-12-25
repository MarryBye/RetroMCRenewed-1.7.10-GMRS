package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.modules.movement.Gliding;

/** The wind around the gliding player: ElytraOnPlayerSoundInstance of 26.4. */
final class ElytraSound extends MovingSound {

    private static final int DELAY = 20;
    private static final float LOUD = 0.8F;

    private final EntityPlayerSP player;
    private int time;

    ElytraSound(EntityPlayerSP player) {
        super(new ResourceLocation("retromcrenewed:item.elytra.flying"));
        this.player = player;
        this.repeat = true;
        this.volume = 0.1F;
    }

    @Override
    public void update() {
        this.time++;
        if (this.player.isDead || this.time > DELAY && !Gliding.isGliding(this.player)) {
            this.donePlaying = true;
            return;
        }
        this.xPosF = (float) this.player.posX;
        this.yPosF = (float) this.player.posY;
        this.zPosF = (float) this.player.posZ;
        double x = this.player.motionX;
        double y = this.player.motionY;
        double z = this.player.motionZ;
        this.volume = MathHelper.clamp_float((float) (x * x + y * y + z * z) / 4, 0, 1)
            * MathHelper.clamp_float((this.time - DELAY) / (float) DELAY, 0, 1);
        this.field_147663_c = 1 + Math.max(0, this.volume - LOUD);
    }
}
