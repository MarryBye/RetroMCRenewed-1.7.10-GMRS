package com.marrybye.retromcrenewed.modules.commands.nbt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.modules.commands.Errors;

/** A path in NBT such as Items[0].tag or Pos[], with everything that /data does there: NbtPath in 26.4. */
public final class NbtPath {

    private static final int MAX_DEPTH = 512;

    public static final SimpleCommandExceptionType ERROR_TOO_DEEP = Errors.simple("arguments.nbtpath.too_deep");
    private static final SimpleCommandExceptionType ERROR_INVALID_NODE = Errors
        .simple("arguments.nbtpath.node.invalid");
    private static final DynamicCommandExceptionType ERROR_NOTHING_FOUND = Errors
        .dynamic("arguments.nbtpath.nothing_found");
    private static final DynamicCommandExceptionType ERROR_EXPECTED_LIST = Errors
        .dynamic("commands.data.modify.expected_list");
    private static final DynamicCommandExceptionType ERROR_INVALID_INDEX = Errors
        .dynamic("commands.data.modify.invalid_index");

    /**
     * One step of the path. It names a child of a compound, elements of a list or the root itself; a pattern filters
     * what it finds.
     */
    private static final class Node {

        private final String name;
        private final Integer index;
        private final NBTTagCompound pattern;
        private final boolean list;
        private int end;

        Node(String name, Integer index, NBTTagCompound pattern, boolean list) {
            this.name = name;
            this.index = index;
            this.pattern = pattern;
            this.list = list;
        }

        boolean isRoot() {
            return this.name == null && !this.list;
        }

        boolean fits(NBTBase value) {
            return value != null && (this.pattern == null || NbtTools.matches(this.pattern, value));
        }

        NBTBase createParent() {
            return this.list ? new NBTTagList() : new NBTTagCompound();
        }

        /** Positions of the elements that this node means. */
        List<Integer> find(NBTTagList parent) {
            List<Integer> result = new ArrayList<>();
            int size = parent.tagCount();
            if (this.index != null) {
                int actual = this.index < 0 ? size + this.index : this.index;
                if (actual >= 0 && actual < size) result.add(actual);
                return result;
            }
            List<NBTBase> elements = NbtTools.elements(parent);
            for (int i = 0; i < size; i++) if (fits(elements.get(i))) result.add(i);
            return result;
        }

        void get(NBTBase parent, List<NBTBase> output) {
            if (isRoot()) {
                if (fits(parent)) output.add(parent);
            } else if (this.list) {
                if (!(parent instanceof NBTTagList elements)) return;
                for (int i : find(elements)) output.add(
                    NbtTools.elements(elements)
                        .get(i));
            } else if (parent instanceof NBTTagCompound compound && fits(compound.getTag(this.name)))
                output.add(compound.getTag(this.name));
        }

        void getOrCreate(NBTBase parent, Supplier<NBTBase> child, List<NBTBase> output) {
            int before = output.size();
            get(parent, output);
            if (output.size() > before || isRoot() || this.index != null) return;
            NBTBase created = this.pattern != null ? this.pattern.copy() : child.get();
            if (this.list) {
                if (!(parent instanceof NBTTagList elements)) return;
                if (this.pattern == null && elements.tagCount() > 0) return;
                if (NbtTools.insert(elements, elements.tagCount(), created)) output.add(created);
            } else if (parent instanceof NBTTagCompound compound && !compound.hasKey(this.name)) {
                compound.setTag(this.name, created);
                output.add(created);
            }
        }

        int set(NBTBase parent, NBTBase value) {
            if (this.list) {
                if (!(parent instanceof NBTTagList elements)) return 0;
                if (elements.tagCount() == 0)
                    return this.index == null && NbtTools.insert(elements, 0, value.copy()) ? 1 : 0;
                List<Integer> places = find(elements);
                // All elements at once may become another type.
                if (places.size() == elements.tagCount()) {
                    int changed = 0;
                    for (NBTBase old : NbtTools.elements(elements)) if (!old.equals(value)) changed++;
                    if (changed == 0) return 0;
                    NbtTools.clear(elements);
                    for (int i = 0; i < places.size(); i++) NbtTools.insert(elements, i, value.copy());
                    return changed;
                }
                int changed = 0;
                for (int i : places) {
                    NBTBase old = NbtTools.elements(elements)
                        .get(i);
                    if (old.getId() != value.getId() || old.equals(value)) continue;
                    NbtTools.elements(elements)
                        .set(i, value.copy());
                    changed++;
                }
                return changed;
            }
            if (isRoot() || !(parent instanceof NBTTagCompound compound)) return 0;
            NBTBase old = compound.getTag(this.name);
            if (this.pattern != null && !fits(old) || value.equals(old)) return 0;
            compound.setTag(this.name, value.copy());
            return 1;
        }

        int remove(NBTBase parent) {
            if (this.list) {
                if (!(parent instanceof NBTTagList elements)) return 0;
                List<Integer> places = find(elements);
                for (int i = places.size() - 1; i >= 0; i--) elements.removeTag(places.get(i));
                return places.size();
            }
            if (isRoot() || !(parent instanceof NBTTagCompound compound) || !fits(compound.getTag(this.name))) return 0;
            compound.removeTag(this.name);
            return 1;
        }
    }

    private final String text;
    private final List<Node> nodes;

    private NbtPath(String text, List<Node> nodes) {
        this.text = text;
        this.nodes = nodes;
    }

