package com.marrybye.retromcrenewed.modules.trims.client;

import java.util.Arrays;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.trims.ArmorTrim;
import com.marrybye.retromcrenewed.modules.trims.TrimsConfig;
import com.marrybye.retromcrenewed.modules.trims.TrimsModule;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class TrimsClientModule extends TrimsModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.EQUIPMENT, new OptionScreen(TrimsConfig.FILE, UiIcons.DIAMOND_SWORD));
        MinecraftForge.EVENT_BUS.register(new TrimIcons());
    }

    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        ArmorTrim trim = ArmorTrim.of(event.itemStack);
        if (trim == null || event.toolTip.isEmpty()) return;
        event.toolTip.addAll(
            1,
            Arrays.asList(
                EnumChatFormatting.GRAY + text("item.retromcrenewed.smithing_template.upgrade"),
                " " + trim.material.color + text("trim_pattern.retromcrenewed." + trim.pattern.getName()),
                " " + trim.material.color + text("trim_material.retromcrenewed." + trim.material.getName())));
    }

    private static String text(String key) {
        return StatCollector.translateToLocal(key);
    }
}
