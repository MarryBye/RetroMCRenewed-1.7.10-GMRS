package com.marrybye.retromcrenewed.core;

import java.util.List;

import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.bridges.IBridge;
import com.marrybye.retromcrenewed.bridges.client.EmiSnowBridge;
import com.marrybye.retromcrenewed.bridges.client.EndNetherClientBridge;
import com.marrybye.retromcrenewed.bridges.client.TexturesMenuBridge;
import com.marrybye.retromcrenewed.bridges.mods.client.ClientModBridges;
import com.marrybye.retromcrenewed.common.client.model.PlacedModels;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSprites;
import com.marrybye.retromcrenewed.common.client.shape.ShapeClient;
import com.marrybye.retromcrenewed.modules.accessories.client.AccessoriesClientModule;
import com.marrybye.retromcrenewed.modules.animals.client.AnimalsClientModule;
import com.marrybye.retromcrenewed.modules.armorstand.client.ArmorStandClientModule;
import com.marrybye.retromcrenewed.modules.banners.client.BannersClientModule;
import com.marrybye.retromcrenewed.modules.boats.client.BoatsClientModule;
import com.marrybye.retromcrenewed.modules.building.client.BuildingClientModule;
import com.marrybye.retromcrenewed.modules.camps.client.CampsClientModule;
import com.marrybye.retromcrenewed.modules.carry.client.CarryClientModule;
import com.marrybye.retromcrenewed.modules.caves.client.CavesClientModule;
import com.marrybye.retromcrenewed.modules.chests.client.ChestsClientModule;
import com.marrybye.retromcrenewed.modules.combat.client.CombatClientModule;
import com.marrybye.retromcrenewed.modules.commands.client.CommandsClientModule;
import com.marrybye.retromcrenewed.modules.copper.client.CopperClientModule;
import com.marrybye.retromcrenewed.modules.cursor.client.CursorClientModule;
import com.marrybye.retromcrenewed.modules.depths.client.DepthsClientModule;
import com.marrybye.retromcrenewed.modules.emi.client.EmiClientModule;
import com.marrybye.retromcrenewed.modules.emisupport.client.EmiSupportClientModule;
import com.marrybye.retromcrenewed.modules.end.client.EndClientModule;
import com.marrybye.retromcrenewed.modules.foliage.client.FoliageClientModule;
import com.marrybye.retromcrenewed.modules.hud.client.HudClientModule;
import com.marrybye.retromcrenewed.modules.inventory.client.InventoryClientModule;
import com.marrybye.retromcrenewed.modules.materials.client.MaterialsClientModule;
import com.marrybye.retromcrenewed.modules.menu.client.MenuClientModule;
import com.marrybye.retromcrenewed.modules.mobs.client.MobsClientModule;
import com.marrybye.retromcrenewed.modules.movement.client.MovementClientModule;
import com.marrybye.retromcrenewed.modules.music.client.MusicClientModule;
import com.marrybye.retromcrenewed.modules.nature.client.NatureClientModule;
import com.marrybye.retromcrenewed.modules.neiplugins.client.NeiPluginsClientModule;
import com.marrybye.retromcrenewed.modules.nether.client.NetherClientModule;
import com.marrybye.retromcrenewed.modules.ocean.client.OceanClientModule;
import com.marrybye.retromcrenewed.modules.offhand.client.OffhandClientModule;
import com.marrybye.retromcrenewed.modules.ores.client.OresClientModule;
import com.marrybye.retromcrenewed.modules.pale.client.PaleClientModule;
import com.marrybye.retromcrenewed.modules.potions.client.PotionsClientModule;
import com.marrybye.retromcrenewed.modules.redstone.client.RedstoneClientModule;
import com.marrybye.retromcrenewed.modules.signs.client.SignsClientModule;
import com.marrybye.retromcrenewed.modules.skins.client.SkinsClientModule;
import com.marrybye.retromcrenewed.modules.spears.client.SpearsClientModule;
import com.marrybye.retromcrenewed.modules.storage.client.StorageClientModule;
import com.marrybye.retromcrenewed.modules.survey.client.SurveyClientModule;
import com.marrybye.retromcrenewed.modules.terrain.client.TerrainClientModule;
import com.marrybye.retromcrenewed.modules.text.client.TextClientModule;
import com.marrybye.retromcrenewed.modules.textures.client.TexturesClientModule;
import com.marrybye.retromcrenewed.modules.tooltips.client.TooltipsClientModule;
import com.marrybye.retromcrenewed.modules.trees.client.TreesClientModule;
import com.marrybye.retromcrenewed.modules.trims.client.TrimsClientModule;
import com.marrybye.retromcrenewed.modules.tweaks.client.TweaksClientModule;
import com.marrybye.retromcrenewed.modules.variants.client.VariantsClientModule;
import com.marrybye.retromcrenewed.modules.village.client.VillageClientModule;
import com.marrybye.retromcrenewed.modules.waterlogging.client.WaterloggingClientModule;
import com.marrybye.retromcrenewed.modules.weather.client.WeatherClientModule;
import com.marrybye.retromcrenewed.modules.wetlands.client.WetlandsClientModule;
import com.marrybye.retromcrenewed.modules.workstations.client.WorkstationsClientModule;

