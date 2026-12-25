package com.marrybye.retromcrenewed.modules.redstone.piston;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.Facing;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.mixins.early.redstone.BlockPistonBaseAccessor;
import com.marrybye.retromcrenewed.modules.animals.block.BlockHoney;
import com.marrybye.retromcrenewed.modules.building.block.BlockGlazedTerracotta;
import com.marrybye.retromcrenewed.modules.redstone.block.BlockSlime;

/**
 * {@code PistonStructureResolver} of 26.4: finds everything that a piston moves together with slime and honey blocks.
 */
final class PistonStructure {

    static final int MAX_BLOCKS = 12;

    /** A place in the world. */
    static final class Pos {

        final int x;
        final int y;
        final int z;

        Pos(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        Pos move(int side, int distance) {
            return new Pos(
                this.x + Facing.offsetsXForSide[side] * distance,
                this.y + Facing.offsetsYForSide[side] * distance,
                this.z + Facing.offsetsZForSide[side] * distance);
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Pos pos && pos.x == this.x && pos.y == this.y && pos.z == this.z;
        }

        @Override
        public int hashCode() {
            return (this.y + this.z * 31) * 31 + this.x;
        }
    }

    final List<Pos> moved = new ArrayList<>();
    final List<Pos> destroyed = new ArrayList<>();
    /** Where the blocks go. */
    final int direction;
    private final World world;
    private final Pos piston;
    private final Pos start;
    private final int facing;
    private final boolean extending;

    PistonStructure(World world, Pos piston, int facing, boolean extending) {
        this.world = world;
        this.piston = piston;
        this.facing = facing;
        this.extending = extending;
        this.direction = extending ? facing : Facing.oppositeSide[facing];
        this.start = piston.move(facing, extending ? 1 : 2);
    }

    static boolean isSticky(Block block) {
        return block instanceof BlockSlime || block instanceof BlockHoney;
    }

    /** Pistons push them, but nothing pulls them. */
    static boolean isOnlyPushed(Block block) {
        return block instanceof BlockGlazedTerracotta;
    }

    private static boolean stick(Block one, Block other) {
        if (isSticky(one) && isSticky(other)) return one.getClass() == other.getClass();
        return isSticky(one) || isSticky(other);
    }

    private Block getBlock(Pos pos) {
        return this.world.getBlock(pos.x, pos.y, pos.z);
    }

    private boolean isAir(Block block, Pos pos) {
        return block.isAir(this.world, pos.x, pos.y, pos.z);
    }

    /** {@code PistonBaseBlock.isPushable}. */
    private boolean isPushable(Block block, Pos pos, boolean destroy, int connection) {
        if (pos.y < 0 || pos.y > 255) return false;
        if (this.isAir(block, pos)) return true;
        if (this.direction == 0 && pos.y == 0 || this.direction == 1 && pos.y == 255) return false;
        if (isOnlyPushed(block) && this.direction != connection) return false;
        return block != Blocks.piston_extension && block != Blocks.piston_head
            && BlockPistonBaseAccessor.redstone$canPush(block, this.world, pos.x, pos.y, pos.z, destroy);
    }

    private static boolean isDestroyed(Block block) {
        return block.getMobilityFlag() == 1;
    }

    boolean resolve() {
        Block block = this.getBlock(this.start);
        if (!this.isPushable(block, this.start, false, this.facing)) {
            if (!this.extending || !isDestroyed(block)) return false;
            this.destroyed.add(this.start);
            return true;
        }
        if (!this.addLine(this.start, this.direction)) return false;
        for (int i = 0; i < this.moved.size(); i++) {
            Pos pos = this.moved.get(i);
            if (isSticky(this.getBlock(pos)) && !this.addBranches(pos)) return false;
        }
        return true;
    }

    private boolean addLine(Pos start, int connection) {
        Block block = this.getBlock(start);
        if (this.isAir(block, start) || !this.isPushable(block, start, false, connection)
            || start.equals(this.piston)
            || this.moved.contains(start)) return true;
        int behind = 1;
        if (behind + this.moved.size() > MAX_BLOCKS) return false;
        int back = Facing.oppositeSide[this.direction];
        while (isSticky(block)) {
            Pos pos = start.move(back, behind);
            Block previous = block;
            block = this.getBlock(pos);
            if (this.isAir(block, pos) || !stick(previous, block)
                || !this.isPushable(block, pos, false, back)
                || pos.equals(this.piston)) break;
            if (++behind + this.moved.size() > MAX_BLOCKS) return false;
        }
        int added = 0;
        for (int i = behind - 1; i >= 0; i--) {
            this.moved.add(start.move(back, i));
            added++;
        }
        for (int i = 1;; i++) {
            Pos pos = start.move(this.direction, i);
            int collision = this.moved.indexOf(pos);
            if (collision >= 0) {
                this.reorder(added, collision);
                for (int j = 0; j <= collision + added; j++) {
                    Pos other = this.moved.get(j);
                    if (isSticky(this.getBlock(other)) && !this.addBranches(other)) return false;
                }
                return true;
            }
            block = this.getBlock(pos);
            if (this.isAir(block, pos)) return pos.y >= 0 && pos.y < 256;
            if (!this.isPushable(block, pos, true, this.direction) || pos.equals(this.piston)) return false;
            if (isDestroyed(block)) {
                this.destroyed.add(pos);
                return true;
            }
            if (this.moved.size() >= MAX_BLOCKS) return false;
            this.moved.add(pos);
            added++;
        }
    }

    /** What was added last moves before the line that it has met. */
    private void reorder(int added, int collision) {
        int end = this.moved.size() - added;
        List<Pos> line = new ArrayList<>(this.moved.subList(end, this.moved.size()));
        List<Pos> rest = new ArrayList<>(this.moved.subList(collision, end));
        this.moved.subList(collision, this.moved.size())
            .clear();
        this.moved.addAll(line);
        this.moved.addAll(rest);
    }

    private boolean addBranches(Pos from) {
        Block block = this.getBlock(from);
        for (int side = 0; side < 6; side++) {
            if (side >> 1 == this.direction >> 1) continue;
            Pos pos = from.move(side, 1);
            if (stick(this.getBlock(pos), block) && !this.addLine(pos, side)) return false;
        }
        return true;
    }
}
