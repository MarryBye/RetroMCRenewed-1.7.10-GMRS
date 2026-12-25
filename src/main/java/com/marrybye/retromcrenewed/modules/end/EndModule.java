package com.marrybye.retromcrenewed.modules.end;

import net.minecraft.entity.EntityList;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.mixins.early.end.EntityListAccessor;
import com.marrybye.retromcrenewed.modules.end.dragon.DragonFight;
import com.marrybye.retromcrenewed.modules.end.dragon.EntityDragonFireball;
import com.marrybye.retromcrenewed.modules.end.dragon.EntityModernDragon;
import com.marrybye.retromcrenewed.modules.end.world.EndBiomes;
import com.marrybye.retromcrenewed.modules.end.world.EndFeatures;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** The End as it became with 1.9. */
public class EndModule extends Module {

    private static EndModule instance;

    public EndModule() {
        super("end");
        instance = this;
    }

    public static EndModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        EndConfig.FILE.load(event.getModConfigurationDirectory());
        EndBlocks.init();
        EndBiomes.init();
        ModEntityRegistry.register(EntityDragonFireball.class, "dragon_fireball", 64, 10, true);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        EndRecipes.init();
        GameRegistry.registerWorldGenerator(new EndFeatures(), 0);
        FMLCommonHandler.instance()
            .bus()
            .register(this);
        if (EndConfig.modernDragonFight) replaceDragon();
    }

    /** The new dragon has the name and the number of the old one, which stays known for mods that create it. */
    private static void replaceDragon() {
        String name = EntityList.classToStringMapping.get(EntityDragon.class);
        Integer id = EntityListAccessor.end$getIds()
            .get(EntityDragon.class);
        EntityList.stringToClassMapping.put(name, EntityModernDragon.class);
        EntityList.classToStringMapping.put(EntityModernDragon.class, name);
        EntityList.IDtoClassMapping.put(id, EntityModernDragon.class);
        EntityListAccessor.end$getIds()
            .put(EntityModernDragon.class, id);
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        DragonFight fight = DragonFight.get(event.world);
        if (fight != null) fight.tick();
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        EndBiomes.checkIds();
    }

    /** The particle end_rod; only on the client. */
    public void showEndRod(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {}
}
