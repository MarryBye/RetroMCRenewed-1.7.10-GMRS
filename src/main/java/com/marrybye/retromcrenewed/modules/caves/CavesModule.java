package com.marrybye.retromcrenewed.modules.caves;

import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.api.info.MobSpawn;
import com.marrybye.retromcrenewed.api.info.MobSpawns;
import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;
import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.common.world.WorldFeatures;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.caves.block.BlockSpeleothem;
import com.marrybye.retromcrenewed.modules.caves.block.CaveBlocks;
import com.marrybye.retromcrenewed.modules.caves.block.CaveInteractions;
import com.marrybye.retromcrenewed.modules.caves.block.TileEntityPotentSulfur;
import com.marrybye.retromcrenewed.modules.caves.entity.AxolotlSpawner;
import com.marrybye.retromcrenewed.modules.caves.entity.EntityAxolotl;
import com.marrybye.retromcrenewed.modules.caves.entity.EntityFallingStalactite;
import com.marrybye.retromcrenewed.modules.caves.world.CaveEvents;
import com.marrybye.retromcrenewed.modules.caves.world.CaveFeatures;
import com.marrybye.retromcrenewed.modules.ocean.world.ModernStructureTemplate;
import com.marrybye.retromcrenewed.modules.ocean.world.OceanBlockPlacer;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** Noise caves, the cave biomes and their content. */
public class CavesModule extends Module {

    public static final ModuleLogger LOG = new ModuleLogger("caves", () -> CavesConfig.debugLogging);

    private static CavesModule instance;

    public CavesModule() {
        super("caves");
        instance = this;
    }

    public static CavesModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        CavesConfig.FILE.load(event.getModConfigurationDirectory());
        CaveBlocks.init();
        GameRegistry.registerTileEntity(TileEntityPotentSulfur.class, "oceansandcaves:potent_sulfur");
        CaveItems.register();
        ModernStructureTemplate.addBlock("tuff", CaveBlocks.tuff, 0);
        ModernStructureTemplate.addBlock("sulfur", CaveBlocks.sulfur, 0);
        ModernStructureTemplate.addBlock("cinnabar", CaveBlocks.cinnabar, 0);
        ModernStructureTemplate.addBlock("potent_sulfur", CaveBlocks.potentSulfur, 0);
        ModernStructureTemplate.addBlock("sulfur_spike", CaveBlocks.sulfurSpike, BlockSpeleothem.UP);
        OceanBlockPlacer.addBareFloor(CaveBlocks.sulfur, CaveBlocks.cinnabar, CaveBlocks.potentSulfur);
        WorldFeatures.add(WorldFeatures.Stage.UNDERGROUND, CaveFeatures::generate);
        ModEntityRegistry.register(EntityFallingStalactite.class, "falling_stalactite", 160, 20, true);
        ModEntityRegistry.register(EntityAxolotl.class, "axolotl", 160, 3, true);
        MinecraftForge.EVENT_BUS.register(new CaveInteractions());
        MinecraftForge.TERRAIN_GEN_BUS.register(new CaveEvents());
        FMLCommonHandler.instance()
            .bus()
            .register(new AxolotlSpawner());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        CaveInteractions.init();
        MobSpawns.add(
            MobSpawn.of(EntityAxolotl.class)
                .group(4, 6)
                .place("spawn.retromcrenewed.lush_caves")
                .onlyIf(() -> CavesConfig.spawnAxolotls));
    }

    /** Client only: a drop or a floating speck of the spore blossom. */
    public void spawnSpore(World world, double x, double y, double z, boolean falling) {}

    /** Client only: a second of a geyser above the given number of water blocks. */
    public void spawnGeyser(World world, double x, double y, double z, int water) {}

    /** Client only: a second of gas around the given block above the water. */
    public void spawnNoxiousGasCloud(World world, int x, int y, int z) {}

    public void spawnSulfurBubble(World world, double x, double y, double z) {}
}
