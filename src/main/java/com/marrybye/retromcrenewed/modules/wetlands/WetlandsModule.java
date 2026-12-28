package com.marrybye.retromcrenewed.modules.wetlands;

import net.minecraft.entity.EntityLiving;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.api.info.MobSpawn;
import com.marrybye.retromcrenewed.api.info.MobSpawns;
import com.marrybye.retromcrenewed.common.registry.BoatWoods;
import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;
import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.ocean.world.AquaBiomes;
import com.marrybye.retromcrenewed.modules.wetlands.entity.EntityFrog;
import com.marrybye.retromcrenewed.modules.wetlands.entity.EntityTadpole;
import com.marrybye.retromcrenewed.modules.wetlands.entity.FrogSpawner;
import com.marrybye.retromcrenewed.modules.wetlands.world.WetlandBiomes;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Mangrove swamps, mud and frogs. */
public class WetlandsModule extends Module {

    public static final ModuleLogger LOG = new ModuleLogger("wetlands", () -> WetlandsConfig.debugLogging);

    public WetlandsModule() {
        super("wetlands");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        WetlandsConfig.FILE.load(event.getModConfigurationDirectory());
        WetlandBlocks.register();
        WetlandItems.register();
        BoatWoods.add("mangrove", false, WetlandBlocks.mangrovePlanks);
        ModEntityRegistry.registerMob(EntityFrog.class, "frog");
        ModEntityRegistry.registerMob(EntityTadpole.class, "tadpole");
        WetlandBiomes.init();
        MinecraftForge.EVENT_BUS.register(new MudConversionHandler());
        FMLCommonHandler.instance()
            .bus()
            .register(new FrogSpawner());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        WetlandRecipes.register();
        addSwampMob(EntityFrog.class, 2, 5, "swamp_ground");
        addSwampMob(EntityTadpole.class, 2, 4, "water");
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        WetlandBiomes.checkId();
    }

    private static void addSwampMob(Class<? extends EntityLiving> mob, int min, int max, String place) {
        MobSpawns.add(
            MobSpawn.of(mob)
                .biomes(
                    biome -> AquaBiomes.isMangroveSwamp(biome)
                        || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SWAMP))
                .group(min, max)
                .place("spawn.retromcrenewed." + place)
                .onlyIf(() -> WetlandsConfig.spawnFrogs));
    }
}
