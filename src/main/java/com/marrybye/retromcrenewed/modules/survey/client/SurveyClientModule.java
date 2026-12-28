package com.marrybye.retromcrenewed.modules.survey.client;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.survey.SurveyConfig;
import com.marrybye.retromcrenewed.modules.survey.SurveyModule;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class SurveyClientModule extends SurveyModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.WORLD, new OptionScreen(SurveyConfig.FILE, UiIcons.BUILD));
    }
}
