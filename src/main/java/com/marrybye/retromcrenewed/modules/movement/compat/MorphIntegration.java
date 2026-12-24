package com.marrybye.retromcrenewed.modules.movement.compat;

import java.lang.reflect.Method;

import net.minecraft.entity.player.EntityPlayer;

import com.marrybye.retromcrenewed.modules.movement.MovementConfig;
import com.marrybye.retromcrenewed.modules.movement.MovementModule;

import cpw.mods.fml.common.Loader;

/** Players that the Morph mod turns into something else. */
public final class MorphIntegration {

    private static final Method MORPH_PROGRESS = find();

    private MorphIntegration() {}

    private static Method find() {
        if (!Loader.isModLoaded("Morph")) return null;
        try {
            return Class.forName("morph.api.Api")
                .getMethod("morphProgress", String.class, boolean.class);
        } catch (ReflectiveOperationException e) {
            MovementModule.LOG.warn("Morph has changed, its players keep their size", e);
            return null;
        }
    }

    public static boolean isMorphing(EntityPlayer player) {
        if (MORPH_PROGRESS == null || !MovementConfig.morphIntegration) return false;
        try {
            return (float) MORPH_PROGRESS.invoke(null, player.getCommandSenderName(), player.worldObj.isRemote) < 1.0F;
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }
}
