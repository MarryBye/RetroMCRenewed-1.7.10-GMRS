package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api;

import java.awt.Rectangle;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;

public class TaggedInventoryArea {

    public String tagName;
    public Set<Integer> slots = new HashSet<>();
    private final Container container;

    public TaggedInventoryArea(String name, int first, int last, Container container) {
        this.tagName = name;
        this.container = container;
        for (int slot = first; slot <= last; slot++) this.slots.add(slot);
    }

    public TaggedInventoryArea(InventoryBasic inventory) {
        this(inventory.getInventoryName(), 0, inventory.getSizeInventory() - 1, null);
    }

    public Container getContainer() {
        return this.container;
    }

    /** Only so that nobody misses it: EMI has no use for the place. */
    public Rectangle getBounds() {
        return new Rectangle();
    }
}
