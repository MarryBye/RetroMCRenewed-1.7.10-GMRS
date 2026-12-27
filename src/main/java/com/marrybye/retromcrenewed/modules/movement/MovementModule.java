package com.marrybye.retromcrenewed.modules.movement;

import java.util.function.Predicate;

import net.minecraft.entity.player.EntityPlayer;

import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.movement.network.MovementNetwork;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Swimming, crawling, the poses and sizes of players and the Riptide spin. */
public class MovementModule extends Module {

    private static Predicate<EntityPlayer> morphing = player -> false;

    public static final ModuleLogger LOG = new ModuleLogger("movement", () -> MovementConfig.debugLogging);

    private static MovementModule instance;

    public MovementModule() {
        super("movement");
        instance = this;
    }

    public static MovementModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        MovementConfig.FILE.load(event.getModConfigurationDirectory());
        MovementNetwork.register();
        SwiftSneak.init();
    }

    /** Client only: the server started or stopped the Riptide spin of the local player. */
    public void onSpinAttack(boolean active) {}

    /** Another mod knows which players are something else for now. They keep the size that it gives them. */
    public static void setMorphing(Predicate<EntityPlayer> isMorphing) {
        morphing = isMorphing;
    }

    public static boolean isMorphing(EntityPlayer player) {
        return morphing.test(player);
    }
}
