package com.marrybye.retromcrenewed.modules.skins.client;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;

import com.marrybye.retromcrenewed.common.client.animation.BipedAnimation;
import com.marrybye.retromcrenewed.common.client.animation.BipedPose;

/** Applies {@link ModernPose} to every model on a player, so that armor of this and other mods follows the body. */
final class ModernPoseAnimation implements BipedAnimation {

    /** Models that mobs share with players have to get their own pose back. */
    private final Set<ModelBiped> posed = Collections.newSetFromMap(new WeakHashMap<>());

    @Override
    public void after(BipedPose pose) {
        if (pose.entity instanceof AbstractClientPlayer && ModernPose.isActive()) {
            ModernPose.apply(pose.model);
            this.posed.add(pose.model);
        } else if (!this.posed.isEmpty() && this.posed.remove(pose.model)) {
            ModernPose.reset(pose.model);
        }
    }
}
