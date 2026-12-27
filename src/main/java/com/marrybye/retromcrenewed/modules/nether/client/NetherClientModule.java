package com.marrybye.retromcrenewed.modules.nether.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.particle.EntitySmokeFX;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.client.model.PlacedModels;
import com.marrybye.retromcrenewed.common.client.particle.DripParticle;
import com.marrybye.retromcrenewed.common.client.particle.FlameParticle;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSprite;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSpriteBatch;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSprites;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.nether.NetherConfig;
import com.marrybye.retromcrenewed.modules.nether.NetherModule;
import com.marrybye.retromcrenewed.modules.nether.client.render.RenderHappyGhast;
import com.marrybye.retromcrenewed.modules.nether.client.render.RenderHoglin;
import com.marrybye.retromcrenewed.modules.nether.client.render.RenderPiglin;
import com.marrybye.retromcrenewed.modules.nether.client.render.RenderStrider;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityHappyGhast;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityHoglin;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityPiglin;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityPiglinBrute;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityStrider;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityZoglin;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

public class NetherClientModule extends NetherModule {

    private EntityHappyGhast ridden;
    private double spin;
    private double spinSpeed;
    private long spinTime;

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.WORLD, new OptionScreen(NetherConfig.FILE, UiIcons.TERRAIN));
        RenderingRegistry.registerEntityRenderingHandler(EntityPiglin.class, new RenderPiglin());
        RenderingRegistry.registerEntityRenderingHandler(EntityPiglinBrute.class, new RenderPiglin());
        RenderingRegistry.registerEntityRenderingHandler(EntityPigZombie.class, new RenderPiglin());
        RenderingRegistry.registerEntityRenderingHandler(EntityHoglin.class, new RenderHoglin("hoglin"));
        RenderingRegistry.registerEntityRenderingHandler(EntityZoglin.class, new RenderHoglin("zoglin"));
        RenderingRegistry.registerEntityRenderingHandler(EntityStrider.class, new RenderStrider());
        RenderingRegistry.registerEntityRenderingHandler(EntityHappyGhast.class, new RenderHappyGhast());
        FMLCommonHandler.instance()
            .bus()
            .register(this);
        NetherAtmosphere atmosphere = new NetherAtmosphere();
        MinecraftForge.EVENT_BUS.register(atmosphere);
        FMLCommonHandler.instance()
            .bus()
            .register(atmosphere);
        PlacedModels.add(
            "crimson_fungus",
            "warped_fungus",
            "crimson_roots",
            "warped_roots",
            "nether_sprouts",
            "weeping_vines",
            "weeping_vines_plant",
            "twisting_vines",
            "twisting_vines_plant",
            "iron_chain",
            "dried_ghast_hydration_0",
            "dried_ghast_hydration_1",
            "dried_ghast_hydration_2",
            "dried_ghast_hydration_3");
    }

    static void show(ParticleSprite particle) {
        ParticleSpriteBatch.add(particle);
    }

    @Override
    public void showSoulFlame(World world, double x, double y, double z) {
        if (!ParticleSpriteBatch.isHidden(world)) show(new FlameParticle(world, x, y, z, ParticleSprites.SOUL_FLAME));
    }

    @Override
    public void showWhiteSmoke(World world, double x, double y, double z) {
        if (ParticleSpriteBatch.isHidden(world)) return;
        EntitySmokeFX smoke = new EntitySmokeFX(world, x, y, z, 0, 0.02D, 0);
        smoke.setRBGColorF(0.7294118F, 0.69411767F, 0.7607843F);
        Minecraft.getMinecraft().effectRenderer.addEffect(smoke);
    }

    public static float getCameraDistance(Entity viewer) {
        return viewer != null && RidingSound.getGhast(viewer) != null ? 8 : 0;
    }

    /** The wind starts when the player gets on a happy ghast. */
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        EntityHappyGhast ghast = player == null ? null : RidingSound.getGhast(player);
        if (ghast != null && ghast != this.ridden) Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(new RidingSound(player, ghast));
        this.ridden = ghast;
    }

    @Override
    public void showTear(World world, double x, double y, double z) {
        if (!ParticleSpriteBatch.isHidden(world))
            show(new DripParticle(world, x, y, z, DripParticle.Kind.OBSIDIAN_TEAR));
    }

    @Override
    public void showReversePortal(World world, double x, double y, double z, double speed) {
        if (!ParticleSpriteBatch.isHidden(world)) show(new NetherParticles.ReversePortal(world, x, y, z, speed));
    }

    @Override
    public Entity getViewer() {
        return Minecraft.getMinecraft().thePlayer;
    }

    /** NeedleDirectionHelper: every tick the needle is pushed towards another random place. */
    @Override
    public double getSpin() {
        World world = Minecraft.getMinecraft().theWorld;
        if (world.getTotalWorldTime() != this.spinTime) {
            this.spinTime = world.getTotalWorldTime();
            double way = world.rand.nextDouble() - this.spin;
            way = way - Math.floor(way + 0.5D);
            this.spinSpeed = (this.spinSpeed + way * 0.1D) * 0.8D;
            this.spin += this.spinSpeed;
        }
        return this.spin;
    }
}
