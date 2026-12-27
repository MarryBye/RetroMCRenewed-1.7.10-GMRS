package com.marrybye.retromcrenewed.bridges.mods;

import java.lang.reflect.Method;

import net.minecraft.entity.player.EntityPlayer;

import com.marrybye.retromcrenewed.bridges.IBridge;
import com.marrybye.retromcrenewed.modules.movement.MovementConfig;
import com.marrybye.retromcrenewed.modules.movement.MovementModule;

/** Players that the Morph mod turns into something else. */
public final class MorphBridge implements IBridge {

    private Method progress;

    @Override
    public void connect() {
        try {
            this.progress = Class.forName("morph.api.Api")
                .getMethod("morphProgress", String.class, boolean.class);
            MovementModule.setMorphing(this::isMorphing);
        } catch (ReflectiveOperationException e) {
            MovementModule.LOG.warn("Morph has changed, its players keep their size", e);
        }
    }

    private boolean isMorphing(EntityPlayer player) {
        if (!MovementConfig.morphIntegration) return false;
        try {
            return (float) this.progress.invoke(null, player.getCommandSenderName(), player.worldObj.isRemote) < 1.0F;
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }
}
