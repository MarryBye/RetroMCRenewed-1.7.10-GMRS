package com.marrybye.retromcrenewed.modules.village.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.api.village.VillagerBiomeType;
import com.marrybye.retromcrenewed.api.village.VillagerProfession;
import com.marrybye.retromcrenewed.common.client.animation.BipedAnimations;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.modules.village.VillageConfig;
import com.marrybye.retromcrenewed.modules.village.VillageModule;
import com.marrybye.retromcrenewed.modules.village.client.gui.GuiRaidBarOverlay;
import com.marrybye.retromcrenewed.modules.village.client.render.ItemRenderCrossbow;
import com.marrybye.retromcrenewed.modules.village.client.render.TotemAnimation;
import com.marrybye.retromcrenewed.modules.village.client.render.illager.RenderEvokerFangs;
import com.marrybye.retromcrenewed.modules.village.client.render.illager.RenderIllager;
import com.marrybye.retromcrenewed.modules.village.client.render.illager.RenderRavager;
import com.marrybye.retromcrenewed.modules.village.client.render.illager.RenderVex;
import com.marrybye.retromcrenewed.modules.village.client.render.villager.RenderModernVillager;
import com.marrybye.retromcrenewed.modules.village.client.render.villager.RenderWanderingTrader;
import com.marrybye.retromcrenewed.modules.village.client.render.villager.RenderZombieVillager;
import com.marrybye.retromcrenewed.modules.village.container.ContainerVillager;
import com.marrybye.retromcrenewed.modules.village.entity.EntityEvoker;
import com.marrybye.retromcrenewed.modules.village.entity.EntityEvokerFangs;
import com.marrybye.retromcrenewed.modules.village.entity.EntityPillager;
import com.marrybye.retromcrenewed.modules.village.entity.EntityRavager;
import com.marrybye.retromcrenewed.modules.village.entity.EntityVex;
import com.marrybye.retromcrenewed.modules.village.entity.EntityVindicator;
import com.marrybye.retromcrenewed.modules.village.entity.EntityWanderingTrader;
import com.marrybye.retromcrenewed.modules.village.item.VillageItems;
import com.marrybye.retromcrenewed.modules.village.network.PacketSyncRaidBar;
import com.marrybye.retromcrenewed.modules.village.network.PacketSyncTradeState;
import com.marrybye.retromcrenewed.modules.village.network.PacketSyncVillagerData;
import com.marrybye.retromcrenewed.modules.village.network.PacketTotemUsed;
import com.marrybye.retromcrenewed.modules.village.trade.VillagerDataIEEP;
import com.marrybye.retromcrenewed.modules.village.trade.VillagerTradeManager;
import com.marrybye.retromcrenewed.modules.village.trade.ZombieVillagers;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class VillageClientModule extends VillageModule {

    private final TotemAnimation totemAnimation = new TotemAnimation();

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        BipedAnimations.register(BipedAnimations.Order.HOLD_ITEM, new CrossbowAnimation());
        MbUiRegistry.register(OptionGroup.MOBS, new VillageConfigProvider());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        MinecraftForge.EVENT_BUS.register(new ClientGuiEventHandler());
        MinecraftForge.EVENT_BUS.register(new GuiRaidBarOverlay());
        MinecraftForge.EVENT_BUS.register(this.totemAnimation);
        FMLCommonHandler.instance()
            .bus()
            .register(this.totemAnimation);

        RenderingRegistry.registerEntityRenderingHandler(EntityPillager.class, new RenderIllager("pillager"));
        RenderingRegistry.registerEntityRenderingHandler(EntityVindicator.class, new RenderIllager("vindicator"));
        RenderingRegistry.registerEntityRenderingHandler(EntityEvoker.class, new RenderIllager("evoker"));
        RenderingRegistry.registerEntityRenderingHandler(EntityVex.class, new RenderVex());
        RenderingRegistry.registerEntityRenderingHandler(EntityRavager.class, new RenderRavager());
        RenderingRegistry.registerEntityRenderingHandler(EntityEvokerFangs.class, new RenderEvokerFangs());
        RenderingRegistry.registerEntityRenderingHandler(EntityWanderingTrader.class, new RenderWanderingTrader());

        ItemRenderCrossbow crossbowRenderer = new ItemRenderCrossbow();
        MinecraftForgeClient.registerItemRenderer(VillageItems.getCrossbow(), crossbowRenderer);
        FMLCommonHandler.instance()
            .bus()
            .register(crossbowRenderer);
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);
        if (!VillageConfig.enableModernVillagerSkins) return;
        Render previous = RenderManager.instance.getEntityClassRenderObject(EntityVillager.class);
        if (!(previous instanceof RenderModernVillager)) {
            RenderingRegistry.registerEntityRenderingHandler(EntityVillager.class, new RenderModernVillager(previous));
        }
        RenderingRegistry.registerEntityRenderingHandler(
            EntityZombie.class,
            new RenderZombieVillager(RenderManager.instance.getEntityClassRenderObject(EntityZombie.class)));
    }

    @Override
    public void handleTotemUsed(PacketTotemUsed message) {
        World world = Minecraft.getMinecraft().theWorld;
        Entity entity = world != null ? world.getEntityByID(message.getEntityId()) : null;
        if (entity != null && message.getTotem() != null) this.totemAnimation.start(entity, message.getTotem());
    }

    @Override
    public void handleSyncTradeState(PacketSyncTradeState message) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (message != null && player != null && player.openContainer instanceof ContainerVillager container) {
            container.applySyncState(message, player);
        }
    }

    @Override
    public void handleSyncRaidBar(PacketSyncRaidBar message) {
        ClientRaidState.update(message);
    }

    @Override
    public void handleSyncVillagerData(PacketSyncVillagerData message) {
        World world = Minecraft.getMinecraft().theWorld;
        if (message == null || world == null) return;
        VillagerProfession profession = VillagerProfession.fromName(message.getProfession());
        VillagerBiomeType[] biomes = VillagerBiomeType.values();
        int index = message.getBiomeOrdinal();
        VillagerBiomeType biome = index >= 0 && index < biomes.length ? biomes[index] : VillagerBiomeType.PLAINS;
        Entity entity = world.getEntityByID(message.getEntityId());
        if (entity instanceof EntityZombie zombie) {
            ZombieVillagers.set(zombie, profession, message.getLevel(), biome);
            return;
        }
        if (!(entity instanceof EntityVillager villager)) return;
        VillagerDataIEEP data = VillagerTradeManager.getData(villager);
        data.applyClientSync(
            profession,
            message.getLevel(),
            data.getXp(),
            biome,
            message.isManaged(),
            message.hasJobSite());
        if (villager.getProfession() != profession.getVanillaProfession()) {
            villager.setProfession(profession.getVanillaProfession());
        }
    }
}
