package com.marrybye.retromcrenewed.modules.mobs;

import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.item.SpawnEggs;
import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.mobs.entity.BiomeMobEvents;
import com.marrybye.retromcrenewed.modules.mobs.entity.BiomeMobSpawns;
import com.marrybye.retromcrenewed.modules.mobs.entity.EntityLooks;
import com.marrybye.retromcrenewed.modules.mobs.entity.GolemRepair;
import com.marrybye.retromcrenewed.modules.mobs.item.ItemSpawnEgg;
import com.marrybye.retromcrenewed.modules.mobs.network.MobsNetwork;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Monsters and animals that differ by climate and place. */
public class MobsModule extends Module {

    public static final ModuleLogger LOG = new ModuleLogger("mobs", () -> MobsConfig.debugLogging);

    private static MobsModule instance;

    public MobsModule() {
        super("mobs");
        instance = this;
    }

    public static MobsModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        MobsConfig.FILE.load(event.getModConfigurationDirectory());
        MobsNetwork.register();
        MobItems.register();
        SpawnEggs.setSource(ItemSpawnEgg::of);
        MobEntities.register();
        BiomeMobSpawns.describe();
        MinecraftForge.EVENT_BUS.register(new BiomeMobEvents());
        MinecraftForge.EVENT_BUS.register(new EntityLooks());
        MinecraftForge.EVENT_BUS.register(new GolemRepair());
    }

    /** Client only: the climate look of an animal. */
    public void onEntityLook(int entityId, int look) {}
}
