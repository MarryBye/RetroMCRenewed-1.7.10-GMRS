package com.marrybye.retromcrenewed.modules.caves;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.api.info.MobSpawn;
import com.marrybye.retromcrenewed.api.info.MobSpawns;
import com.marrybye.retromcrenewed.api.info.Multiblock;
import com.marrybye.retromcrenewed.api.info.Multiblocks;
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
        addStructures();
        MobSpawns.add(
            MobSpawn.of(EntityAxolotl.class)
                .group(4, 6)
                .place("spawn.retromcrenewed.lush_caves")
                .onlyIf(() -> CavesConfig.spawnAxolotls));
    }

    private static void addStructures() {
        Multiblocks.add(
            Multiblock.of("retromcrenewed.geyser", new ItemStack(CaveBlocks.potentSulfur))
                .name("multiblock.retromcrenewed.geyser")
                .note("multiblock.retromcrenewed.geyser.note")
                .where('L', Blocks.lava, 0)
                .where('S', CaveBlocks.potentSulfur, 0)
                .where('W', Blocks.water, 0)
                .layer("L")
                .layer("S")
                .layer("W"));
        for (boolean isLava : new boolean[] { true, false }) {
            String name = isLava ? "dripping_lava" : "dripping_water";
            ItemStack bucket = new ItemStack(isLava ? Items.lava_bucket : Items.water_bucket);
            Multiblocks.add(
                Multiblock.of("retromcrenewed." + name, new ItemStack(CaveBlocks.pointedDripstone))
                    .name("multiblock.retromcrenewed." + name)
                    .note("multiblock.retromcrenewed." + name + ".note")
                    .makes(bucket)
                    .where('C', new Multiblock.State(Blocks.cauldron, 0, new ItemStack(Items.cauldron)))
                    .where('D', CaveBlocks.pointedDripstone, BlockSpeleothem.TIP)
                    .where('S', Blocks.stone, 0)
                    .where('L', isLava ? Blocks.lava : Blocks.water, 0)
                    .layer("C")
                    .layer("D")
                    .layer("S")
                    .layer("L"));
        }
    }

    /** Client only: a drop or a floating speck of the spore blossom. */
    public void spawnSpore(World world, double x, double y, double z, boolean falling) {}

    /** Client only: a second of a geyser above the given number of water blocks. */
    public void spawnGeyser(World world, double x, double y, double z, int water) {}

    /** Client only: a second of gas around the given block above the water. */
    public void spawnNoxiousGasCloud(World world, int x, int y, int z) {}

    public void spawnSulfurBubble(World world, double x, double y, double z) {}
}
