package com.marrybye.retromcrenewed.modules.pale.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.modules.nature.world.ModernTree;
import com.marrybye.retromcrenewed.modules.pale.PaleBlocks;
import com.marrybye.retromcrenewed.modules.pale.block.BlockCreakingHeart;
import com.marrybye.retromcrenewed.modules.pale.block.TileEntityCreakingHeart;

/** The features pale_oak, pale_oak_creaking and pale_oak_bonemeal: DarkOakTrunkPlacer and DarkOakFoliagePlacer. */
public final class PaleOakTree extends ModernTree {

    private static final float GROUND_MOSS = 0.8F;
    private static final float TRUNK_MOSS = 0.4F;
    private static final float LEAF_MOSS = 0.15F;

    private final boolean mossy;
    private final boolean heart;
    private final List<ChunkCoordinates> logs = new ArrayList<>();
    private final List<ChunkCoordinates> leaves = new ArrayList<>();

    private PaleOakTree(boolean notify, boolean mossy, boolean heart) {
        super(notify, "pale_oak_log");
        this.mossy = mossy;
        this.heart = heart;
    }

    /** From saplings: without moss. */
    public static PaleOakTree grown() {
        return new PaleOakTree(true, false, false);
    }

    public static PaleOakTree natural(boolean heart) {
        return new PaleOakTree(false, true, heart);
    }

    @Override
    public boolean generate(World world, Random random, int x, int y, int z) {
        this.world = world;
        this.random = random;
        this.logs.clear();
        this.leaves.clear();
        int height = 6 + random.nextInt(3) + random.nextInt(2);
        if (y < 1 || y + height + 2 >= world.getHeight() || !this.hasSpace(x, y, z, height)) return false;
        for (int i = 0; i < 4; i++) world.getBlock(x + (i & 1), y - 1, z + (i >> 1))
            .onPlantGrow(world, x + (i & 1), y - 1, z + (i >> 1), x, y, z);
        this.growTrunk(x, y, z, height);
        if (this.mossy) this.addMoss();
        if (this.heart) this.addHeart();
        return true;
    }

    private boolean hasSpace(int x, int y, int z, int height) {
        for (int i = 0; i < 4; i++) if (!this.canGrowOn(x + (i & 1), y - 1, z + (i >> 1))) return false;
        for (int i = 0; i <= height + 1; i++) {
            int radius = i == 0 ? 0 : i >= height - 1 ? 2 : 1;
            for (int dx = -radius; dx <= radius + 1; dx++) for (int dz = -radius; dz <= radius + 1; dz++) {
                if (!this.isFree(x + dx, y + i, z + dz) && !world.getBlock(x + dx, y + i, z + dz)
                    .isWood(this.world, x + dx, y + i, z + dz)) return false;
            }
        }
        return true;
    }

    private void growTrunk(int x, int y, int z, int height) {
        ForgeDirection lean = SIDES[this.random.nextInt(SIDES.length)];
        int leanHeight = height - this.random.nextInt(4);
        int leanSteps = 2 - this.random.nextInt(3);
        int topX = x;
        int topZ = z;
        int topY = y + height - 1;
        for (int i = 0; i < height; i++) {
            if (i >= leanHeight && leanSteps > 0) {
                topX += lean.offsetX;
                topZ += lean.offsetZ;
                leanSteps--;
            }
            for (int part = 0; part < 4; part++) this.addLog(topX + (part & 1), y + i, topZ + (part >> 1));
        }
        List<int[]> branches = new ArrayList<>();
        for (int dx = -1; dx <= 2; dx++) for (int dz = -1; dz <= 2; dz++) {
            if (dx >= 0 && dx <= 1 && dz >= 0 && dz <= 1 || this.random.nextInt(3) > 0) continue;
            int length = 2 + this.random.nextInt(3);
            for (int i = 0; i < length; i++) this.addLog(x + dx, topY - i - 1, z + dz);
            branches.add(new int[] { x + dx, z + dz });
        }
        this.addRow(topX, topY - 1, topZ, 2, -1, true);
        this.addRow(topX, topY, topZ, 3, 0, true);
        this.addRow(topX, topY + 1, topZ, 2, 1, true);
        if (this.random.nextBoolean()) this.addRow(topX, topY + 2, topZ, 0, 2, true);
        for (int[] branch : branches) {
            this.addRow(branch[0], topY - 1, branch[1], 2, -1, false);
            this.addRow(branch[0], topY, branch[1], 1, 0, false);
        }
    }

