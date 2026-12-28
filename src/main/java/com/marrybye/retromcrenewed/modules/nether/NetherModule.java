package com.marrybye.retromcrenewed.modules.nether;

import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.api.info.LootSource;
import com.marrybye.retromcrenewed.api.info.LootSources;
import com.marrybye.retromcrenewed.api.info.OreDeposits;
import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;
import com.marrybye.retromcrenewed.common.world.ChestLoot;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityHappyGhast;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityHoglin;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityPiglin;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityPiglinBrute;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityStrider;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityZoglin;
import com.marrybye.retromcrenewed.modules.nether.entity.NetherSpawns;
import com.marrybye.retromcrenewed.modules.nether.entity.PiglinItems;
import com.marrybye.retromcrenewed.modules.nether.entity.StriderSpawner;
import com.marrybye.retromcrenewed.modules.nether.world.NetherBiomes;
import com.marrybye.retromcrenewed.modules.nether.world.NetherFeatures;
import com.marrybye.retromcrenewed.modules.nether.world.structure.NetherStructures;
import com.marrybye.retromcrenewed.modules.village.world.VillageLootSources;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** The Nether as it became with 1.16. */
public class NetherModule extends Module {

    private static NetherModule instance;

    public NetherModule() {
        super("nether");
        instance = this;
    }

    public static NetherModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        NetherConfig.FILE.load(event.getModConfigurationDirectory());
        NetherBlocks.init();
        SoulSpeed.init();
        ModEntityRegistry.registerMob(EntityPiglin.class, "piglin");
        ModEntityRegistry.registerMob(EntityPiglinBrute.class, "piglin_brute");
        ModEntityRegistry.registerMob(EntityHoglin.class, "hoglin");
        ModEntityRegistry.registerMob(EntityZoglin.class, "zoglin");
        ModEntityRegistry.registerMob(EntityStrider.class, "strider");
        ModEntityRegistry.register(EntityHappyGhast.class, "happy_ghast", 160, 3, true);
        // The game looks for entities only this far from their feet, and the ghast is 4 blocks high.
        World.MAX_ENTITY_RADIUS = Math.max(World.MAX_ENTITY_RADIUS, 4);
        NetherBiomes.init();
        VanillaSounds.init();
        MinecraftForge.EVENT_BUS.register(new AnchorRespawn());
        MinecraftForge.EVENT_BUS.register(new PiglinAnger());
        MinecraftForge.EVENT_BUS.register(new SoulSpeed());
        FMLCommonHandler.instance()
            .bus()
            .register(new StriderSpawner());
        MinecraftForge.EVENT_BUS.register(new NetherrackBonemeal());
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        NetherBiomes.checkIds();
    }

    @Override
    public void init(FMLInitializationEvent event) {
        NetherRecipes.init();
        GameRegistry.registerWorldGenerator(new NetherFeatures(), 0);
        OreDeposits.add(NetherFeatures::getDeposits);
        NetherStructures.init();
        NetherSpawns.describe();
        for (String chest : new String[] { "bastion_bridge", "bastion_hoglin_stable", "bastion_other",
            "bastion_treasure", "ruined_portal" }) VillageLootSources.add(chest, new ItemStack(Blocks.chest));
        LootSources.add(
            LootSource
                .of(
                    "retromcrenewed.piglin_bartering",
                    () -> new ItemStack(NetherBlocks.gildedBlackstone),
                    PiglinItems::barter)
                .price(() -> new ItemStack(Items.gold_ingot)));
        ChestLoot.add(ChestLoot.NETHER_FORTRESS, new ItemStack(Blocks.obsidian), 2, 4, 2 / 78.0D);
    }

    /** The particle soul_fire_flame; like the others only on the client. */
    public void showSoulFlame(World world, double x, double y, double z) {}

    /** The particle white_smoke, which rises. */
    public void showWhiteSmoke(World world, double x, double y, double z) {}

    /** The particle dripping_obsidian_tear. */
    public void showTear(World world, double x, double y, double z) {}

    /** The particle reverse_portal, which rises. */
    public void showReversePortal(World world, double x, double y, double z, double speed) {}

    /** Who looks at the screen, or null. */
    public Entity getViewer() {
        return null;
    }

    /** Where the needle of a compass without a target points, from 0 to 1. */
    public double getSpin() {
        return 0;
    }
}
