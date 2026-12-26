package com.marrybye.retromcrenewed.modules.terrain.world;

import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraftforge.event.world.WorldEvent;

import com.marrybye.retromcrenewed.modules.terrain.TerrainConfig;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** How far the height where the air gets colder is raised in the current game. Zero in worlds of other types. */
public final class SnowLine {

    private static volatile int offset;
    private static volatile boolean active;

    public static int offset() {
        return offset;
    }

    /** Whether the current game uses the climate changes of Tectonic. */
    public static boolean isActive() {
        return active;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onWorldLoad(WorldEvent.Load event) {
        World world = event.world;
        if (world.provider.dimensionId != 0) {
            return;
        }
        if (world instanceof WorldServer) {
            update(world.getWorldChunkManager());
        } else if (FMLCommonHandler.instance()
            .getMinecraftServerInstance() == null) {
                // On a remote server only the world type is known, so the local config stands in for its settings.
                set(
                    world.getWorldInfo()
                        .getTerrainType() instanceof RealisticWorldType && TerrainConfig.tectonicEnabled,
                    TerrainConfig.snowStartOffset);
            }
    }

    static void update(WorldChunkManager manager) {
        WorldOptions options = manager instanceof RealisticChunkManager ? ((RealisticChunkManager) manager).options()
            : null;
        set(options != null && options.tectonicEnabled, options == null ? 0 : options.snowStartOffset);
    }

    private static void set(boolean enabled, int height) {
        active = enabled;
        offset = enabled ? height : 0;
    }
}
