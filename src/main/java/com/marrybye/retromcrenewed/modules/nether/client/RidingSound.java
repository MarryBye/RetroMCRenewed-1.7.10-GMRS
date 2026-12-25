package com.marrybye.retromcrenewed.modules.nether.client;

import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.common.entity.EntitySeat;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityHappyGhast;

/** RidingEntitySoundInstance: the wind while flying on a happy ghast. */
final class RidingSound extends MovingSound {

    private static final float AMPLIFIER = 5;

    private final EntityPlayerSP player;
    private final EntityHappyGhast ghast;

    RidingSound(EntityPlayerSP player, EntityHappyGhast ghast) {
        super(new ResourceLocation("retromcrenewed", "entity.happy_ghast.riding"));
        this.player = player;
        this.ghast = ghast;
        this.repeat = true;
        this.field_147666_i = AttenuationType.NONE;
        // 1.7.10 never starts a silent sound.
        this.volume = 0.001F;
        this.follow();
    }

    /** The ghast the player sits on, or null. */
    static EntityHappyGhast getGhast(Entity player) {
        Entity vehicle = player.ridingEntity instanceof EntitySeat seat ? seat.getVehicle() : player.ridingEntity;
        return vehicle instanceof EntityHappyGhast ghast ? ghast : null;
    }

    private void follow() {
        this.xPosF = (float) this.ghast.posX;
        this.yPosF = (float) this.ghast.posY;
        this.zPosF = (float) this.ghast.posZ;
    }

    @Override
    public void update() {
        if (this.ghast.isDead || getGhast(this.player) != this.ghast) {
            this.donePlaying = true;
            return;
        }
        double x = this.ghast.posX - this.ghast.prevPosX;
        double y = this.ghast.posY - this.ghast.prevPosY;
        double z = this.ghast.posZ - this.ghast.prevPosZ;
        float speed = MathHelper.sqrt_double(x * x + y * y + z * z);
        this.volume = speed < 0.01F ? 0.001F : AMPLIFIER * Math.min(speed, 1);
        this.follow();
    }
}