    public static NbtPath parse(StringReader reader) throws CommandSyntaxException {
        List<Node> nodes = new ArrayList<>();
        int start = reader.getCursor();
        while (reader.canRead() && reader.peek() != ' ') {
            Node node = parseNode(reader, nodes.isEmpty());
            node.end = reader.getCursor() - start;
            nodes.add(node);
            if (reader.canRead()) {
                char next = reader.peek();
                if (next != ' ' && next != '[' && next != '{') reader.expect('.');
            }
        }
        return new NbtPath(
            reader.getString()
                .substring(start, reader.getCursor()),
            nodes);
    }

    private static Node parseNode(StringReader reader, boolean first) throws CommandSyntaxException {
        char next = reader.peek();
        if (next == '"' || next == '\'') return readChild(reader, reader.readString());
        if (next == '{') {
            if (!first) throw ERROR_INVALID_NODE.createWithContext(reader);
            return new Node(null, null, new SnbtReader(reader).readCompound(), false);
        }
        if (next != '[') return readChild(reader, readName(reader));
        reader.skip();
        if (reader.canRead() && reader.peek() == '{') {
            NBTTagCompound pattern = new SnbtReader(reader).readCompound();
            reader.expect(']');
            return new Node(null, null, pattern, true);
        }
        if (reader.canRead() && reader.peek() == ']') {
            reader.skip();
            return new Node(null, null, null, true);
        }
        int index = reader.readInt();
        reader.expect(']');
        return new Node(null, index, null, true);
    }

    private static Node readChild(StringReader reader, String name) throws CommandSyntaxException {
        if (name.isEmpty()) throw ERROR_INVALID_NODE.createWithContext(reader);
        NBTTagCompound pattern = reader.canRead() && reader.peek() == '{' ? new SnbtReader(reader).readCompound()
            : null;
        return new Node(name, null, pattern, false);
    }

    private static String readName(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        while (reader.canRead() && " \"'[].{}".indexOf(reader.peek()) < 0) reader.skip();
        if (reader.getCursor() == start) throw ERROR_INVALID_NODE.createWithContext(reader);
        return reader.getString()
            .substring(start, reader.getCursor());
    }

    private CommandSyntaxException notFound(Node node) {
        return ERROR_NOTHING_FOUND.create(this.text.substring(0, node.end));
    }

    private Node last() {
        return this.nodes.get(this.nodes.size() - 1);
    }

    public List<NBTBase> get(NBTBase root) throws CommandSyntaxException {
        List<NBTBase> current = Collections.singletonList(root);
        for (Node node : this.nodes) {
            List<NBTBase> next = new ArrayList<>();
            for (NBTBase parent : current) node.get(parent, next);
            if (next.isEmpty()) throw notFound(node);
            current = next;
        }
        return current;
    }

    public int count(NBTBase root) {
        try {
            return get(root).size();
        } catch (CommandSyntaxException e) {
            return 0;
        }
    }

    private List<NBTBase> getOrCreateParents(NBTBase root) throws CommandSyntaxException {
        List<NBTBase> current = Collections.singletonList(root);
        for (int i = 0; i < this.nodes.size() - 1; i++) {
            List<NBTBase> next = new ArrayList<>();
            for (NBTBase parent : current) this.nodes.get(i)
                .getOrCreate(parent, this.nodes.get(i + 1)::createParent, next);
            if (next.isEmpty()) throw notFound(this.nodes.get(i));
            current = next;
        }
        return current;
    }

    public List<NBTBase> getOrCreate(NBTBase root, Supplier<NBTBase> value) throws CommandSyntaxException {
        List<NBTBase> result = new ArrayList<>();
        for (NBTBase parent : getOrCreateParents(root)) last().getOrCreate(parent, value, result);
        return result;
    }

    public int set(NBTBase root, NBTBase value) throws CommandSyntaxException {
        if (isTooDeep(value, this.nodes.size())) throw ERROR_TOO_DEEP.create();
        int changed = 0;
        for (NBTBase parent : getOrCreateParents(root)) changed += last().set(parent, value);
        return changed;
    }

    public int insert(int index, NBTBase root, List<NBTBase> values) throws CommandSyntaxException {
        for (NBTBase value : values) if (isTooDeep(value, this.nodes.size())) throw ERROR_TOO_DEEP.create();
        int changed = 0;
        for (NBTBase target : getOrCreate(root, NBTTagList::new)) {
            if (!(target instanceof NBTTagList list)) throw ERROR_EXPECTED_LIST.create(NbtText.plain(target));
            boolean modified = false;
            int place = index < 0 ? list.tagCount() + index + 1 : index;
            for (NBTBase value : values) {
                if (place < 0 || place > list.tagCount()) throw ERROR_INVALID_INDEX.create(place);
                if (NbtTools.insert(list, place, value.copy())) {
                    place++;
                    modified = true;
                }
            }
            if (modified) changed++;
        }
        return changed;
    }

    public int remove(NBTBase root) {
        List<NBTBase> current = Collections.singletonList(root);
        for (int i = 0; i < this.nodes.size() - 1; i++) {
            List<NBTBase> next = new ArrayList<>();
            for (NBTBase parent : current) this.nodes.get(i)
                .get(parent, next);
            current = next;
        }
        int removed = 0;
        for (NBTBase parent : current) removed += last().remove(parent);
        return removed;
    }

    public static boolean isTooDeep(NBTBase value, int depth) {
        if (depth >= MAX_DEPTH) return true;
        if (value instanceof NBTTagCompound compound) {
            for (String key : NbtTools.keys(compound)) if (isTooDeep(compound.getTag(key), depth + 1)) return true;
        } else if (value instanceof NBTTagList list) {
            for (NBTBase element : NbtTools.elements(list)) if (isTooDeep(element, depth + 1)) return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return this.text;
    }
}
