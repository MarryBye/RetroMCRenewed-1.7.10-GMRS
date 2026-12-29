package com.marrybye.retromcrenewed.core;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.bridges.AnimalsBuildingBridge;
import com.marrybye.retromcrenewed.bridges.DepthsOresBridge;
import com.marrybye.retromcrenewed.bridges.EndNetherBridge;
import com.marrybye.retromcrenewed.bridges.IBridge;
import com.marrybye.retromcrenewed.bridges.SatchelStationsBridge;
import com.marrybye.retromcrenewed.bridges.TrimsOceanBridge;
import com.marrybye.retromcrenewed.bridges.mods.ModBridges;
import com.marrybye.retromcrenewed.common.shape.ShapeBlocks;
import com.marrybye.retromcrenewed.modules.accessories.AccessoriesModule;
import com.marrybye.retromcrenewed.modules.animals.AnimalsModule;
import com.marrybye.retromcrenewed.modules.armorstand.ArmorStandModule;
import com.marrybye.retromcrenewed.modules.banners.BannersModule;
import com.marrybye.retromcrenewed.modules.boats.BoatsModule;
import com.marrybye.retromcrenewed.modules.building.BuildingModule;
import com.marrybye.retromcrenewed.modules.camps.CampsModule;
import com.marrybye.retromcrenewed.modules.carry.CarryModule;
import com.marrybye.retromcrenewed.modules.cauldron.CauldronModule;
import com.marrybye.retromcrenewed.modules.caves.CavesModule;
import com.marrybye.retromcrenewed.modules.chests.ChestsModule;
import com.marrybye.retromcrenewed.modules.combat.CombatModule;
import com.marrybye.retromcrenewed.modules.commands.CommandsModule;
import com.marrybye.retromcrenewed.modules.copper.CopperModule;
import com.marrybye.retromcrenewed.modules.depths.DepthsModule;
import com.marrybye.retromcrenewed.modules.discs.DiscsModule;
import com.marrybye.retromcrenewed.modules.emi.EmiModule;
import com.marrybye.retromcrenewed.modules.end.EndModule;
import com.marrybye.retromcrenewed.modules.foliage.FoliageModule;
import com.marrybye.retromcrenewed.modules.inventory.InventoryModule;
import com.marrybye.retromcrenewed.modules.materials.MaterialsModule;
import com.marrybye.retromcrenewed.modules.mobs.MobsModule;
import com.marrybye.retromcrenewed.modules.movement.MovementModule;
import com.marrybye.retromcrenewed.modules.nature.NatureModule;
import com.marrybye.retromcrenewed.modules.nether.NetherModule;
import com.marrybye.retromcrenewed.modules.ocean.OceanModule;
import com.marrybye.retromcrenewed.modules.offhand.OffhandModule;
import com.marrybye.retromcrenewed.modules.ores.OresModule;
import com.marrybye.retromcrenewed.modules.pale.PaleModule;
import com.marrybye.retromcrenewed.modules.potions.PotionsModule;
import com.marrybye.retromcrenewed.modules.redstone.RedstoneModule;
import com.marrybye.retromcrenewed.modules.signs.SignsModule;
import com.marrybye.retromcrenewed.modules.skins.SkinsModule;
import com.marrybye.retromcrenewed.modules.spears.SpearsModule;
import com.marrybye.retromcrenewed.modules.storage.StorageModule;
import com.marrybye.retromcrenewed.modules.survey.SurveyModule;
import com.marrybye.retromcrenewed.modules.terrain.TerrainModule;
import com.marrybye.retromcrenewed.modules.trees.TreesModule;
import com.marrybye.retromcrenewed.modules.trims.TrimsModule;
import com.marrybye.retromcrenewed.modules.tweaks.TweaksModule;
import com.marrybye.retromcrenewed.modules.variants.VariantsModule;
import com.marrybye.retromcrenewed.modules.village.VillageModule;
import com.marrybye.retromcrenewed.modules.waterlogging.WaterloggingModule;
import com.marrybye.retromcrenewed.modules.weather.WeatherModule;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandsModule;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationsModule;

/** Creates the modules and keeps their order. This class is used on a dedicated server. */
public class ModuleManager {

    private final List<Module> modules = new ArrayList<>();
    private final List<IBridge> bridges = new ArrayList<>();

