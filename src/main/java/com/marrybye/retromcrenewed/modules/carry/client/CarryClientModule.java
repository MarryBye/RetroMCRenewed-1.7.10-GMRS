package com.marrybye.retromcrenewed.modules.carry.client;

import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.client.animation.BipedAnimations;
import com.marrybye.retromcrenewed.common.client.gui.UseHints;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.carry.Carrier;
import com.marrybye.retromcrenewed.modules.carry.CarryConfig;
import com.marrybye.retromcrenewed.modules.carry.CarryModule;
import com.marrybye.retromcrenewed.modules.carry.Carrying;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class CarryClientModule extends CarryModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.BLOCKS, new OptionScreen(CarryConfig.FILE, UiIcons.PLACE));
        BipedAnimations.register(BipedAnimations.Order.MODEL, new CarryPose());
        Offhand.addTaken((player, isOffhand) -> Carrier.isCarrying(player));
        MinecraftForge.EVENT_BUS.register(new CarriedBlockRenderer());
        UseHints.addFirst(CarryHints::find);
        CarryControls controls = new CarryControls();
        MinecraftForge.EVENT_BUS.register(controls);
        FMLCommonHandler.instance()
            .bus()
            .register(controls);
    }

    @Override
    public EntityPlayer findPlayer(int id) {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.theWorld != null && mc.theWorld.getEntityByID(id) instanceof EntityPlayer player ? player : null;
    }

    @Override
    public void showAnswer(Carrying.Result result) {
        if (result != Carrying.Result.DONE) CarryHints.show(
            result.name()
                .toLowerCase(Locale.ROOT));
    }
}
