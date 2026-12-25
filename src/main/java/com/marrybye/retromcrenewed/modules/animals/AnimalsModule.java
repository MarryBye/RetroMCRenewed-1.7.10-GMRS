package com.marrybye.retromcrenewed.modules.animals;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenSnow;
import net.minecraft.world.biome.BiomeGenTaiga;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.leash.Leashes;
import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;
import com.marrybye.retromcrenewed.common.world.WorldFeatures;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityBee;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityCamel;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityRabbit;
import com.marrybye.retromcrenewed.modules.animals.world.BeeNests;
import com.marrybye.retromcrenewed.modules.building.block.BlockSweetBerryBush;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.EntityRegistry;

/** Rabbits and bees with everything that belongs to them, and mutton. */
public class AnimalsModule extends Module {

    private static AnimalsModule instance;

    public AnimalsModule() {
        super("animals");
        instance = this;
    }

    public static AnimalsModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        AnimalsConfig.FILE.load(event.getModConfigurationDirectory());
        AnimalItems.init();
        ModEntityRegistry.registerMob(EntityRabbit.class, "rabbit");
        ModEntityRegistry.registerMob(EntityBee.class, "bee");
        ModEntityRegistry.registerMob(EntityCamel.class, "camel");
        MinecraftForge.EVENT_BUS.register(new AnimalEvents());
        Leashes.setEnabled(AnimalsConfig.modernLeashes);
        MinecraftForge.EVENT_BUS.register(new LeashEvents());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        BeeFlowers.init();
        AnimalRecipes.init();
        BlockSweetBerryBush.addImmune(EntityBee.class);
        AnimalItems.addDispensing();
        WorldFeatures.add(WorldFeatures.Stage.SURFACE, BeeNests::generate);
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        if (AnimalsConfig.spawnRabbits) addRabbits();
        if (AnimalsConfig.spawnCamels) EntityRegistry.addSpawn(
            EntityCamel.class,
            1,
            1,
            1,
            EnumCreatureType.creature,
            BiomeGenBase.desert,
            BiomeGenBase.desertHills);
    }

    /** The weights and group sizes of the biome files of 26.4. */
    private static void addRabbits() {
        List<BiomeGenBase> desert = new ArrayList<>();
        List<BiomeGenBase> snow = new ArrayList<>();
        List<BiomeGenBase> forest = new ArrayList<>();
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome == null) continue;
            if (biome == BiomeGenBase.desert || biome == BiomeGenBase.desertHills) desert.add(biome);
            else if (biome instanceof BiomeGenSnow) snow.add(biome);
            else if (biome instanceof BiomeGenTaiga || biome.biomeID == BiomeGenBase.forest.biomeID + 128)
                forest.add(biome);
        }
        addRabbits(12, desert);
        addRabbits(10, snow);
        addRabbits(4, forest);
    }

    private static void addRabbits(int weight, List<BiomeGenBase> biomes) {
        EntityRegistry
            .addSpawn(EntityRabbit.class, weight, 2, 3, EnumCreatureType.creature, biomes.toArray(new BiomeGenBase[0]));
    }

    /** The particle dripping_honey; only on the client. */
    public void showHoney(World world, double x, double y, double z) {}

    /** The particle falling_nectar; only on the client. */
    public void showNectar(World world, double x, double y, double z) {}
}
