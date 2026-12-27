package com.marrybye.retromcrenewed.modules.nether.world.structure;

import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.world.structure.Orientation;
import com.marrybye.retromcrenewed.modules.village.world.StructureTemplate;
import com.marrybye.retromcrenewed.modules.village.world.TemplateBlock;

/** A template that is small enough to be built at once, turned and mirrored. */
final class PlacedTemplate {

    @FunctionalInterface
    interface Visitor {

        void visit(int x, int y, int z, StructureTemplate.Entry entry);
    }

    private final StructureTemplate template;
    private final int mirror;
    private final int rotation;
    final int sizeX;
    final int sizeY;
    final int sizeZ;
    int minX;
    int minY;
    int minZ;

    PlacedTemplate(String name, int mirror, int rotation) {
        this.template = StructureTemplate.get(name);
        this.mirror = mirror;
        this.rotation = rotation;
        boolean turned = (rotation & 1) == 1;
        this.sizeX = turned ? this.template.sizeZ : this.template.sizeX;
        this.sizeY = this.template.sizeY;
        this.sizeZ = turned ? this.template.sizeX : this.template.sizeZ;
    }

    int maxX() {
        return this.minX + this.sizeX - 1;
    }

    int maxY() {
        return this.minY + this.sizeY - 1;
    }

    int maxZ() {
        return this.minZ + this.sizeZ - 1;
    }

    void forEach(Visitor visitor) {
        int cornerX = this.template.sizeX - 1;
        int cornerZ = this.template.sizeZ - 1;
        int startX = Math.min(0, Orientation.transformX(cornerX, cornerZ, this.mirror, this.rotation));
        int startZ = Math.min(0, Orientation.transformZ(cornerX, cornerZ, this.mirror, this.rotation));
        for (StructureTemplate.Entry entry : this.template.entries) visitor.visit(
            this.minX - startX + Orientation.transformX(entry.x, entry.z, this.mirror, this.rotation),
            this.minY + entry.y,
            this.minZ - startZ + Orientation.transformZ(entry.x, entry.z, this.mirror, this.rotation),
            entry);
    }

    void place(World world, int x, int y, int z, TemplateBlock block) {
        world.restoringBlockSnapshots = true;
        try {
            // Without drops of blocks that have no support yet.
            block.place(world, x, y, z, this.mirror, this.rotation, null);
        } finally {
            world.restoringBlockSnapshots = false;
        }
    }
}
