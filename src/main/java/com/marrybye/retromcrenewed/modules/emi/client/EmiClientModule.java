package com.marrybye.retromcrenewed.modules.emi.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.common.client.gui.SelfDrawnScreens;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotHints;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.modules.emi.EmiModule;
import com.marrybye.retromcrenewed.modules.emi.client.bom.BoM;
import com.marrybye.retromcrenewed.modules.emi.client.config.EmiConfig;
import com.marrybye.retromcrenewed.modules.emi.client.config.EmiOptions;
import com.marrybye.retromcrenewed.modules.emi.client.input.EmiGamepad;
import com.marrybye.retromcrenewed.modules.emi.client.input.EmiHints;
import com.marrybye.retromcrenewed.modules.emi.client.platform.EmiAgnos;
import com.marrybye.retromcrenewed.modules.emi.client.platform.EmiClient;
import com.marrybye.retromcrenewed.modules.emi.client.platform.EmiEvents;
import com.marrybye.retromcrenewed.modules.emi.client.screen.EmiResourceManager;
import com.marrybye.retromcrenewed.modules.emi.network.ViewMessage;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class EmiClientModule extends EmiModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        EmiAgnos.asmDataTable = event.getAsmData();
        EmiAgnos.addPlugin(new VanillaPlugin(), "emi");
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        EmiConfig.loadConfig();
        MbUiRegistry.register(OptionGroup.INTERFACE, new EmiOptions());
        EmiGamepad.register();
        SlotHints.add(EmiHints::describeSlot);
        ((IReloadableResourceManager) Minecraft.getMinecraft()
            .getResourceManager()).registerReloadListener(EmiResourceManager.instance);
        EmiEvents events = new EmiEvents();
        SelfDrawnScreens.add(events);
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance()
            .bus()
            .register(events);
    }

    @Override
    public void onServerFound() {
        EmiClient.onServer = true;
    }

    @Override
    public void view(ViewMessage.View view, ResourceLocation id) {
        if (view == ViewMessage.View.TREE) {
            EmiApi.viewRecipeTree();
            return;
        }
        EmiRecipe recipe = EmiApi.getRecipeManager()
            .getRecipe(id);
        if (recipe == null) return;
        if (view == ViewMessage.View.RECIPE) EmiApi.displayRecipe(recipe);
        else if (view == ViewMessage.View.TREE_GOAL) BoM.setGoal(recipe);
        else if (BoM.tree != null) {
            for (EmiStack stack : recipe.getOutputs()) BoM.tree.addResolution(stack, recipe);
        }
    }
}
