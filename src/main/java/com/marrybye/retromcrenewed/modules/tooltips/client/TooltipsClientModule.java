package com.marrybye.retromcrenewed.modules.tooltips.client;

import com.marrybye.retromcrenewed.common.client.gui.tooltip.Tooltips;
import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;
import com.marrybye.retromcrenewed.common.client.input.KeyConflictContext;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** The options of {@link Tooltips}, which draws all of them. */
public class TooltipsClientModule extends Module {

    public TooltipsClientModule() {
        super("tooltips");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        TooltipsConfig.FILE.load(event.getModConfigurationDirectory());
        MbUiRegistry.register(OptionGroup.INTERFACE, new OptionScreen(TooltipsConfig.FILE, UiIcons.LIST));
        KeyBindingExt.setContext(Tooltips.COMPARE.getKeyDescription(), KeyConflictContext.GUI);
        ClientRegistry.registerKeyBinding(Tooltips.COMPARE);
        Tooltips.setOptions(
            () -> TooltipsConfig.modern,
            () -> TooltipsConfig.hints,
            () -> TooltipsConfig.compare,
            () -> TooltipsConfig.size);
    }
}
