package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntityEndPortal;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.client.model.PlacedModels;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSpriteBatch;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.end.EndBlocks;
import com.marrybye.retromcrenewed.modules.end.EndConfig;
import com.marrybye.retromcrenewed.modules.end.EndModule;
import com.marrybye.retromcrenewed.modules.end.dragon.EntityDragonFireball;
import com.marrybye.retromcrenewed.modules.end.dragon.EntityModernDragon;
import com.marrybye.retromcrenewed.modules.end.entity.EntityEndermite;
import com.marrybye.retromcrenewed.modules.end.entity.EntityShulker;
import com.marrybye.retromcrenewed.modules.end.entity.EntityShulkerBullet;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityEndGateway;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityMobHead;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityShulkerBox;
import com.marrybye.retromcrenewed.modules.movement.Gliding;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

public class EndClientModule extends EndModule {

    private boolean wasGliding;

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.WORLD, new OptionScreen(EndConfig.FILE, UiIcons.TERRAIN));
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityEndGateway.class, new EndGatewayRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityEndPortal.class, new EndPortalRenderer());
        RenderingRegistry.registerEntityRenderingHandler(EntityModernDragon.class, new RenderModernDragon());
        RenderingRegistry.registerEntityRenderingHandler(EntityDragonFireball.class, new RenderDragonFireball());
        RenderingRegistry.registerEntityRenderingHandler(EntityEndermite.class, new RenderEndermite());
        RenderingRegistry.registerEntityRenderingHandler(EntityShulker.class, new RenderShulker());
        RenderingRegistry.registerEntityRenderingHandler(EntityShulkerBullet.class, new RenderShulkerBullet());
        ShulkerBoxRenderer boxes = new ShulkerBoxRenderer();
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityShulkerBox.class, boxes);
        MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(EndBlocks.shulkerBox), boxes);
        MobHeadRenderer heads = new MobHeadRenderer();
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMobHead.class, heads);
        MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(EndBlocks.dragonHead), heads);
        MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(EndBlocks.piglinHead), heads);
        MinecraftForgeClient.registerItemRenderer(Items.skull, heads);
        WingsRenderer wings = new WingsRenderer();
        MinecraftForge.EVENT_BUS.register(wings);
        FMLCommonHandler.instance()
            .bus()
            .register(wings);
        PlacedModels.add(
            "chorus_plant",
            "chorus_plant_side",
            "chorus_plant_noside",
            "chorus_plant_noside1",
            "chorus_plant_noside2",
            "chorus_plant_noside3",
            "chorus_flower",
            "chorus_flower_dead",
            "end_rod");
    }

    @Override
    protected Object createShulkerBoxScreen(InventoryPlayer player, TileEntityShulkerBox box) {
        return new GuiShulkerBox(player, box);
    }

    /** The local player hears the wind from the moment it glides. */
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        boolean gliding = player != null && Gliding.isGliding(player);
        if (gliding && !this.wasGliding) Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(new ElytraSound(player));
        this.wasGliding = gliding;
        if (!Minecraft.getMinecraft()
            .isGamePaused()) EndFlash.tick();
    }

    @Override
    public void showEndRod(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
        if (!ParticleSpriteBatch.isHidden(world))
            ParticleSpriteBatch.add(new EndRodParticle(world, x, y, z, motionX, motionY, motionZ));
    }
}
