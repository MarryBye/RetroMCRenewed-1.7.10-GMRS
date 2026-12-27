package com.marrybye.retromcrenewed.modules.nei.client;

import org.apache.logging.log4j.LogManager;

import com.marrybye.retromcrenewed.common.compat.OtherMod;
import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;

/** Shows the recipes of all stations of this mod in Not Enough Items. */
public class NeiClientModule extends Module {

    private boolean active = OtherMod.NOT_ENOUGH_ITEMS.isLoaded();

    public NeiClientModule() {
        super("nei");
    }

    @Override
    public void init(FMLInitializationEvent event) {
        // No method references: they would load the pages outside of the try block.
        this.run(() -> RecipePages.sendIcons());
    }

    /** After all recipes. */
    @Override
    public void loadComplete(FMLLoadCompleteEvent event) {
        this.run(() -> RecipePages.register());
    }

    private void run(Runnable action) {
        if (!this.active) return;
        try {
            action.run();
        } catch (LinkageError | RuntimeException e) {
            this.active = false;
            LogManager.getLogger("RetroMC Renewed")
                .warn("This version of Not Enough Items cannot show our recipes", e);
        }
    }
}
