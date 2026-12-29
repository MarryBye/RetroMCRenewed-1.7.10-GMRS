package com.marrybye.retromcrenewed.common.spawn;

import java.util.Arrays;

/**
 * NaturalSpawner.SpawnState and LocalMobCapCalculator: mobs of each category in the world and around each player. It
 * knows nothing of the world, only chunks and numbers.
 */
final class MobCounts {

    /** Chunks around one player, to which the caps refer: 17 by 17. */
    static final int CHUNKS = 289;
    /** ChunkMap.playerIsCloseEnoughForSpawning, from the middle of the chunk. */
    static final double RANGE = 128;

    private final int[] caps;
    private final double[][] players;
    private final int spawnableChunks;
    private final int[] total;
    private final int[][] around;

    /** @param players x and z of each */
    MobCounts(int[] caps, double[][] players, int spawnableChunks) {
        this.caps = caps;
        this.players = players;
        this.spawnableChunks = spawnableChunks;
        this.total = new int[caps.length];
        this.around = new int[players.length][caps.length];
    }

    void add(int category, int chunkX, int chunkZ) {
        this.total[category]++;
        for (int i = 0; i < this.players.length; i++) {
            if (isNear(i, chunkX, chunkZ)) this.around[i][category]++;
        }
    }

    boolean hasRoomInWorld(int category) {
        return this.total[category] < this.caps[category] * this.spawnableChunks / CHUNKS;
    }

    /** Whether one of the players near the chunk has room for one more around them. */
    boolean hasRoomAt(int category, int chunkX, int chunkZ) {
        for (int i = 0; i < this.players.length; i++) {
            if (this.around[i][category] < this.caps[category] && isNear(i, chunkX, chunkZ)) return true;
        }
        return false;
    }

    boolean isAnyNear(int chunkX, int chunkZ) {
        for (int i = 0; i < this.players.length; i++) {
            if (isNear(i, chunkX, chunkZ)) return true;
        }
        return false;
    }

    private boolean isNear(int player, int chunkX, int chunkZ) {
        double x = chunkX * 16 + 8 - this.players[player][0];
        double z = chunkZ * 16 + 8 - this.players[player][1];
        return x * x + z * z < RANGE * RANGE;
    }

    @Override
    public String toString() {
        return Arrays.toString(this.total) + " around " + Arrays.deepToString(this.around);
    }
}
