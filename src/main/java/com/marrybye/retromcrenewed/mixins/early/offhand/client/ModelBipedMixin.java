package com.marrybye.retromcrenewed.mixins.early.offhand.client;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.modules.offhand.client.Hands;

/**
 * When the second hand does something, the pose is that of a player who does it with the right one, seen in a mirror.
 * So
 * all animations, also of other mods, work for both hands.
 */
@Mixin(ModelBiped.class)
public class ModelBipedMixin {

    /** Half a step: the other leg is in front. */
    @Unique
    private static final float offhand$HALF_STEP = (float) Math.PI / 0.6662F;

    @Shadow
    public ModelRenderer bipedHead;
    @Shadow
    public ModelRenderer bipedHeadwear;
    @Shadow
    public ModelRenderer bipedBody;
    @Shadow
    public ModelRenderer bipedRightArm;
    @Shadow
    public ModelRenderer bipedLeftArm;
    @Shadow
    public ModelRenderer bipedRightLeg;
    @Shadow
    public ModelRenderer bipedLeftLeg;

    @WrapMethod(method = "setRotationAngles")
    private void offhand$pose(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch,
        float scale, Entity entity, Operation<Void> original) {
        if (!(entity instanceof AbstractClientPlayer player) || !Hands.isOffhandPose(player)) {
            original.call(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
            return;
        }
        Offhand.run(
            player,
            () -> original
                .call(limbSwing + offhand$HALF_STEP, limbSwingAmount, age, -headYaw, headPitch, scale, entity));
        offhand$mirror(this.bipedHead, this.bipedHead);
        offhand$mirror(this.bipedHeadwear, this.bipedHeadwear);
        offhand$mirror(this.bipedBody, this.bipedBody);
        offhand$mirror(this.bipedRightArm, this.bipedLeftArm);
        offhand$mirror(this.bipedRightLeg, this.bipedLeftLeg);
    }

    @Unique
    private static void offhand$mirror(ModelRenderer first, ModelRenderer second) {
        float[] pose = offhand$getPose(first);
        offhand$setMirrored(first, offhand$getPose(second));
        offhand$setMirrored(second, pose);
    }

    @Unique
    private static float[] offhand$getPose(ModelRenderer part) {
        return new float[] { part.rotationPointX, part.rotationPointY, part.rotationPointZ, part.rotateAngleX,
            part.rotateAngleY, part.rotateAngleZ };
    }

    @Unique
    private static void offhand$setMirrored(ModelRenderer part, float[] pose) {
        part.rotationPointX = -pose[0];
        part.rotationPointY = pose[1];
        part.rotationPointZ = pose[2];
        part.rotateAngleX = pose[3];
        part.rotateAngleY = -pose[4];
        part.rotateAngleZ = -pose[5];
    }
}
