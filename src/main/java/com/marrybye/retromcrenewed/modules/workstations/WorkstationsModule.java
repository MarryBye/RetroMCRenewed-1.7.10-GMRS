package com.marrybye.retromcrenewed.modules.workstations;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.registry.ModGuis;
import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.workstations.block.TileEntityMachineFurnace;
import com.marrybye.retromcrenewed.modules.workstations.network.PacketGlow;
import com.marrybye.retromcrenewed.modules.workstations.network.WorkstationsNetwork;
import com.marrybye.retromcrenewed.modules.workstations.recipe.CuttingRecipes;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** The job site blocks of villagers and their screens. */
public class WorkstationsModule extends Module {

    public static final ModuleLogger LOG = new ModuleLogger("workstations", () -> WorkstationsConfig.debugLogging);

    private static WorkstationsModule instance;

    public WorkstationsModule() {
        super("workstations");
        instance = this;
    }

    public static WorkstationsModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        WorkstationsConfig.FILE.load(event.getModConfigurationDirectory());
        WorkstationsNetwork.register();
        WorkstationBlocks.init();
        WorkstationGuis guis = new WorkstationGuis();
        ModGuis.register(WorkstationGuis.GUI_GRINDSTONE, WorkstationGuis.GUI_SMITHING_TABLE, guis);
        ModGuis.register(WorkstationGuis.GUI_FLETCHING_TABLE, WorkstationGuis.GUI_ENCHANTING_TABLE, guis);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        CuttingRecipes.init();
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        TileEntityMachineFurnace.initRecipeCache();
    }

    /** Client only: outlines entities, which a rung bell does with raiders. */
    public void handleGlow(PacketGlow message) {}

    /** Client only, null on a dedicated server. */
    public Object createClientGui(int id, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }
}
