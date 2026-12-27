package com.marrybye.retromcrenewed.modules.boats;

import net.minecraft.block.BlockDispenser;
import net.minecraft.entity.Entity;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.entity.EntitySeat;
import com.marrybye.retromcrenewed.common.registry.BoatWoods;
import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.boats.entity.EntityChestBoat;
import com.marrybye.retromcrenewed.modules.boats.entity.EntityModernBoat;
import com.marrybye.retromcrenewed.modules.boats.network.BoatsNetwork;
import com.marrybye.retromcrenewed.modules.boats.network.CorrectBoat;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** Boats and rafts of 26.4, also with a chest. */
public class BoatsModule extends Module {

    private static final int FUEL_TICKS = 1200;

    private static BoatsModule instance;
    static ItemModernBoat boats;

    public BoatsModule() {
        super("boats");
        instance = this;
    }

    public static BoatsModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        BoatsConfig.FILE.load(event.getModConfigurationDirectory());
        BoatsNetwork.register();
        boats = new ItemModernBoat();
        BoatWoods.init((wood, hasChest) -> boats.add(wood, hasChest));
        ModEntityRegistry.register(EntityModernBoat.class, "boat", 160, 3, false);
        ModEntityRegistry.register(EntityChestBoat.class, "chest_boat", 160, 3, false);
        ModEntityRegistry.register(EntitySeat.class, "boat_seat", 160, 3, false);
        OldBoats old = new OldBoats();
        MinecraftForge.EVENT_BUS.register(old);
        FMLCommonHandler.instance()
            .bus()
            .register(old);
        if (BoatsConfig.replaceOldBoats) {
            Items.boat.setUnlocalizedName("retromcrenewed.oak_boat");
            BlockDispenser.dispenseBehaviorRegistry.putObject(Items.boat, new DispenseBoat());
        }
    }

    @Override
    public void init(FMLInitializationEvent event) {
        BoatWoods.addRecipes();
        GameRegistry.registerFuelHandler(fuel -> isBoat(fuel.getItem()) ? FUEL_TICKS : 0);
    }

    private static boolean isBoat(Item item) {
        return item == Items.boat || item instanceof ItemModernBoat;
    }

    /** Only on the client: whether it is the player of this game, who moves the boat they sit in. */
    public boolean isLocalPlayer(Entity entity) {
        return false;
    }

    /** Only on the client: the server put the boat of the player back. */
    public void onCorrection(CorrectBoat message) {}
}
