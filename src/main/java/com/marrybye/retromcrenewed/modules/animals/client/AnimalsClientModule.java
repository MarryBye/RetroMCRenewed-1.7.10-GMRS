package com.marrybye.retromcrenewed.modules.animals.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

import com.marrybye.retromcrenewed.common.client.mount.GuiMount;
import com.marrybye.retromcrenewed.common.client.mount.MountKey;
import com.marrybye.retromcrenewed.common.client.particle.DripParticle;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSpriteBatch;
import com.marrybye.retromcrenewed.common.mount.ContainerMount;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.animals.AnimalsConfig;
import com.marrybye.retromcrenewed.modules.animals.AnimalsModule;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityArmadillo;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityBee;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityCamel;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityRabbit;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

public class AnimalsClientModule extends AnimalsModule {

    /** Sounds that start with the next tick. */
    private static final List<ISound> SOUNDS = new ArrayList<>();

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MinecraftForge.EVENT_BUS.register(new MountKey());
        MbUiRegistry.register(OptionGroup.MOBS, new OptionScreen(AnimalsConfig.FILE, UiIcons.RESTAURANT));
        RenderingRegistry.registerEntityRenderingHandler(EntityRabbit.class, new RenderRabbit());
        RenderingRegistry.registerEntityRenderingHandler(EntityBee.class, new RenderBee());
        RenderingRegistry.registerEntityRenderingHandler(EntityCamel.class, new RenderCamel());
        RenderingRegistry.registerEntityRenderingHandler(EntityArmadillo.class, new RenderArmadillo());
        AnimalGear.register();
        CamelRiding riding = new CamelRiding();
        MinecraftForge.EVENT_BUS.register(riding);
        FMLCommonHandler.instance()
            .bus()
            .register(riding);
        MinecraftForge.EVENT_BUS.register(this);
        FMLCommonHandler.instance()
            .bus()
            .register(this);
        FMLCommonHandler.instance()
            .bus()
            .register(new ClientLeashes());
    }

    static void play(ISound sound) {
        SOUNDS.add(sound);
    }

    @SubscribeEvent
    public void onBeeAppears(EntityJoinWorldEvent event) {
        if (event.world.isRemote && event.entity instanceof EntityBee bee) play(new BeeSound(bee, bee.isAngry()));
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || SOUNDS.isEmpty()) return;
        SOUNDS.forEach(
            Minecraft.getMinecraft()
                .getSoundHandler()::playSound);
        SOUNDS.clear();
    }

    @Override
    public void showHoney(World world, double x, double y, double z) {
        show(world, x, y, z, DripParticle.Kind.HONEY);
    }

    @Override
    public void showNectar(World world, double x, double y, double z) {
        show(world, x, y, z, DripParticle.Kind.NECTAR);
    }

    private static void show(World world, double x, double y, double z, DripParticle.Kind kind) {
        if (!ParticleSpriteBatch.isHidden(world)) ParticleSpriteBatch.add(new DripParticle(world, x, y, z, kind));
    }

    @Override
    protected Object createMountScreen(EntityPlayer player, ContainerMount container) {
        return new GuiMount(player, container);
    }
}
