package com.marrybye.retromcrenewed.modules.village.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

import net.minecraft.world.gen.structure.StructureBoundingBox;

/** JigsawPlacement of 26.4 for structures that do not care about the ground. {@link VillageLayout} does. */
public final class JigsawLayout {

    /** A template with its place. */
    public static final class Part {

        public final TemplatePool.Element element;
        public final int x;
        public final int y;
        public final int z;
        public final int rotation;
        public final StructureBoundingBox box;
        private final Space space;
        private final int depth;
        private final int priority;
        private final int order;

        private Part(TemplatePool.Element element, int x, int y, int z, int rotation, Space space, int depth,
            int priority, int order) {
            this.element = element;
            this.x = x;
            this.y = y;
            this.z = z;
            this.rotation = rotation;
            this.box = element.getBox(x, y, z, rotation);
            this.space = space;
            this.depth = depth;
            this.priority = priority;
            this.order = order;
        }
    }

    /** Room for templates: a box without the boxes that are already taken. */
    private static final class Space {

        private final StructureBoundingBox bounds;
        private final List<StructureBoundingBox> taken = new ArrayList<>();

        private Space(StructureBoundingBox bounds) {
            this.bounds = bounds;
        }

        private boolean fits(StructureBoundingBox box) {
            if (box.minX < this.bounds.minX || box.maxX > this.bounds.maxX
                || box.minY < this.bounds.minY
                || box.maxY > this.bounds.maxY
                || box.minZ < this.bounds.minZ
                || box.maxZ > this.bounds.maxZ) return false;
            for (StructureBoundingBox other : this.taken) if (box.intersectsWith(other)) return false;
            return true;
        }
    }

    private final Random random;
    private final int maxDepth;
    private final List<Part> parts = new ArrayList<>();
    private final PriorityQueue<Part> queue = new PriorityQueue<>(
        Comparator.<Part>comparingInt(part -> -part.priority)
            .thenComparingInt(part -> part.order));

    private JigsawLayout(Random random, int maxDepth) {
        this.random = random;
        this.maxDepth = maxDepth;
    }

    /** @param y of the lowest layer of the first template */
    public static List<Part> create(Random random, String startPool, int x, int y, int z, int maxDepth,
        int maxDistance) {
        JigsawLayout layout = new JigsawLayout(random, maxDepth);
        TemplatePool.Element start = layout.shuffle(TemplatePool.get(startPool))
            .get(0);
        int rotation = random.nextInt(4);
        StructureBoundingBox box = start.getBox(x, y, z, rotation);
        int centerX = (box.minX + box.maxX) / 2;
        int centerZ = (box.minZ + box.maxZ) / 2;
        Space space = new Space(
            new StructureBoundingBox(
                centerX - maxDistance,
                Math.max(1, y - maxDistance),
                centerZ - maxDistance,
                centerX + maxDistance,
                Math.min(255, y + maxDistance),
                centerZ + maxDistance));
        layout.add(start, x, y, z, rotation, space, 0, 0);
        while (!layout.queue.isEmpty()) layout.addChildren(layout.queue.poll());
        return layout.parts;
    }

    private void add(TemplatePool.Element element, int x, int y, int z, int rotation, Space space, int depth,
        int priority) {
        Part part = new Part(element, x, y, z, rotation, space, depth, priority, this.parts.size());
        space.taken.add(part.box);
        this.parts.add(part);
        if (depth <= this.maxDepth) this.queue.add(part);
    }

    private void addChildren(Part source) {
        Space inside = new Space(source.box);
        for (Jigsaw jigsaw : this.shuffle(source.element.getJigsaws(source.x, source.y, source.z, source.rotation))) {
            boolean isInside = source.box
                .isVecInside(jigsaw.x + jigsaw.stepX(), jigsaw.y + jigsaw.stepY(), jigsaw.z + jigsaw.stepZ());
            this.attach(source, jigsaw, isInside ? inside : source.space);
        }
    }

    private void attach(Part source, Jigsaw jigsaw, Space space) {
        TemplatePool pool = TemplatePool.get(JsonData.stripDomain(jigsaw.pool));
        List<TemplatePool.Element> choices = new ArrayList<>();
        if (source.depth != this.maxDepth) choices.addAll(this.shuffle(pool));
        choices.addAll(this.shuffle(pool.getFallback()));
        for (TemplatePool.Element element : choices) {
            if (element.isEmpty()) return;
            List<Integer> rotations = Arrays.asList(0, 1, 2, 3);
            Collections.shuffle(rotations, this.random);
            for (int rotation : rotations) {
                for (Jigsaw target : this.shuffle(element.getJigsaws(0, 0, 0, rotation))) {
                    if (!jigsaw.canAttach(target)) continue;
                    int x = jigsaw.x + jigsaw.stepX() - target.x;
                    int y = jigsaw.y + jigsaw.stepY() - target.y;
                    int z = jigsaw.z + jigsaw.stepZ() - target.z;
                    if (!space.fits(element.getBox(x, y, z, rotation))) continue;
                    this.add(element, x, y, z, rotation, space, source.depth + 1, jigsaw.placementPriority);
                    return;
                }
            }
        }
    }

    /** Every element as often as its weight, in random order. */
    private List<TemplatePool.Element> shuffle(TemplatePool pool) {
        List<TemplatePool.Element> elements = new ArrayList<>();
        for (TemplatePool.Element element : pool.elements)
            elements.addAll(Collections.nCopies(element.weight, element));
        Collections.shuffle(elements, this.random);
        return elements;
    }

    private List<Jigsaw> shuffle(List<Jigsaw> jigsaws) {
        Collections.shuffle(jigsaws, this.random);
        jigsaws.sort(Comparator.comparingInt(jigsaw -> -jigsaw.selectionPriority));
        return jigsaws;
    }
}
