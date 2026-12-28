package com.marrybye.retromcrenewed.modules.pale;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.api.info.MobSpawn;
import com.marrybye.retromcrenewed.api.info.MobSpawns;
import com.marrybye.retromcrenewed.api.info.Multiblock;
import com.marrybye.retromcrenewed.api.info.Multiblocks;
import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;
import com.marrybye.retromcrenewed.common.world.WorldFeatures;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.pale.entity.EntityCreaking;
import com.marrybye.retromcrenewed.modules.pale.network.PaleNetwork;
import com.marrybye.retromcrenewed.modules.pale.world.PaleBiomes;
import com.marrybye.retromcrenewed.modules.pale.world.PalePlants;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** The pale garden: pale oaks, moss and eyeblossoms, resin, and the creaking with its heart. */
public class PaleModule extends Module {

    /** Colours of the particle trail. */
    public static final int ORANGE = 0xFC7812;
    public static final int GRAY = 0x5F5F5F;

    private static final int SAPLING_FUEL = 100;
    private static final int DAY = 24000;
    private static final int NIGHT_FROM = 12600;
    private static final int NIGHT_TO = 23401;

    private static PaleModule instance;

    public PaleModule() {
        super("pale");
        instance = this;
    }

    public static PaleModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        PaleConfig.FILE.load(event.getModConfigurationDirectory());
        PaleBlocks.init();
        PaleBiomes.init();
        ModEntityRegistry.registerMob(EntityCreaking.class, "creaking");
        PaleNetwork.init();
    }

    @Override
    public void init(FMLInitializationEvent event) {
        PaleRecipes.init();
        MobSpawns.add(
            MobSpawn.of(EntityCreaking.class)
                .place("spawn.retromcrenewed.creaking_heart"));
        Multiblocks.add(
            Multiblock.of("retromcrenewed.creaking_heart", new ItemStack(PaleBlocks.creakingHeart))
                .note("multiblock.retromcrenewed.creaking_heart.note")
                .where('L', PaleBlocks.log, 0)
                .where('H', PaleBlocks.creakingHeart, 0)
                .layer("L")
                .layer("H")
                .layer("L"));
        Item sapling = Item.getItemFromBlock(PaleBlocks.sapling);
        GameRegistry.registerFuelHandler(fuel -> fuel.getItem() == sapling ? SAPLING_FUEL : 0);
        WorldFeatures.add(WorldFeatures.Stage.SURFACE, PalePlants::generate);
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        PaleBiomes.checkId();
    }

    /** The attributes creaking_active and eyeblossom_open: only the overworld has nights. */
    public static boolean isNight(World world) {
        long time = world.getWorldTime() % DAY;
        return world.provider.isSurfaceWorld() && time >= NIGHT_FROM && time < NIGHT_TO;
    }

    /** The particle trail; only on the client. */
    public void showTrail(double x, double y, double z, double toX, double toY, double toZ, int color, int ticks) {}
}
