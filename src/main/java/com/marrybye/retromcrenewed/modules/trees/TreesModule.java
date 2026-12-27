package com.marrybye.retromcrenewed.modules.trees;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;
import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** Felling of whole trees, after the mod HT's TreeChop. */
public class TreesModule extends Module {

    private static final int TRACKING_RANGE = 160;

    public static Block choppedLog;

    public TreesModule() {
        super("trees");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        TreesConfig.FILE.load(event.getModConfigurationDirectory());
        choppedLog = new BlockChoppedLog();
        GameRegistry.registerBlock(choppedLog, null, "chopped_log");
        GameRegistry.registerTileEntity(TileEntityChoppedLog.class, "retromcrenewed:chopped_log");
        Blocks.fire.setFireInfo(choppedLog, 5, 5);
        ModEntityRegistry.register(EntityFallingTree.class, "falling_tree", TRACKING_RANGE, 20, false);
        MinecraftForge.EVENT_BUS.register(new PlacedLogs());
        DropCollector collector = new DropCollector();
        MinecraftForge.EVENT_BUS.register(collector);
        MinecraftForge.EVENT_BUS.register(new Chopping(collector));
    }
}
