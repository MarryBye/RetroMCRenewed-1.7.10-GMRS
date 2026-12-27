package com.marrybye.retromcrenewed.modules.end.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.marrybye.retromcrenewed.common.world.structure.Orientation;

/** Plans an End city: EndCityPieces of 26.4. */
final class EndCityLayout {

    private static final int MAX_DEPTH = 8;
    /** Depth of pieces that nothing collides with. */
    private static final int BRIDGE_DEPTH = -1;
    /** Turn, x, y and z of the bridges around a tower. */
    private static final int[][] TOWER_BRIDGES = { { 0, 1, -1, 0 }, { 1, 6, -1, 1 }, { 3, 0, -1, 5 }, { 2, 5, -1, 6 } };
    private static final int[][] FAT_TOWER_BRIDGES = { { 0, 4, -1, 0 }, { 1, 12, -1, 4 }, { 3, 0, -1, 8 },
        { 2, 8, -1, 12 } };

    private interface Section {

        boolean generate(int depth, EndCityPiece parent, int[] offset, List<EndCityPiece> pieces);
    }

    private final Random random;
    private boolean shipCreated;

    private EndCityLayout(Random random) {
        this.random = random;
    }

    static List<EndCityPiece> create(Random random, int x, int y, int z, int rotation) {
        List<EndCityPiece> pieces = new ArrayList<>();
        EndCityLayout layout = new EndCityLayout(random);
        EndCityPiece last = new EndCityPiece("base_floor", x, y, z, rotation, true);
        pieces.add(last);
        last = add(pieces, last, "second_floor_1", rotation, false, -1, 0, -1);
        last = add(pieces, last, "third_floor_1", rotation, false, -1, 4, -1);
        last = add(pieces, last, "third_roof", rotation, true, -1, 8, -1);
        layout.addSection(layout::createTower, 1, last, null, pieces);
        return pieces;
    }

    /** The offset is in the directions of the parent. */
    private static EndCityPiece add(List<EndCityPiece> pieces, EndCityPiece parent, String template, int rotation,
        boolean overwrite, int x, int y, int z) {
        EndCityPiece piece = new EndCityPiece(
            template,
            parent.getX() + Orientation.transformX(x, z, Orientation.MIRROR_NONE, parent.getRotation()),
            parent.getY() + y,
            parent.getZ() + Orientation.transformZ(x, z, Orientation.MIRROR_NONE, parent.getRotation()),
            rotation,
            overwrite);
        pieces.add(piece);
        return piece;
    }

    /** Only keeps a section that does not run into others. */
    private boolean addSection(Section section, int depth, EndCityPiece parent, int[] offset,
        List<EndCityPiece> pieces) {
        if (depth > MAX_DEPTH) return false;
        List<EndCityPiece> children = new ArrayList<>();
        if (!section.generate(depth, parent, offset, children)) return false;
        int tag = this.random.nextInt();
        for (EndCityPiece child : children) {
            child.setDepth(tag);
            for (EndCityPiece piece : pieces) {
                if (!piece.getBoundingBox()
                    .intersectsWith(child.getBoundingBox())) continue;
                if (piece.getComponentType() != parent.getComponentType()) return false;
                break;
            }
        }
        pieces.addAll(children);
        return true;
    }

    private boolean createHouse(int depth, EndCityPiece parent, int[] offset, List<EndCityPiece> pieces) {
        int rotation = parent.getRotation();
        EndCityPiece last = add(pieces, parent, "base_floor", rotation, true, offset[0], offset[1], offset[2]);
        int floors = this.random.nextInt(3);
        if (floors == 0) {
            add(pieces, last, "base_roof", rotation, true, -1, 4, -1);
            return true;
        }
        last = add(pieces, last, "second_floor_2", rotation, false, -1, 0, -1);
        if (floors == 1) {
            last = add(pieces, last, "second_roof", rotation, false, -1, 8, -1);
        } else {
            last = add(pieces, last, "third_floor_2", rotation, false, -1, 4, -1);
            last = add(pieces, last, "third_roof", rotation, true, -1, 8, -1);
        }
        this.addSection(this::createTower, depth + 1, last, null, pieces);
        return true;
    }

