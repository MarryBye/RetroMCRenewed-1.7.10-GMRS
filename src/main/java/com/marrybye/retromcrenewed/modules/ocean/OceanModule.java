package com.marrybye.retromcrenewed.modules.ocean;

import java.util.function.Predicate;

import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityEvent;

import com.marrybye.retromcrenewed.api.info.LootSource;
import com.marrybye.retromcrenewed.api.info.LootSources;
import com.marrybye.retromcrenewed.api.info.Multiblocks;
import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;
import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockBubbleColumn;
import com.marrybye.retromcrenewed.modules.ocean.block.TileEntityConduit;
import com.marrybye.retromcrenewed.modules.ocean.enchantment.TridentEnchantments;
import com.marrybye.retromcrenewed.modules.ocean.enchantment.TridentHandler;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityAquaFish;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityDrowned;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityGuardian;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityThrownTrident;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityTurtle;
import com.marrybye.retromcrenewed.modules.ocean.entity.IRockableBoat;
import com.marrybye.retromcrenewed.modules.ocean.entity.OceanSpawnHandler;
import com.marrybye.retromcrenewed.modules.ocean.entity.SquidSpawnRules;
import com.marrybye.retromcrenewed.modules.ocean.entity.TurtleSpawner;
import com.marrybye.retromcrenewed.modules.ocean.fishing.ModernFishing;
import com.marrybye.retromcrenewed.modules.ocean.network.OceanNetwork;
import com.marrybye.retromcrenewed.modules.ocean.network.PacketSwimSync;
import com.marrybye.retromcrenewed.modules.ocean.world.AquaBiomes;
import com.marrybye.retromcrenewed.modules.ocean.world.BiomeWaterFogColors;
import com.marrybye.retromcrenewed.modules.ocean.world.OceanBiomeEvents;
import com.marrybye.retromcrenewed.modules.ocean.world.OceanLoot;
import com.marrybye.retromcrenewed.modules.ocean.world.OceanStructureEvents;
import com.marrybye.retromcrenewed.modules.ocean.world.OceanWorldGenerator;
import com.marrybye.retromcrenewed.modules.ocean.world.VanillaSpongeReplacer;
import com.marrybye.retromcrenewed.modules.waterlogging.FluidlogManager;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** Oceans, rivers, their plants, structures, mobs and items. */
public class OceanModule extends Module {

    private static Predicate<EntityItem> sinking = item -> false;

    public static final ModuleLogger LOG = new ModuleLogger("ocean", () -> OceanConfig.debugLogging);

    private static OceanModule instance;

    public OceanModule() {
        super("ocean");
        instance = this;
    }

    public static OceanModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        OceanConfig.FILE.load(event.getModConfigurationDirectory());
        OceanNetwork.register();
        OceanBlocks.register();
        GameRegistry.registerTileEntity(TileEntityConduit.class, "oceansandcaves.conduit");
        OceanItems.register();
        TridentEnchantments.init();
        ModEntityRegistry.register(EntityAquaFish.class, "aqua_fish", 64, 3, true);
        ModEntityRegistry.registerMob(EntityDrowned.class, "drowned");
        ModEntityRegistry.registerMob(EntityGuardian.class, "guardian");
        ModEntityRegistry.register(EntityThrownTrident.class, "thrown_trident", 64, 20, false);
        ModEntityRegistry.registerMob(EntityTurtle.class, "turtle");
        AquaBiomes.init();
        OceanSpawnHandler.describe();
        OceanWorldGenerator.init();
        FluidlogManager.setBlockChangeListener(BlockBubbleColumn::onBlockChanged);
        VanillaSpongeReplacer.init();

        OceanBiomeEvents biomeEvents = new OceanBiomeEvents();
        MinecraftForge.TERRAIN_GEN_BUS.register(biomeEvents);
        MinecraftForge.EVENT_BUS.register(biomeEvents);
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new OceanBonemealHandler());
        MinecraftForge.EVENT_BUS.register(new SquidSpawnRules());
        MinecraftForge.EVENT_BUS.register(new OceanStructureEvents());
        MinecraftForge.EVENT_BUS.register(new TridentHandler());
        FMLCommonHandler.instance()
            .bus()
            .register(new OceanSpawnHandler());
        FMLCommonHandler.instance()
            .bus()
            .register(new TurtleSpawner());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        OceanRecipes.register();
        ModernFishing.initLoot();
        OceanLoot.describe();
        Multiblocks.add(TileEntityConduit::describe);
        LootSources
            .add(LootSource.of("retromcrenewed.fishing", () -> new ItemStack(Items.fishing_rod), ModernFishing::fish));
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        AquaBiomes.checkIds();
        BiomeWaterFogColors.recomputeColors();
    }

    @Override
    public void loadComplete(FMLLoadCompleteEvent event) {
        AquaBiomes.listReplacedOceans();
        AquaBiomes.inheritSpawns();
    }

    @SubscribeEvent
    public void onEntityConstructing(EntityEvent.EntityConstructing event) {
        if (event.entity instanceof EntityBoat) ((IRockableBoat) event.entity).aqua$doRegisterData();
    }

    /** Client only: an elder guardian cursed the local player. */
    public void onElderGuardianCurse(boolean playSound) {}

    /** Client only: position of a swimming mob. */
    public void onSwimSync(PacketSwimSync message) {}

    /** Items of another mod that do something at the bottom, so they never float. */
    public static void setSinking(Predicate<EntityItem> isSinking) {
        sinking = isSinking;
    }

    public static boolean isSinking(EntityItem item) {
        return sinking.test(item);
    }
}
