package com.marrybye.retromcrenewed.modules.nether.client;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.audio.PositionedSound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.client.event.sound.PlaySoundEvent17;

import com.marrybye.retromcrenewed.modules.nether.world.NetherBiomes;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Fog, floating particles, noises and music of the biomes of the Nether. */
public final class NetherAtmosphere {

    private static final int WASTES_FOG = 0x330808;
    private static final int FOG_REACH = 8;
    private static final int PARTICLE_TRIES = 667;
    private static final float ADDITION_CHANCE = 0.0111F;
    private static final int MOOD_REACH = 8;
    private static final float MOOD_TICKS = 6000;
    private static final int FADE = 40;

    private final Map<String, Loop> loops = new HashMap<>();
    private String current;
    private float mood;

    private static int getFog(BiomeGenBase biome) {
        if (biome == NetherBiomes.crimsonForest) return 0x330303;
        if (biome == NetherBiomes.warpedForest) return 0x1A051A;
        if (biome == NetherBiomes.soulSandValley) return 0x1B4745;
        return biome == NetherBiomes.basaltDeltas ? 0x685F70 : WASTES_FOG;
    }

    /** Mixed from the biomes around the viewer, so that it does not jump at the border. */
    public static Vec3 getFogColor(World world, Vec3 normal) {
        EntityLivingBase viewer = Minecraft.getMinecraft().renderViewEntity;
        if (viewer == null || !NetherBiomes.areEnabled()) return normal;
        int x = MathHelper.floor_double(viewer.posX);
        int z = MathHelper.floor_double(viewer.posZ);
        double red = 0;
        double green = 0;
        double blue = 0;
        double sum = 0;
        for (int dx = -FOG_REACH; dx <= FOG_REACH; dx += 4) {
            for (int dz = -FOG_REACH; dz <= FOG_REACH; dz += 4) {
                // Weighted by the place inside of the raster, or the colour would jump with every step.
                double nearX = 1 - Math.abs((x & ~3) + dx + 2 - viewer.posX) / (FOG_REACH + 6);
                double nearZ = 1 - Math.abs((z & ~3) + dz + 2 - viewer.posZ) / (FOG_REACH + 6);
                double weight = Math.max(nearX, 0) * Math.max(nearZ, 0);
                int color = getFog(world.getBiomeGenForCoords((x & ~3) + dx, (z & ~3) + dz));
                red += (color >> 16 & 255) * weight;
                green += (color >> 8 & 255) * weight;
                blue += (color & 255) * weight;
                sum += weight * 255;
            }
        }
        return Vec3.createVectorHelper(red / sum, green / sum, blue / sum);
    }

    private static String getName(World world, BiomeGenBase biome) {
        if (!world.provider.isHellWorld || !NetherBiomes.areEnabled()) return null;
        if (biome == NetherBiomes.crimsonForest) return "crimson_forest";
        if (biome == NetherBiomes.warpedForest) return "warped_forest";
        if (biome == NetherBiomes.soulSandValley) return "soul_sand_valley";
        if (biome == NetherBiomes.basaltDeltas) return "basalt_deltas";
        return biome == BiomeGenBase.hell ? "nether_wastes" : null;
    }

