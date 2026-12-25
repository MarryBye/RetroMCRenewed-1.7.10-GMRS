package com.marrybye.retromcrenewed.modules.end.dragon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** The ten pillars around the podium: EndSpikeFeature of 26.4. */
public final class EndSpikes {

    private static final int COUNT = 10;
    private static final double DISTANCE = 42;
    private static final int CLEAR_ABOVE = 65;

    private EndSpikes() {}

    static final class Spike {

        final int x;
        final int z;
        final int radius;
        final int height;
        /** Whether bars are around the crystal. */
        final boolean guarded;

        private Spike(int index, int size) {
            double angle = 2 * (-Math.PI + Math.PI / COUNT * index);
            this.x = MathHelper.floor_double(DISTANCE * Math.cos(angle));
            this.z = MathHelper.floor_double(DISTANCE * Math.sin(angle));
            this.radius = 2 + size / 3;
            this.height = 76 + size * 3;
            this.guarded = size == 1 || size == 2;
        }

        List<?> findCrystals(World world) {
            AxisAlignedBB box = AxisAlignedBB.getBoundingBox(
                this.x - this.radius,
                0,
                this.z - this.radius,
                this.x + this.radius,
                256,
                this.z + this.radius);
            return world.selectEntitiesWithinAABB(EntityEnderCrystal.class, box, IEntitySelector.selectAnything);
        }
    }

    static List<Spike> get(World world) {
        long key = new Random(world.getSeed()).nextLong() & 65535L;
        List<Integer> sizes = new ArrayList<>();
        for (int i = 0; i < COUNT; i++) sizes.add(i);
        Collections.shuffle(sizes, new Random(key));
        List<Spike> spikes = new ArrayList<>();
        for (int i = 0; i < COUNT; i++) spikes.add(new Spike(i, sizes.get(i)));
        return spikes;
    }

    /** Builds the pillars that belong to a chunk with its neighbours. */
    public static void generate(World world, int chunkX, int chunkZ) {
        for (Spike spike : get(world)) {
            if (spike.x - 8 >> 4 == chunkX && spike.z - 8 >> 4 == chunkZ) place(world, spike, false, null);
        }
    }

    static void place(World world, Spike spike, boolean protectCrystal, ChunkCoordinates beam) {
        for (int x = -spike.radius; x <= spike.radius; x++) {
            for (int z = -spike.radius; z <= spike.radius; z++) {
                boolean inside = x * x + z * z <= spike.radius * spike.radius + 1;
                for (int y = inside ? 0 : CLEAR_ABOVE + 1; y <= spike.height + 10; y++) {
                    boolean pillar = inside && y < spike.height;
                    if (pillar || y > CLEAR_ABOVE)
                        set(world, spike.x + x, y, spike.z + z, pillar ? Blocks.obsidian : Blocks.air);
                }
            }
        }
        if (spike.guarded) {
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    for (int y = 0; y <= 3; y++) {
                        if (Math.abs(x) == 2 || Math.abs(z) == 2 || y == 3)
                            set(world, spike.x + x, spike.height + y, spike.z + z, Blocks.iron_bars);
                    }
                }
            }
        }
        EntityEnderCrystal crystal = new EntityEnderCrystal(world);
        crystal.setPosition(spike.x + 0.5D, spike.height + 1, spike.z + 0.5D);
        ((IModernCrystal) crystal).setProtected(protectCrystal);
        ((IModernCrystal) crystal).setBeamTarget(beam);
        world.spawnEntityInWorld(crystal);
        set(world, spike.x, spike.height, spike.z, Blocks.bedrock);
        set(world, spike.x, spike.height + 1, spike.z, Blocks.fire);
    }

    private static void set(World world, int x, int y, int z, Block block) {
        if (world.getBlock(x, y, z) != block) world.setBlock(x, y, z, block, 0, 2);
    }
}