    /** A module comes after the ones whose content it uses. */
    public void create() {
        ShapeBlocks.register();
        MinecraftForge.EVENT_BUS.register(new WorldIds.Loader());
        add(offhand());
        add(carry());
        add(waterlogging());
        add(boats());
        add(movement());
        add(potions());
        add(ocean());
        add(wetlands());
        add(caves());
        add(mobs());
        add(banners());
        add(discs());
        add(armorstand());
        add(workstations());
        add(materials());
        add(building());
        add(animals());
        add(tweaks());
        add(trees());
        add(redstone());
        add(copper());
        add(combat());
        add(spears());
        add(village());
        add(nether());
        add(nature());
        add(pale());
        add(storage());
        add(accessories());
        add(end());
        add(foliage());
        add(weather());
        add(cauldron());
        add(inventory());
        add(skins());
        add(ores());
        add(depths());
        add(variants());
        add(signs());
        add(commands());
        add(trims());
        add(chests());
        add(camps());
        add(terrain());
        add(survey());
        add(emi());
    }

    protected final void add(Module module) {
        this.modules.add(module);
    }

    /** What connects modules that do not know each other. */
    protected void addBridges(List<IBridge> bridges) {
        bridges.add(new AnimalsBuildingBridge());
        bridges.add(new DepthsOresBridge());
        bridges.add(endAndNether());
        bridges.add(new SatchelStationsBridge());
        bridges.add(new TrimsOceanBridge());
        ModBridges.add(bridges);
    }

    protected IBridge endAndNether() {
        return new EndNetherBridge();
    }

    /** After all modules have registered their content. */
    public final void connect() {
        addBridges(this.bridges);
        this.bridges.forEach(IBridge::connect);
    }

    public final void forEachBridge(Consumer<IBridge> action) {
        this.bridges.forEach(action);
    }

    public final void forEach(Consumer<Module> action) {
        this.modules.forEach(action);
    }

    protected Module survey() {
        return new SurveyModule();
    }

    protected Module emi() {
        return new EmiModule();
    }

    protected Module offhand() {
        return new OffhandModule();
    }

    protected Module carry() {
        return new CarryModule();
    }

    protected Module signs() {
        return new SignsModule();
    }

    protected Module variants() {
        return new VariantsModule();
    }

    protected Module depths() {
        return new DepthsModule();
    }

    protected Module movement() {
        return new MovementModule();
    }

    protected Module waterlogging() {
        return new WaterloggingModule();
    }

    protected Module ocean() {
        return new OceanModule();
    }

    protected Module wetlands() {
        return new WetlandsModule();
    }

    protected Module caves() {
        return new CavesModule();
    }

    protected Module mobs() {
        return new MobsModule();
    }

    protected Module materials() {
        return new MaterialsModule();
    }

    protected Module banners() {
        return new BannersModule();
    }

    protected Module building() {
        return new BuildingModule();
    }

    protected Module workstations() {
        return new WorkstationsModule();
    }

    protected Module trees() {
        return new TreesModule();
    }

    protected Module combat() {
        return new CombatModule();
    }

    protected Module spears() {
        return new SpearsModule();
    }

    protected Module trims() {
        return new TrimsModule();
    }

    protected Module village() {
        return new VillageModule();
    }

    protected Module foliage() {
        return new FoliageModule();
    }

    protected Module weather() {
        return new WeatherModule();
    }

    protected Module skins() {
        return new SkinsModule();
    }

    protected Module ores() {
        return new OresModule();
    }

    protected Module tweaks() {
        return new TweaksModule();
    }

    protected Module commands() {
        return new CommandsModule();
    }

    protected Module armorstand() {
        return new ArmorStandModule();
    }

    protected Module potions() {
        return new PotionsModule();
    }

    protected Module boats() {
        return new BoatsModule();
    }

    protected Module discs() {
        return new DiscsModule();
    }

    protected Module nether() {
        return new NetherModule();
    }

    protected Module end() {
        return new EndModule();
    }

    protected Module animals() {
        return new AnimalsModule();
    }

    protected Module storage() {
        return new StorageModule();
    }

    protected Module redstone() {
        return new RedstoneModule();
    }

    protected Module cauldron() {
        return new CauldronModule();
    }

    protected Module inventory() {
        return new InventoryModule();
    }

    protected Module chests() {
        return new ChestsModule();
    }

    protected Module copper() {
        return new CopperModule();
    }

    protected Module accessories() {
        return new AccessoriesModule();
    }

    protected Module camps() {
        return new CampsModule();
    }

    protected Module terrain() {
        return new TerrainModule();
    }

    protected Module nature() {
        return new NatureModule();
    }

    protected Module pale() {
        return new PaleModule();
    }
}
