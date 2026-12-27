package com.marrybye.retromcrenewed.modules.copper.client;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.client.model.PlacedModels;
import com.marrybye.retromcrenewed.common.client.particle.FlameParticle;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSpriteBatch;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSprites;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.copper.CopperBlocks;
import com.marrybye.retromcrenewed.modules.copper.CopperConfig;
import com.marrybye.retromcrenewed.modules.copper.CopperFamily;
import com.marrybye.retromcrenewed.modules.copper.CopperModule;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperChain;
import com.marrybye.retromcrenewed.modules.copper.block.BlockLightningRod;
import com.marrybye.retromcrenewed.modules.copper.block.TileEntityCopperChest;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class CopperClientModule extends CopperModule {

    private static final int WAX = 0xE88C14;
    private static final int BRIGHT = 0xFFE6FF;
    private static final int DARK_OXIDE = 0x4A9482;
    private static final int LIGHT_OXIDE = 0x6EC49E;
    private static final double FACE = 0.55D;
    private static final double ROD = 0.125D;

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.BLOCKS, new OptionScreen(CopperConfig.FILE, UiIcons.OPACITY));
        CopperChestRenderer chests = new CopperChestRenderer();
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCopperChest.class, chests);
        for (Block chest : CopperBlocks.chests)
            MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(chest), chests);
        for (int age = 0; age <= CopperFamily.OXIDIZED; age++) PlacedModels.add(
            CopperFamily.getTexture(BlockCopperChain.KIND, age),
            CopperFamily.getTexture(BlockLightningRod.KIND, age));
        PlacedModels.add("lightning_rod_on");
    }

    @Override
    public void showFlame(World world, double x, double y, double z) {
        if (!ParticleSpriteBatch.isHidden(world))
            ParticleSpriteBatch.add(new FlameParticle(world, x, y, z, ParticleSprites.COPPER_FLAME));
    }

    private static double spread(Random random) {
        return random.nextDouble() - 0.5D;
    }

    /**
     * ParticleUtils.spawnParticlesOnBlockFaces with the numbers of WaxOnProvider, WaxOffProvider and ScrapeProvider.
     */
    @Override
    public void showChange(World world, int x, int y, int z, Change change) {
        if (ParticleSpriteBatch.isHidden(world)) return;
        Random random = world.rand;
        double flat = change == Change.SCRAPE ? 0.01D : 0.005D;
        for (ForgeDirection face : ForgeDirection.VALID_DIRECTIONS) for (int i = 3 + random.nextInt(3); i > 0; i--) {
            boolean alongX = face.offsetX == 0;
            boolean alongY = face.offsetY == 0;
            boolean alongZ = face.offsetZ == 0;
            int color = change == Change.WAX_ON ? WAX
                : change == Change.WAX_OFF ? BRIGHT : random.nextBoolean() ? DARK_OXIDE : LIGHT_OXIDE;
            ParticleSpriteBatch.add(
                new GlowParticle(
                    world,
                    x + 0.5D + (alongX ? spread(random) : face.offsetX * FACE),
                    y + 0.5D + (alongY ? spread(random) : face.offsetY * FACE),
                    z + 0.5D + (alongZ ? spread(random) : face.offsetZ * FACE),
                    alongX ? spread(random) * flat : 0,
                    alongY ? spread(random) * 0.01D : 0,
                    alongZ ? spread(random) * flat : 0,
                    color,
                    10 + random.nextInt(30)));
        }
    }

    @Override
    public void showSparks(World world, int x, int y, int z, ForgeDirection facing, int count) {
        if (ParticleSpriteBatch.isHidden(world)) return;
        Random random = world.rand;
        for (int i = 0; i < count; i++) ParticleSpriteBatch.add(
            new GlowParticle(
                world,
                x + 0.5D + 2 * spread(random) * (facing.offsetX != 0 ? 0.5D : ROD),
                y + 0.5D + 2 * spread(random) * (facing.offsetY != 0 ? 0.5D : ROD),
                z + 0.5D + 2 * spread(random) * (facing.offsetZ != 0 ? 0.5D : ROD),
                facing.offsetX != 0 ? spread(random) / 2 : 0,
                facing.offsetY != 0 ? spread(random) / 2 : 0,
                facing.offsetZ != 0 ? spread(random) / 2 : 0,
                BRIGHT,
                2 + random.nextInt(2)));
    }
}
