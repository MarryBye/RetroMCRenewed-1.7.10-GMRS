package com.marrybye.retromcrenewed.core.config;

import com.marrybye.retromcrenewed.common.ui.screen.ConfigScreenFactory;
import com.marrybye.retromcrenewed.common.ui.screen.MbConfigScreen;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Opens the config screen from the mod list. */
@SideOnly(Side.CLIENT)
public class RetroGuiFactory extends ConfigScreenFactory {

    public RetroGuiFactory() {
        super(MbConfigScreen.class);
    }
}