    private static BiomeGenBase getBiome(EntityClientPlayerMP player) {
        return player.worldObj
            .getBiomeGenForCoords(MathHelper.floor_double(player.posX), MathHelper.floor_double(player.posZ));
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END || mc.isGamePaused()) return;
        EntityClientPlayerMP player = mc.thePlayer;
        String biome = player == null || mc.theWorld == null ? null : getName(mc.theWorld, getBiome(player));
        this.playLoop(biome);
        if (biome == null) return;
        this.playSounds(player, biome, mc.theWorld.rand);
        if (mc.gameSettings.particleSetting < 2) {
            showParticles(player, 16);
            showParticles(player, 32);
        }
    }

    private static void play(ISound sound) {
        Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(sound);
    }

    private static ResourceLocation sound(String biome, String kind) {
        return new ResourceLocation("retromcrenewed", "ambient." + biome + "." + kind);
    }

    private void playLoop(String biome) {
        this.loops.values()
            .removeIf(Loop::isDonePlaying);
        if (biome == null ? this.current == null : biome.equals(this.current)) return;
        this.current = biome;
        for (Loop loop : this.loops.values()) loop.fades = true;
        if (biome == null) return;
        Loop loop = this.loops.get(biome);
        if (loop == null) {
            loop = new Loop(sound(biome, "loop"));
            this.loops.put(biome, loop);
            play(loop);
        }
        loop.fades = false;
    }

    private void playSounds(EntityClientPlayerMP player, String biome, Random random) {
        if (random.nextFloat() < ADDITION_CHANCE) play(new Addition(sound(biome, "additions")));
        double dx = random.nextInt(MOOD_REACH * 2 + 1) - MOOD_REACH;
        double dy = random.nextInt(MOOD_REACH * 2 + 1) - MOOD_REACH;
        double dz = random.nextInt(MOOD_REACH * 2 + 1) - MOOD_REACH;
        int light = player.worldObj.getSavedLightValue(
            EnumSkyBlock.Block,
            MathHelper.floor_double(player.posX + dx),
            MathHelper.clamp_int(MathHelper.floor_double(player.posY + dy), 0, 255),
            MathHelper.floor_double(player.posZ + dz));
        this.mood = Math.max(this.mood - (light - 1) / MOOD_TICKS, 0);
        if (this.mood < 1) return;
        this.mood = 0;
        double distance = Math.max(Math.sqrt(dx * dx + dy * dy + dz * dz), 0.1D);
        double scale = (distance + 2) / distance;
        play(
            new PositionedSoundRecord(
                sound(biome, "mood"),
                1,
                0.8F + random.nextFloat() * 0.2F,
                (float) (player.posX + dx * scale),
                (float) (player.posY + dy * scale),
                (float) (player.posZ + dz * scale)));
    }

    /** ClientLevel.animateTick with the ambient particles of the biomes. */
    private static void showParticles(EntityClientPlayerMP player, int reach) {
        World world = player.worldObj;
        Random random = world.rand;
        for (int i = 0; i < PARTICLE_TRIES; ++i) {
            int x = MathHelper.floor_double(player.posX) + random.nextInt(reach) - random.nextInt(reach);
            int y = MathHelper.floor_double(player.posY) + random.nextInt(reach) - random.nextInt(reach);
            int z = MathHelper.floor_double(player.posZ) + random.nextInt(reach) - random.nextInt(reach);
            float chance = random.nextFloat();
            if (chance >= 0.118093334F) continue;
            BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
            boolean ash = biome == NetherBiomes.basaltDeltas;
            boolean dark = biome == NetherBiomes.soulSandValley && chance < 0.00625F;
            boolean crimson = biome == NetherBiomes.crimsonForest && chance < 0.025F;
            boolean warped = biome == NetherBiomes.warpedForest && chance < 0.01428F;
            if (!ash && !dark && !crimson && !warped || world.getBlock(x, y, z)
                .isNormalCube()) continue;
            double atX = x + random.nextDouble();
            double atY = y + random.nextDouble();
            double atZ = z + random.nextDouble();
            NetherClientModule.show(
                ash || dark ? new NetherParticles.Ash(world, atX, atY, atZ, ash)
                    : new NetherParticles.Spore(world, atX, atY, atZ, crimson));
        }
    }

    /** The music of 1.7.10 is the same in the whole Nether. */
    @SubscribeEvent
    public void onSound(PlaySoundEvent17 event) {
        if (!"music.game.nether".equals(event.name)) return;
        EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
        String biome = player == null ? null : getName(player.worldObj, getBiome(player));
        if (biome == null) return;
        // The warped forest is silent.
        event.result = biome.equals("warped_forest") ? null
            : PositionedSoundRecord.func_147673_a(new ResourceLocation("retromcrenewed", "music.nether." + biome));
    }

    /** Everywhere the same, wherever the player goes. */
    private static final class Addition extends PositionedSound {

        private Addition(ResourceLocation sound) {
            super(sound);
            this.field_147666_i = AttenuationType.NONE;
        }
    }

    /** LoopSoundInstance. */
    private static final class Loop extends MovingSound {

        private int fade;
        private boolean fades;

        private Loop(ResourceLocation sound) {
            super(sound);
            this.field_147666_i = AttenuationType.NONE;
            this.repeat = true;
            this.volume = 0.01F;
        }

        @Override
        public void update() {
            this.fade = Math.min(this.fade + (this.fades ? -1 : 1), FADE);
            if (this.fade < 0) this.donePlaying = true;
            this.volume = MathHelper.clamp_float((float) this.fade / FADE, 0.01F, 1);
        }
    }
}
