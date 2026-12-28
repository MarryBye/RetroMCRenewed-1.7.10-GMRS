package com.marrybye.retromcrenewed.modules.end;

import net.minecraft.entity.EntityList;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.api.info.MobSpawn;
import com.marrybye.retromcrenewed.api.info.MobSpawns;
import com.marrybye.retromcrenewed.common.block.BeeFlowers;
import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;
import com.marrybye.retromcrenewed.common.registry.ModGuis;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.mixins.early.end.EntityListAccessor;
import com.marrybye.retromcrenewed.modules.end.dragon.DragonFight;
import com.marrybye.retromcrenewed.modules.end.dragon.EntityDragonFireball;
import com.marrybye.retromcrenewed.modules.end.dragon.EntityModernDragon;
import com.marrybye.retromcrenewed.modules.end.entity.EntityEndermite;
import com.marrybye.retromcrenewed.modules.end.entity.EntityShulker;
import com.marrybye.retromcrenewed.modules.end.entity.EntityShulkerBullet;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityShulkerBox;
import com.marrybye.retromcrenewed.modules.end.world.EndBiomes;
import com.marrybye.retromcrenewed.modules.end.world.EndCities;
import com.marrybye.retromcrenewed.modules.end.world.EndFeatures;
import com.marrybye.retromcrenewed.modules.movement.Gliding;
import com.marrybye.retromcrenewed.modules.potions.ModernEffects;
import com.marrybye.retromcrenewed.modules.village.world.VillageLootSources;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** The End as it became with 1.9. */
public class EndModule extends Module {

    private static EndModule instance;

    public EndModule() {
        super("end");
        instance = this;
    }

    public static EndModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        EndConfig.FILE.load(event.getModConfigurationDirectory());
        EndBlocks.init();
        EndBiomes.init();
        ModEntityRegistry.register(EntityDragonFireball.class, "dragon_fireball", 64, 10, true);
        ModEntityRegistry.registerMob(EntityEndermite.class, "endermite");
        ModEntityRegistry.register(EntityShulker.class, "shulker", 160, 3, false);
        ModEntityRegistry.register(EntityShulkerBullet.class, "shulker_bullet", 128, 3, true);
        ModGuis.register(EndGuis.SHULKER_BOX, EndGuis.SHULKER_BOX, new EndGuis());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        EndRecipes.init();
        EndCities.init();
        MobSpawns.add(
            MobSpawn.of(EntityShulker.class)
                .dimension(1)
                .place("spawn.retromcrenewed.end_city"));
        MobSpawns.add(
            MobSpawn.of(EntityEndermite.class)
                .place("spawn.retromcrenewed.ender_pearl"));
        VillageLootSources.add("end_city_treasure", new ItemStack(Blocks.chest));
        BeeFlowers.add(EndBlocks.chorusFlower);
        Rockets.init();
        Gliding.setEffects(ModernEffects.levitation, ModernEffects.slowFalling);
        MinecraftForge.EVENT_BUS.register(new MobHeads());
        GameRegistry.registerWorldGenerator(new EndFeatures(), 0);
        FMLCommonHandler.instance()
            .bus()
            .register(this);
        if (EndConfig.modernDragonFight) replaceDragon();
    }

    /** The new dragon has the name and the number of the old one, which stays known for mods that create it. */
    private static void replaceDragon() {
        String name = EntityList.classToStringMapping.get(EntityDragon.class);
        Integer id = EntityListAccessor.end$getIds()
            .get(EntityDragon.class);
        EntityList.stringToClassMapping.put(name, EntityModernDragon.class);
        EntityList.classToStringMapping.put(EntityModernDragon.class, name);
        EntityList.IDtoClassMapping.put(id, EntityModernDragon.class);
        EntityListAccessor.end$getIds()
            .put(EntityModernDragon.class, id);
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        DragonFight fight = DragonFight.get(event.world);
        if (fight != null) fight.tick();
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        EndBiomes.checkIds();
    }

    /** Only on the client. */
    protected Object createShulkerBoxScreen(InventoryPlayer player, TileEntityShulkerBox box) {
        return null;
    }

    /** The particle end_rod; only on the client. */
    public void showEndRod(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {}
}
