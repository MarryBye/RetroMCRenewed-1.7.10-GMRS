package com.marrybye.retromcrenewed.modules.depths;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.terraingen.InitMapGenEvent;

import com.marrybye.retromcrenewed.api.info.OreDeposits;
import com.marrybye.retromcrenewed.common.world.WorldFeatures;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.depths.world.DeepStones;
import com.marrybye.retromcrenewed.modules.depths.world.DeepslateLayer;
import com.marrybye.retromcrenewed.modules.depths.world.LargeOreVeins;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** What lies below: deepslate and the stones in it. The height of 1.7.10 ends at 0, so all of it is squeezed. */
public class DepthsModule extends Module {

    public DepthsModule() {
        super("depths");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        DepthsConfig.FILE.load(event.getModConfigurationDirectory());
        DepthsBlocks.init();
        MinecraftForge.TERRAIN_GEN_BUS.register(this);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        DepthsRecipes.init();
        OreDeposits.add(DeepStones::getDeposits);
        OreDeposits.add(LargeOreVeins::getDeposits);
        WorldFeatures.add(WorldFeatures.Stage.UNDERGROUND, LargeOreVeins::generate);
        WorldFeatures.add(WorldFeatures.Stage.UNDERGROUND, DeepStones::generate);
    }

    /** Ravines are the last carver. Those of 1.7.10 and of other mods only cut through stone, so the layer is later. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onInitRavines(InitMapGenEvent event) {
        if (event.type == InitMapGenEvent.EventType.RAVINE) event.newGen = new DeepslateLayer(event.newGen);
    }
}
