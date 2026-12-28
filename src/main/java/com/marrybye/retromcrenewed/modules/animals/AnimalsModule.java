package com.marrybye.retromcrenewed.modules.animals;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenMesa;
import net.minecraft.world.biome.BiomeGenSavanna;
import net.minecraft.world.biome.BiomeGenSnow;
import net.minecraft.world.biome.BiomeGenTaiga;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.api.info.MobSpawn;
import com.marrybye.retromcrenewed.api.info.MobSpawns;
import com.marrybye.retromcrenewed.common.leash.Leashes;
import com.marrybye.retromcrenewed.common.mount.ContainerMount;
import com.marrybye.retromcrenewed.common.mount.MountGuis;
import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;
import com.marrybye.retromcrenewed.common.registry.ModGuis;
import com.marrybye.retromcrenewed.common.world.WorldFeatures;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityArmadillo;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityBee;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityCamel;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityRabbit;
import com.marrybye.retromcrenewed.modules.animals.world.BeeNests;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.EntityRegistry;

/** Rabbits, bees, camels and armadillos with everything that belongs to them, and mutton. */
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
        ModEntityRegistry.registerMob(EntityArmadillo.class, "armadillo");
        ModGuis.register(MountGuis.GUI, MountGuis.GUI, new MountGuis() {

            @Override
            protected Object createScreen(EntityPlayer player, ContainerMount container) {
                return AnimalsModule.this.createMountScreen(player, container);
            }
        });
        MinecraftForge.EVENT_BUS.register(new AnimalEvents());
        MinecraftForge.EVENT_BUS.register(new WolfArmor());
        Leashes.setEnabled(AnimalsConfig.modernLeashes);
        MinecraftForge.EVENT_BUS.register(new LeashEvents());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        AnimalRecipes.init();
        AnimalItems.addDispensing();
        AnimalEvents.addDrops();
        MobSpawns.add(
            MobSpawn.of(EntityBee.class)
                .group(2, 3)
                .place("spawn.retromcrenewed.bee_nest"));
        WorldFeatures.add(WorldFeatures.Stage.SURFACE, BeeNests::generate);
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        if (AnimalsConfig.farmAnimalsInSnow) addFarmAnimalsToSnow();
        if (AnimalsConfig.spawnRabbits) addRabbits();
        if (AnimalsConfig.spawnArmadillos) addArmadillos();
        if (AnimalsConfig.spawnCamels) EntityRegistry
            .addSpawn(EntityCamel.class, 1, 1, 1, EnumCreatureType.creature, deserts().toArray(new BiomeGenBase[0]));
    }

    /** The rare variant has an id that is 128 higher. */
    private static List<BiomeGenBase> deserts() {
        List<BiomeGenBase> deserts = new ArrayList<>();
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome == null) continue;
            if (biome == BiomeGenBase.desert || biome == BiomeGenBase.desertHills
                || biome.biomeID == BiomeGenBase.desert.biomeID + 128) deserts.add(biome);
        }
        return deserts;
    }

    /** Savannas and badlands with all their variants, whose ids are 128 higher. */
    private static void addArmadillos() {
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        for (int id = 0; id < biomes.length; id++) {
            if (biomes[id] == null) continue;
            BiomeGenBase base = id >= 128 && biomes[id - 128] != null ? biomes[id - 128] : biomes[id];
            if (biomes[id] instanceof BiomeGenSavanna || base instanceof BiomeGenSavanna)
                EntityRegistry.addSpawn(EntityArmadillo.class, 10, 2, 3, EnumCreatureType.creature, biomes[id]);
            else if (biomes[id] instanceof BiomeGenMesa || base instanceof BiomeGenMesa)
                EntityRegistry.addSpawn(EntityArmadillo.class, 6, 1, 2, EnumCreatureType.creature, biomes[id]);
        }
    }

    /**
     * Neither 1.7.10 nor 26.4 has farm animals in the ice plains, which leaves whole regions without them. They have
     * half of their usual weights here, so that rabbits stay the most common animal.
     */
    private static void addFarmAnimalsToSnow() {
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (!(biome instanceof BiomeGenSnow)) continue;
            EntityRegistry.addSpawn(EntitySheep.class, 6, 4, 4, EnumCreatureType.creature, biome);
            EntityRegistry.addSpawn(EntityPig.class, 5, 4, 4, EnumCreatureType.creature, biome);
            EntityRegistry.addSpawn(EntityChicken.class, 5, 4, 4, EnumCreatureType.creature, biome);
            EntityRegistry.addSpawn(EntityCow.class, 4, 4, 4, EnumCreatureType.creature, biome);
        }
    }

    /** The weights and group sizes of the biome files of 26.4. */
    private static void addRabbits() {
        List<BiomeGenBase> desert = deserts();
        List<BiomeGenBase> snow = new ArrayList<>();
        List<BiomeGenBase> forest = new ArrayList<>();
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome == null) continue;
            if (biome instanceof BiomeGenSnow) snow.add(biome);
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

    /** Only on the client. */
    protected Object createMountScreen(EntityPlayer player, ContainerMount container) {
        return null;
    }

    /** The particle dripping_honey; only on the client. */
    public void showHoney(World world, double x, double y, double z) {}

    /** The particle falling_nectar; only on the client. */
    public void showNectar(World world, double x, double y, double z) {}
}