    private boolean createTower(int depth, EndCityPiece parent, int[] offset, List<EndCityPiece> pieces) {
        int rotation = parent.getRotation();
        int x = 3 + this.random.nextInt(2);
        int z = 3 + this.random.nextInt(2);
        EndCityPiece last = add(pieces, parent, "tower_base", rotation, true, x, -3, z);
        last = add(pieces, last, "tower_piece", rotation, true, 0, 7, 0);
        EndCityPiece bridged = this.random.nextInt(3) == 0 ? last : null;
        int height = 1 + this.random.nextInt(3);
        for (int i = 0; i < height; i++) {
            last = add(pieces, last, "tower_piece", rotation, true, 0, 4, 0);
            if (i < height - 1 && this.random.nextBoolean()) bridged = last;
        }
        if (bridged != null) this.addBridges(TOWER_BRIDGES, depth, bridged, pieces);
        else if (depth != MAX_DEPTH - 1) return this.addSection(this::createFatTower, depth + 1, last, null, pieces);
        add(pieces, last, "tower_top", rotation, true, -1, 4, -1);
        return true;
    }

    private boolean createFatTower(int depth, EndCityPiece parent, int[] offset, List<EndCityPiece> pieces) {
        int rotation = parent.getRotation();
        EndCityPiece last = add(pieces, parent, "fat_tower_base", rotation, true, -3, 4, -3);
        last = add(pieces, last, "fat_tower_middle", rotation, true, 0, 4, 0);
        for (int i = 0; i < 2 && this.random.nextInt(3) != 0; i++) {
            last = add(pieces, last, "fat_tower_middle", rotation, true, 0, 8, 0);
            this.addBridges(FAT_TOWER_BRIDGES, depth, last, pieces);
        }
        add(pieces, last, "fat_tower_top", rotation, true, -2, 8, -2);
        return true;
    }

    private void addBridges(int[][] bridges, int depth, EndCityPiece tower, List<EndCityPiece> pieces) {
        for (int[] bridge : bridges) {
            if (!this.random.nextBoolean()) continue;
            int rotation = tower.getRotation() + bridge[0] & 3;
            EndCityPiece start = add(pieces, tower, "bridge_end", rotation, true, bridge[1], bridge[2], bridge[3]);
            this.addSection(this::createBridge, depth + 1, start, null, pieces);
        }
    }

    private boolean createBridge(int depth, EndCityPiece parent, int[] offset, List<EndCityPiece> pieces) {
        int rotation = parent.getRotation();
        int length = this.random.nextInt(4) + 1;
        EndCityPiece last = add(pieces, parent, "bridge_piece", rotation, true, 0, 0, -4);
        last.setDepth(BRIDGE_DEPTH);
        int nextY = 0;
        for (int i = 0; i < length; i++) {
            if (this.random.nextBoolean()) {
                last = add(pieces, last, "bridge_piece", rotation, true, 0, nextY, -4);
                nextY = 0;
                continue;
            }
            last = this.random.nextBoolean() ? add(pieces, last, "bridge_steep_stairs", rotation, true, 0, nextY, -4)
                : add(pieces, last, "bridge_gentle_stairs", rotation, true, 0, nextY, -8);
            nextY = 4;
        }
        if (!this.shipCreated && this.random.nextInt(10 - depth) == 0) {
            int x = -8 + this.random.nextInt(8);
            int z = -70 + this.random.nextInt(10);
            add(pieces, last, "ship", rotation, true, x, nextY, z);
            this.shipCreated = true;
        } else if (!this.addSection(this::createHouse, depth + 1, last, new int[] { -3, nextY + 1, -11 }, pieces))
            return false;
        last = add(pieces, last, "bridge_end", rotation + 2 & 3, true, 4, nextY, 0);
        last.setDepth(BRIDGE_DEPTH);
        return true;
    }
}
