package com.marrybye.retromcrenewed.modules.animals.client;

import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.modules.animals.entity.EntityBee;

/** The humming of a bee, which is louder the faster it flies: BeeSoundInstance of 26.4. */
final class BeeSound extends MovingSound {

    private final EntityBee bee;
    private final boolean angry;

    BeeSound(EntityBee bee, boolean angry) {
        super(new ResourceLocation("retromcrenewed:entity.bee." + (angry ? "loop_aggressive" : "loop")));
        this.bee = bee;
        this.angry = angry;
        this.repeat = true;
        // The sound engine does not start silent sounds.
        this.volume = 0.01F;
        this.follow();
    }

    private void follow() {
        this.xPosF = (float) this.bee.posX;
        this.yPosF = (float) this.bee.posY;
        this.zPosF = (float) this.bee.posZ;
    }

    @Override
    public void update() {
        if (this.bee.isDead) {
            this.donePlaying = true;
            return;
        }
        if (this.bee.isAngry() != this.angry) {
            this.donePlaying = true;
            // The list of sounds is being walked through right now.
            AnimalsClientModule.play(new BeeSound(this.bee, !this.angry));
            return;
        }
        this.follow();
        double x = this.bee.posX - this.bee.prevPosX;
        double z = this.bee.posZ - this.bee.prevPosZ;
        float speed = MathHelper.sqrt_double(x * x + z * z);
        if (speed < 0.01F) {
            this.volume = 0;
            return;
        }
        float min = this.bee.isChild() ? 1.1F : 0.7F;
        float max = this.bee.isChild() ? 1.5F : 1.1F;
        this.field_147663_c = min + MathHelper.clamp_float(speed, min, max) * (max - min);
        this.volume = Math.min(speed, 0.5F) * 1.2F;
    }
}
