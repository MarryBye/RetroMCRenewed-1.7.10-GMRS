package com.marrybye.retromcrenewed.modules.emi.client.util;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;

/** A map whose stacks are the same if a comparison says so, instead of their own {@code equals}. */
public final class StackMap<V> extends AbstractMap<EmiStack, V> {

    /** What makes two stacks the same. */
    public interface Strategy {

        boolean equals(EmiStack a, EmiStack b);

        int hashCode(EmiStack stack);
    }

    private static final class Key {

        private final EmiStack stack;
        private final Strategy strategy;
        private final int hash;

        private Key(EmiStack stack, Strategy strategy) {
            this.stack = stack;
            this.strategy = strategy;
            this.hash = strategy.hashCode(stack);
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Key key && key.hash == this.hash && this.strategy.equals(this.stack, key.stack);
        }

        @Override
        public int hashCode() {
            return this.hash;
        }
    }

    private final Strategy strategy;
    private final Map<Key, V> map = new HashMap<>();

    public StackMap(Strategy strategy) {
        this.strategy = strategy;
    }

    private Key key(Object stack) {
        return new Key((EmiStack) stack, this.strategy);
    }

    @Override
    public V put(EmiStack stack, V value) {
        return this.map.put(key(stack), value);
    }

    @Override
    public V get(Object stack) {
        return stack instanceof EmiStack ? this.map.get(key(stack)) : null;
    }

    @Override
    public boolean containsKey(Object stack) {
        return stack instanceof EmiStack && this.map.containsKey(key(stack));
    }

    @Override
    public V remove(Object stack) {
        return stack instanceof EmiStack ? this.map.remove(key(stack)) : null;
    }

    @Override
    public void clear() {
        this.map.clear();
    }

    @Override
    public Set<Entry<EmiStack, V>> entrySet() {
        return new AbstractSet<Entry<EmiStack, V>>() {

            @Override
            public Iterator<Entry<EmiStack, V>> iterator() {
                Iterator<Entry<Key, V>> entries = StackMap.this.map.entrySet()
                    .iterator();
                return new Iterator<Entry<EmiStack, V>>() {

                    @Override
                    public boolean hasNext() {
                        return entries.hasNext();
                    }

                    @Override
                    public Entry<EmiStack, V> next() {
                        Entry<Key, V> entry = entries.next();
                        return new SimpleImmutableEntry<>(entry.getKey().stack, entry.getValue());
                    }

                    @Override
                    public void remove() {
                        entries.remove();
                    }
                };
            }

            @Override
            public int size() {
                return StackMap.this.map.size();
            }
        };
    }
}
