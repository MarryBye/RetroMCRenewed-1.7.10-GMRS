package com.marrybye.retromcrenewed.modules.nature;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.api.info.OreDeposits;
import com.marrybye.retromcrenewed.common.world.WorldFeatures;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.nature.world.AmethystGeode;
import com.marrybye.retromcrenewed.modules.nature.world.NatureBiomes;
import com.marrybye.retromcrenewed.modules.nature.world.NaturePlants;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** Amethyst, bamboo, cherry trees, the plants and the falling leaves of 26.4, and the blocks light and barrier. */
public class NatureModule extends Module {

    private static final int DRY_FOLIAGE = 0xA17448;

    private static NatureModule instance;

    public NatureModule() {
        super("nature");
        instance = this;
    }

    public static NatureModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        NatureConfig.FILE.load(event.getModConfigurationDirectory());
        NatureItems.init();
        NatureBlocks.init();
        NatureBiomes.init();
        MinecraftForge.EVENT_BUS.register(new NatureEvents());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        NatureRecipes.init();
        OreDeposits.add(AmethystGeode::getDeposits);
        GameRegistry.registerFuelHandler(fuel -> NatureRecipes.getBurnTime(fuel.getItem()));
        WorldFeatures.add(WorldFeatures.Stage.UNDERGROUND, AmethystGeode::generate);
        WorldFeatures.add(WorldFeatures.Stage.SURFACE, NaturePlants::generate);
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        NatureBiomes.checkIds();
    }

    /** Whether the player of this client holds the block and may change the world freely. */
    public boolean holds(Block block) {
        return false;
    }

    /** Whether an entity wants to go down. The client knows the key of its player, who may crouch for other reasons. */
    public boolean isDescending(Entity entity) {
        return entity.isSneaking();
    }

    /** Whether the player of this client holds the block. */
    public boolean isHolding(Block block) {
        return false;
    }

    public int getDryFoliageColor(IBlockAccess world, int x, int z) {
        return DRY_FOLIAGE;
    }

    /** The particle block_marker; only on the client, like the others. */
    public void showMarker(World world, int x, int y, int z, Block block) {}

    public void showSmallFlame(World world, double x, double y, double z) {}

    public void showFirefly(World world, double x, double y, double z) {}

    /** What falls from leaves. */
    public void showLeaf(World world, int x, int y, int z, Block leaves) {}
}
