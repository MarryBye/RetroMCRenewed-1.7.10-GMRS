package com.marrybye.retromcrenewed.modules.terrain.world;

import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkProviderGenerate;

/** The world types of this mod: "TCRW" and its variant with large biomes. */
public final class RealisticWorldType extends WorldType {

    private static final float CLOUD_HEIGHT = 192.0F;

    public final boolean large;

    public RealisticWorldType(String name, boolean large) {
        super(name);
        this.large = large;
    }

    /** The vanilla type with the same biome size. */
    WorldType vanilla() {
        return large ? LARGE_BIOMES : DEFAULT;
    }

    @Override
    public WorldChunkManager getChunkManager(World world) {
        // Clients know neither the seed nor the settings and receive biomes with the chunks.
        if (!(world instanceof WorldServer)) {
            return super.getChunkManager(world);
        }
        RealisticChunkManager manager = RealisticChunkManager.create(world, this);
        if (world.provider.dimensionId == 0) {
            // The spawn area is generated before the load event.
            SnowLine.update(manager);
        }
        return manager;
    }

    @Override
    public IChunkProvider getChunkGenerator(World world, String generatorOptions) {
        boolean structures = world.getWorldInfo()
            .isMapFeaturesEnabled();
        WorldChunkManager manager = world.getWorldChunkManager();
        if (manager instanceof RealisticChunkManager && ((RealisticChunkManager) manager).terrain() != null) {
            return new RealisticChunkProvider(
                world,
                world.getSeed(),
                structures,
                ((RealisticChunkManager) manager).terrain());
        }
        return new ChunkProviderGenerate(world, world.getSeed(), structures);
    }

    /** The highest mountains would otherwise stand far above the clouds. This is the cloud height of 1.21. */
    @Override
    public float getCloudHeight() {
        return CLOUD_HEIGHT;
    }
}
