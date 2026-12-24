package com.marrybye.retromcrenewed.modules.foliage;

import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.enchantment.EnchantmentTrailblazer;
import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Leaves that entities can walk through. */
public class FoliageModule extends Module {

    public static final ModuleLogger LOG = new ModuleLogger("foliage", () -> FoliageConfig.debugLogging);

    public FoliageModule() {
        super("foliage");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        FoliageConfig.synchronizeConfiguration(configFile(event, "passableleaves"));
        int wantedId = FoliageConfig.trailblazerEnchantmentId;
        int id = EnchantmentTrailblazer.register(wantedId);
        if (wantedId >= 0 && id < 0) {
            LOG.error("No free enchantment id for Trailblazer, the enchantment is not available.");
        } else if (id != wantedId) {
            LOG.warn("Enchantment id {} is taken, Trailblazer uses {}.", wantedId, id);
        }
    }

    @Override
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new LeafBehaviorHandler());
    }
}