    private void addLog(int x, int y, int z) {
        if (this.placeLog(x, y, z, 0)) this.logs.add(new ChunkCoordinates(x, y, z));
    }

    /** @param isWide around a trunk of two by two blocks */
    private void addRow(int x, int y, int z, int radius, int level, boolean isWide) {
        int end = isWide ? radius + 1 : radius;
        for (int dx = -radius; dx <= end; dx++) for (int dz = -radius; dz <= end; dz++) {
            if (level == 0 && isWide && (dx == -radius || dx >= radius) && (dz == -radius || dz >= radius)) continue;
            int fromX = isWide ? Math.min(Math.abs(dx), Math.abs(dx - 1)) : Math.abs(dx);
            int fromZ = isWide ? Math.min(Math.abs(dz), Math.abs(dz - 1)) : Math.abs(dz);
            if (level == -1 && !isWide && fromX == radius && fromZ == radius
                || level == 1 && fromX + fromZ > radius * 2 - 2
                || !this.isFree(x + dx, y, z + dz)
                || this.world.getBlock(x + dx, y, z + dz) == PaleBlocks.leaves) continue;
            this.world.setBlock(x + dx, y, z + dz, PaleBlocks.leaves, 0, this.flags);
            this.leaves.add(new ChunkCoordinates(x + dx, y, z + dz));
        }
    }

    /** PaleMossDecorator. */
    private void addMoss() {
        if (this.logs.isEmpty()) return;
        ChunkCoordinates lowest = this.logs.get(this.random.nextInt(4) % this.logs.size());
        if (this.random.nextFloat() < GROUND_MOSS)
            PaleMossPatch.generate(this.world, this.random, lowest.posX, lowest.posY + 1, lowest.posZ, this.flags);
        for (ChunkCoordinates log : this.logs) if (this.random.nextFloat() < TRUNK_MOSS) this.hang(log);
        for (ChunkCoordinates leaf : this.leaves) if (this.random.nextFloat() < LEAF_MOSS) this.hang(leaf);
    }

    private void hang(ChunkCoordinates from) {
        int y = from.posY - 1;
        if (!this.world.isAirBlock(from.posX, y, from.posZ)) return;
        do this.world.setBlock(from.posX, y--, from.posZ, PaleBlocks.hangingMoss, 0, this.flags);
        while (y > 0 && this.world.isAirBlock(from.posX, y, from.posZ) && this.random.nextFloat() >= 0.5F);
    }

    /** CreakingHeartDecorator: inside of the trunk, where nobody sees it. */
    private void addHeart() {
        Collections.shuffle(this.logs, this.random);
        for (ChunkCoordinates log : this.logs) {
            if (!this.isEnclosed(log)) continue;
            this.world.setBlock(
                log.posX,
                log.posY,
                log.posZ,
                PaleBlocks.creakingHeart,
                BlockCreakingHeart.DORMANT,
                this.flags);
            if (this.world.getTileEntity(log.posX, log.posY, log.posZ) instanceof TileEntityCreakingHeart tile)
                tile.setNatural();
            return;
        }
    }

    private boolean isEnclosed(ChunkCoordinates log) {
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS)
            if (this.world.getBlock(log.posX + side.offsetX, log.posY + side.offsetY, log.posZ + side.offsetZ)
                != PaleBlocks.log) return false;
        return true;
    }
}
