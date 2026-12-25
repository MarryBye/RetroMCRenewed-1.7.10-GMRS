package com.marrybye.retromcrenewed.modules.variants;

import com.marrybye.retromcrenewed.common.shape.ShapeBlocks;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.workstations.recipe.CuttingRecipes;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Every stone and every wood in every shape, also those of other mods. */
public class VariantsModule extends Module {

    public VariantsModule() {
        super("variants");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        VariantsConfig.FILE.load(event.getModConfigurationDirectory());
        ShapeBlocks.showForeign = VariantsConfig.listed;
    }

    @Override
    public void init(FMLInitializationEvent event) {
        KnownParts.init();
        StoneVariants.init();
        WoodVariants.init();
        CuttingRecipes.STONECUTTER.addSource(stack -> Cutting.get(stack, false));
        CuttingRecipes.SAWMILL.addSource(stack -> Cutting.get(stack, true));
    }

    /** After all mods have added their blocks to the ore dictionary, and before the textures are loaded. */
    @Override
    public void loadComplete(FMLLoadCompleteEvent event) {
        ForeignBlocks.init();
    }
}
