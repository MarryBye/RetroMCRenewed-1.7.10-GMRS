package com.marrybye.retromcrenewed.modules.ocean.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.item.Item;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.client.animation.BipedAnimations;
import com.marrybye.retromcrenewed.common.client.model.PlacedModels;
import com.marrybye.retromcrenewed.common.compat.OptifineHelper;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.ocean.OceanBlocks;
import com.marrybye.retromcrenewed.modules.ocean.OceanConfig;
import com.marrybye.retromcrenewed.modules.ocean.OceanItems;
import com.marrybye.retromcrenewed.modules.ocean.OceanModule;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockBubbleColumn;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockTurtleEgg;
import com.marrybye.retromcrenewed.modules.ocean.block.OceanRenderTypes;
import com.marrybye.retromcrenewed.modules.ocean.block.TileEntityConduit;
import com.marrybye.retromcrenewed.modules.ocean.client.render.RenderAquaFish;
import com.marrybye.retromcrenewed.modules.ocean.client.render.RenderBubbleColumn;
import com.marrybye.retromcrenewed.modules.ocean.client.render.RenderConduit;
import com.marrybye.retromcrenewed.modules.ocean.client.render.RenderConduitBlock;
import com.marrybye.retromcrenewed.modules.ocean.client.render.RenderConduitItem;
import com.marrybye.retromcrenewed.modules.ocean.client.render.RenderCoralFan;
import com.marrybye.retromcrenewed.modules.ocean.client.render.RenderDrowned;
import com.marrybye.retromcrenewed.modules.ocean.client.render.RenderGuardian;
import com.marrybye.retromcrenewed.modules.ocean.client.render.RenderSeaPickle;
import com.marrybye.retromcrenewed.modules.ocean.client.render.RenderThrownTrident;
import com.marrybye.retromcrenewed.modules.ocean.client.render.RenderTridentItem;
import com.marrybye.retromcrenewed.modules.ocean.client.render.RenderTurtle;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityAquaFish;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityDrowned;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityGuardian;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityThrownTrident;
import com.marrybye.retromcrenewed.modules.ocean.entity.EntityTurtle;
import com.marrybye.retromcrenewed.modules.ocean.entity.SwimSync;
import com.marrybye.retromcrenewed.modules.ocean.network.PacketSwimSync;
import com.marrybye.retromcrenewed.modules.ocean.world.AquaBiomes;
import com.marrybye.retromcrenewed.modules.ocean.world.BiomeWaterFogColors;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLModIdMappingEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

public class OceanClientModule extends OceanModule {

    private boolean wasInBubbleColumn;

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        BipedAnimations.register(BipedAnimations.Order.USE_ITEM, new TridentAnimation());
        OptifineHelper.init();
        MbUiRegistry.register(
            OptionGroup.WORLD,
            new OptionScreen(OceanConfig.FILE, UiIcons.WATER_DROP).onSave(OceanClientModule::applyConfig));
        registerRenderers();
        for (int meta = 0; meta < 12; meta++) PlacedModels.add(BlockTurtleEgg.modelName(meta));
        MinecraftForge.EVENT_BUS.register(new AirMeterHandler());
        MinecraftForge.EVENT_BUS.register(new FogHandler());
        MinecraftForge.EVENT_BUS.register(new ElderGuardianEffectHandler());
        FMLCommonHandler.instance()
            .bus()
            .register(this);
    }

    private static void applyConfig() {
        BiomeWaterFogColors.recomputeColors();
        FogHandler.recomputeBlacklist();
        AquaBiomes.updateForgeLists();
    }

    private static void registerRenderers() {
        RenderingRegistry.registerEntityRenderingHandler(EntityAquaFish.class, new RenderAquaFish());
        RenderingRegistry.registerEntityRenderingHandler(EntityDrowned.class, new RenderDrowned());
        RenderingRegistry.registerEntityRenderingHandler(EntityGuardian.class, new RenderGuardian());
        RenderingRegistry.registerEntityRenderingHandler(EntityThrownTrident.class, new RenderThrownTrident());
        RenderingRegistry.registerEntityRenderingHandler(EntityTurtle.class, new RenderTurtle());

        MinecraftForgeClient.registerItemRenderer(OceanItems.trident, new RenderTridentItem());
        MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(OceanBlocks.conduit), new RenderConduitItem());

        OceanRenderTypes.seaPickle = RenderingRegistry.getNextAvailableRenderId();
        OceanRenderTypes.bubbleColumn = RenderingRegistry.getNextAvailableRenderId();
        OceanRenderTypes.conduit = RenderingRegistry.getNextAvailableRenderId();
        OceanRenderTypes.coralFan = RenderingRegistry.getNextAvailableRenderId();
        RenderingRegistry.registerBlockHandler(new RenderSeaPickle());
        RenderingRegistry.registerBlockHandler(new RenderBubbleColumn());
        RenderingRegistry.registerBlockHandler(new RenderConduitBlock());
        RenderingRegistry.registerBlockHandler(new RenderCoralFan());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityConduit.class, new RenderConduit());
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);
        FogHandler.recomputeBlacklist();
    }

    @Override
    public void idMapping(FMLModIdMappingEvent event) {
        if (OptifineHelper.isOFPresent) OptifineHelper.reloadBlockAliases();
    }

    @Override
    public void onElderGuardianCurse(boolean playSound) {
        ElderGuardianEffectHandler.trigger(playSound);
    }

    @Override
    public void onSwimSync(PacketSwimSync message) {
        World world = Minecraft.getMinecraft().theWorld;
        if (world != null && world.getEntityByID(message.entityId) instanceof SwimSync.Swimmer swimmer) {
            swimmer.aqua$getSwimSync()
                .receive(message.x, message.y, message.z, message.yaw, message.head, message.pitch);
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        ElderGuardianEffectHandler.tickClient();
        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        if (player == null || Minecraft.getMinecraft().theWorld == null) {
            this.wasInBubbleColumn = false;
            return;
        }
        int x = MathHelper.floor_double(player.posX);
        int y = MathHelper.floor_double(player.posY + player.getEyeHeight());
        int z = MathHelper.floor_double(player.posZ);
        Block eyeBlock = player.worldObj.getBlock(x, y, z);
        boolean inBubbles = eyeBlock instanceof BlockBubbleColumn;
        if (inBubbles && !this.wasInBubbleColumn) {
            boolean down = (player.worldObj.getBlockMetadata(x, y, z) & 1) == BlockBubbleColumn.DOWN;
            player.worldObj.playSound(
                player.posX,
                player.posY,
                player.posZ,
                down ? "retromcrenewed:block.bubble_column.whirlpool_inside"
                    : "retromcrenewed:block.bubble_column.upwards_inside",
                1.0F,
                1.0F,
                false);
        }
        this.wasInBubbleColumn = inBubbles;
    }
}
