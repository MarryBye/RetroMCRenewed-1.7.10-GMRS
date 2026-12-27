package com.marrybye.retromcrenewed.modules.signs.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiEditSign;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.sign.SignData;
import com.marrybye.retromcrenewed.common.sign.SignKind;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.mixins.early.signs.client.GuiEditSignAccessor;
import com.marrybye.retromcrenewed.modules.signs.SignsConfig;
import com.marrybye.retromcrenewed.modules.signs.SignsModule;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class SignsClientModule extends SignsModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MinecraftForge.EVENT_BUS.register(this);
        MbUiRegistry.register(OptionGroup.BLOCKS, new OptionScreen(SignsConfig.FILE, UiIcons.LANGUAGE));
    }

    @Override
    public void openScreen(int x, int y, int z, SignKind kind, int side, NBTTagCompound tag) {
        // A copy, because the world does not have the sign yet if it has just been placed.
        TileEntity tile = TileEntity.createAndLoadEntity(tag);
        if (tile instanceof TileEntitySign sign) {
            Minecraft.getMinecraft()
                .displayGuiScreen(new SignScreen(sign, kind, side));
        }
    }

    /** A sign that another mod opens by itself. Screens of other mods stay. */
    @SubscribeEvent
    public void onOpen(GuiOpenEvent event) {
        if (event.gui == null || event.gui.getClass() != GuiEditSign.class) return;
        TileEntitySign sign = ((GuiEditSignAccessor) event.gui).signs$getSign();
        event.gui = new SignScreen(sign, SignKind.of(sign.getBlockType()), SignData.FRONT);
    }
}
