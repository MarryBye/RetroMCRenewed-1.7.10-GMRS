package com.marrybye.retromcrenewed.modules.carry;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.carry.network.CarriedLook;
import com.marrybye.retromcrenewed.modules.carry.network.CarryAnswer;
import com.marrybye.retromcrenewed.modules.carry.network.CarryRequest;
import com.marrybye.retromcrenewed.modules.carry.network.RulesMessage;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Chests that players carry in their hands, with everything in them. */
public class CarryModule extends Module {

    public static final ModuleChannel CHANNEL = ModuleChannel.create("carry");
    private static CarryModule instance;

    public CarryModule() {
        super("carry");
        instance = this;
    }

    public static CarryModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        CarryConfig.FILE.load(event.getModConfigurationDirectory());
        CHANNEL.toServer(CarryRequest.Handler.class, CarryRequest.class)
            .toClient(CarryAnswer.Handler.class, CarryAnswer.class)
            .toClient(CarriedLook.Handler.class, CarriedLook.class)
            .toClient(RulesMessage.Handler.class, RulesMessage.class);
        CarryEvents events = new CarryEvents();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance()
            .bus()
            .register(events);
    }

    /** The player with this entity id in the world of this client. */
    public EntityPlayer findPlayer(int id) {
        return null;
    }

    /** Tells the player at this computer why it did not work. */
    public void showAnswer(Carrying.Result result) {}
}