/** The client classes of the modules. */
public class ClientModuleManager extends ModuleManager {

    @Override
    public void create() {
        PlacedModels.init();
        ShapeClient.init();
        MinecraftForge.EVENT_BUS.register(new ParticleSprites());
        super.create();
        // These have nothing to do on a server.
        add(new TextClientModule());
        add(new CursorClientModule());
        add(new TooltipsClientModule());
        add(new MenuClientModule());
        add(new HudClientModule());
        add(new MusicClientModule());
        add(new TexturesClientModule());
        add(new EmiSupportClientModule());
        add(new NeiPluginsClientModule());
    }

    @Override
    protected void addBridges(List<IBridge> bridges) {
        super.addBridges(bridges);
        bridges.add(new TexturesMenuBridge());
        bridges.add(new EmiSnowBridge());
        ClientModBridges.add(bridges);
    }

    @Override
    protected IBridge endAndNether() {
        return new EndNetherClientBridge();
    }

    @Override
    protected Module emi() {
        return new EmiClientModule();
    }

    @Override
    protected Module offhand() {
        return new OffhandClientModule();
    }

    @Override
    protected Module carry() {
        return new CarryClientModule();
    }

    @Override
    protected Module movement() {
        return new MovementClientModule();
    }

    @Override
    protected Module waterlogging() {
        return new WaterloggingClientModule();
    }

    @Override
    protected Module ocean() {
        return new OceanClientModule();
    }

    @Override
    protected Module wetlands() {
        return new WetlandsClientModule();
    }

    @Override
    protected Module caves() {
        return new CavesClientModule();
    }

    @Override
    protected Module mobs() {
        return new MobsClientModule();
    }

    @Override
    protected Module materials() {
        return new MaterialsClientModule();
    }

    @Override
    protected Module spears() {
        return new SpearsClientModule();
    }

    @Override
    protected Module trims() {
        return new TrimsClientModule();
    }

    @Override
    protected Module banners() {
        return new BannersClientModule();
    }

    @Override
    protected Module building() {
        return new BuildingClientModule();
    }

    @Override
    protected Module workstations() {
        return new WorkstationsClientModule();
    }

    @Override
    protected Module trees() {
        return new TreesClientModule();
    }

    @Override
    protected Module combat() {
        return new CombatClientModule();
    }

    @Override
    protected Module village() {
        return new VillageClientModule();
    }

    @Override
    protected Module foliage() {
        return new FoliageClientModule();
    }

    @Override
    protected Module weather() {
        return new WeatherClientModule();
    }

    @Override
    protected Module skins() {
        return new SkinsClientModule();
    }

    @Override
    protected Module ores() {
        return new OresClientModule();
    }

    @Override
    protected Module commands() {
        return new CommandsClientModule();
    }

    @Override
    protected Module tweaks() {
        return new TweaksClientModule();
    }

    @Override
    protected Module armorstand() {
        return new ArmorStandClientModule();
    }

    @Override
    protected Module potions() {
        return new PotionsClientModule();
    }

    @Override
    protected Module boats() {
        return new BoatsClientModule();
    }

    @Override
    protected Module nether() {
        return new NetherClientModule();
    }

    @Override
    protected Module end() {
        return new EndClientModule();
    }

    @Override
    protected Module animals() {
        return new AnimalsClientModule();
    }

    @Override
    protected Module storage() {
        return new StorageClientModule();
    }

    @Override
    protected Module redstone() {
        return new RedstoneClientModule();
    }

    @Override
    protected Module inventory() {
        return new InventoryClientModule();
    }

    @Override
    protected Module chests() {
        return new ChestsClientModule();
    }

    @Override
    protected Module copper() {
        return new CopperClientModule();
    }

    @Override
    protected Module accessories() {
        return new AccessoriesClientModule();
    }

    @Override
    protected Module signs() {
        return new SignsClientModule();
    }

    @Override
    protected Module variants() {
        return new VariantsClientModule();
    }

    @Override
    protected Module depths() {
        return new DepthsClientModule();
    }

    @Override
    protected Module camps() {
        return new CampsClientModule();
    }

    @Override
    protected Module survey() {
        return new SurveyClientModule();
    }

    @Override
    protected Module terrain() {
        return new TerrainClientModule();
    }

    @Override
    protected Module nature() {
        return new NatureClientModule();
    }

    @Override
    protected Module pale() {
        return new PaleClientModule();
    }
}
