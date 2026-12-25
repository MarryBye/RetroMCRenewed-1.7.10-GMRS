package com.marrybye.retromcrenewed.modules.animals.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/** FlyingPathNavigation of 26.4 for mobs that fit into one block: ways through the air, which 1.7.10 cannot find. */
final class FlyingNavigator extends PathNavigate {

    /** requiredPathLength * 16 nodes. */
    private static final int MAX_NODES = 768;
    private static final float HEURISTIC = 1.5F;
    private static final int STUCK_CHECK = 100;
    private static final double STUCK_DISTANCE = 1.5D;

    private static final class Node implements Comparable<Node> {

        private final int x;
        private final int y;
        private final int z;
        private Node from;
        private float cost;
        private float total;
        private boolean closed;

        private Node(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        @Override
        public int compareTo(Node other) {
            return Float.compare(this.total, other.total);
        }
    }

    private final EntityLiving mob;
    private PathEntity path;
    private double speed;
    private boolean complete;
    private int ticks;
    private int lastCheck;
    private Vec3 lastPosition;

    FlyingNavigator(EntityLiving mob) {
        super(mob, mob.worldObj);
        this.mob = mob;
    }

    /** Whether the current way leads to its target and not only near it. */
    boolean isComplete() {
        return this.path != null && this.complete;
    }

    /**
     * Flies to a block.
     *
     * @param reach how many blocks away from it count as arrived
     * @param nodes how much longer or shorter it searches than usual
     */
    boolean moveTo(int x, int y, int z, int reach, float nodes, double speed) {
        return this.setPath(this.find(x, y, z, reach, nodes), speed);
    }

    boolean canReach(int x, int y, int z, int reach) {
        boolean before = this.complete;
        this.find(x, y, z, reach, 1);
        boolean reachable = this.complete;
        this.complete = before;
        return reachable;
    }

    private static boolean isFree(World world, int x, int y, int z) {
        if (y < 0 || y > 255) return y > 255;
        Block block = world.getBlock(x, y, z);
        Material material = block.getMaterial();
        return !material.isLiquid() && material != Material.fire && block.getBlocksMovement(world, x, y, z);
    }

    private PathEntity find(int x, int y, int z, int reach, float nodes) {
        this.complete = false;
        World world = this.mob.worldObj;
        int startX = MathHelper.floor_double(this.mob.posX);
        int startY = MathHelper.floor_double(this.mob.boundingBox.minY + 0.5D);
        int startZ = MathHelper.floor_double(this.mob.posZ);
        Map<Long, Node> known = new HashMap<>();
        PriorityQueue<Node> open = new PriorityQueue<>();
        Node start = new Node(startX, startY, startZ);
        Node best = start;
        float bestDistance = distance(start, x, y, z);
        start.total = bestDistance * HEURISTIC;
        known.put(key(startX, startY, startZ), start);
        open.add(start);
        int limit = (int) (MAX_NODES * nodes);
        float range = this.getPathSearchRange();
        while (!open.isEmpty() && limit-- > 0) {
            Node node = open.poll();
            if (node.closed) continue;
            node.closed = true;
            float left = distance(node, x, y, z);
            if (left < bestDistance) {
                best = node;
                bestDistance = left;
            }
            if (Math.abs(node.x - x) + Math.abs(node.y - y) + Math.abs(node.z - z) <= reach) {
                this.complete = true;
                best = node;
                break;
            }
            for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
                int steps = Math.abs(dx) + Math.abs(dy) + Math.abs(dz);
                if (steps == 0 || Math.abs(node.x + dx - startX) > range || Math.abs(node.z + dz - startZ) > range)
                    continue;
                if (!isFree(world, node.x + dx, node.y + dy, node.z + dz)) continue;
                // It does not cut corners.
                if (steps > 1 && (dx != 0 && !isFree(world, node.x + dx, node.y, node.z)
                    || dy != 0 && !isFree(world, node.x, node.y + dy, node.z)
                    || dz != 0 && !isFree(world, node.x, node.y, node.z + dz))) continue;
                float cost = node.cost + (float) Math.sqrt(steps);
                long key = key(node.x + dx, node.y + dy, node.z + dz);
                Node next = known.get(key);
                if (next != null) {
                    if (next.closed || cost >= next.cost) continue;
                    // The queue does not notice changes, so the better way gets a node of its own.
                    next.closed = true;
                }
                next = new Node(node.x + dx, node.y + dy, node.z + dz);
                known.put(key, next);
                next.from = node;
                next.cost = cost;
                next.total = cost + distance(next, x, y, z) * HEURISTIC;
                open.add(next);
            }
        }
        List<PathPoint> points = new ArrayList<>();
        for (Node node = best; node != null; node = node.from) points.add(new PathPoint(node.x, node.y, node.z));
        Collections.reverse(points);
        return new PathEntity(points.toArray(new PathPoint[0]));
    }

    private static float distance(Node node, int x, int y, int z) {
        int dx = node.x - x;
        int dy = node.y - y;
        int dz = node.z - z;
        return MathHelper.sqrt_float(dx * dx + dy * dy + dz * dz);
    }

    private static long key(int x, int y, int z) {
        return (x & 0x3FFFFFFL) << 38 | (z & 0x3FFFFFFL) << 12 | y & 0xFFFL;
    }

    @Override
    public PathEntity getPathToXYZ(double x, double y, double z) {
        return this.find(MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z), 1, 1);
    }

    @Override
    public boolean tryMoveToXYZ(double x, double y, double z, double speed) {
        return this.setPath(this.getPathToXYZ(x, y, z), speed);
    }

    @Override
    public PathEntity getPathToEntityLiving(Entity target) {
        return this.getPathToXYZ(target.posX, target.boundingBox.minY, target.posZ);
    }

    @Override
    public boolean setPath(PathEntity path, double speed) {
        this.path = path;
        if (path == null) return false;
        this.speed = speed;
        this.lastCheck = this.ticks;
        this.lastPosition = this.getPosition();
        return path.getCurrentPathLength() > 0;
    }

    @Override
    public void setSpeed(double speed) {
        this.speed = speed;
    }

    @Override
    public PathEntity getPath() {
        return this.path;
    }

    @Override
    public boolean noPath() {
        return this.path == null || this.path.isFinished();
    }

    @Override
    public void clearPathEntity() {
        this.path = null;
    }

    private Vec3 getPosition() {
        return Vec3.createVectorHelper(this.mob.posX, this.mob.boundingBox.minY, this.mob.posZ);
    }

    @Override
    public void onUpdateNavigation() {
        this.ticks++;
        if (this.noPath()) return;
        Vec3 next = this.path.getPosition(this.mob);
        float reach = this.mob.width > 0.75F ? this.mob.width / 2 : 0.75F - this.mob.width / 2;
        if (Math.abs(this.mob.posX - next.xCoord) < reach && Math.abs(this.mob.posZ - next.zCoord) < reach
            && Math.abs(this.mob.boundingBox.minY - next.yCoord) < 1) {
            this.path.incrementPathIndex();
            if (this.noPath()) return;
            next = this.path.getPosition(this.mob);
        }
        if (this.ticks - this.lastCheck > STUCK_CHECK) {
            Vec3 position = this.getPosition();
            if (position.squareDistanceTo(this.lastPosition) < STUCK_DISTANCE * STUCK_DISTANCE) {
                this.path = null;
                return;
            }
            this.lastCheck = this.ticks;
            this.lastPosition = position;
        }
        this.mob.getMoveHelper()
            .setMoveTo(next.xCoord, next.yCoord, next.zCoord, this.speed);
    }
}
