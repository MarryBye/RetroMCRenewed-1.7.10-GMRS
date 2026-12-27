package com.marrybye.retromcrenewed.common.slots;

import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.item.IStorageItem;

/**
 * Declarative specification for a storage trinket (quiver, pouch, satchel, or any future storage accessory). Register
 * via {@link StorageTrinkets#register(StorageSpec)} to automatically obtain an inventory switcher button, configurable
 * slot/item limits, progressive quiver-style slot growth, item filtering, and automatic pickup routing without
 * duplicating boilerplate.
 */
public final class StorageSpec {

    private final String id;
    private final String labelKey;
    private final Supplier<ItemStack> defaultIcon;
    private final boolean useDefaultIconWhenEquipped;
    private final Predicate<ItemStack> matcher;
    private final Predicate<ItemStack> itemFilter;
    private final Predicate<ItemStack> specificFilter;
    private final int stowPriority;
    private final ToIntFunction<ItemStack> slotLimit;
    private final ToIntFunction<ItemStack> itemLimit;
    private final ToIntFunction<ItemStack> columns;
    private final boolean progressiveSlots;
    private final boolean autoPickupPartial;
    private final boolean autoPickupOverflow;

    private StorageSpec(Builder b) {
        this.id = b.id;
        this.labelKey = b.labelKey;
        this.defaultIcon = b.defaultIcon;
        this.useDefaultIconWhenEquipped = b.useDefaultIconWhenEquipped;
        this.matcher = b.matcher;
        this.itemFilter = b.itemFilter;
        this.specificFilter = b.specificFilter;
        this.stowPriority = b.stowPriority;
        this.slotLimit = b.slotLimit;
        this.itemLimit = b.itemLimit;
        this.columns = b.columns;
        this.progressiveSlots = b.progressiveSlots;
        this.autoPickupPartial = b.autoPickupPartial;
        this.autoPickupOverflow = b.autoPickupOverflow;
    }

    public static Builder builder(String id) {
        return new Builder(id);
    }

    public String id() {
        return this.id;
    }

    public String labelKey() {
        return this.labelKey;
    }

    public ItemStack defaultIcon() {
        return this.defaultIcon == null ? null : this.defaultIcon.get();
    }

    public boolean useDefaultIconWhenEquipped() {
        return this.useDefaultIconWhenEquipped;
    }

    public boolean matches(ItemStack stack) {
        return stack != null && this.matcher.test(stack);
    }

    public boolean acceptsItem(ItemStack candidate) {
        return candidate != null && this.itemFilter.test(candidate);
    }

    /** True when this storage specifically targets {@code candidate} (e.g. arrows for a quiver). */
    public boolean isSpecificFor(ItemStack candidate) {
        return candidate != null && this.specificFilter != null && this.specificFilter.test(candidate);
    }

    /** Manual Smart Stow priority (higher = preferred first; specialized matches always beat general storages). */
    public int stowPriority() {
        return this.stowPriority;
    }

    public int slotLimit(ItemStack holder) {
        return Math.max(1, this.slotLimit.applyAsInt(holder));
    }

    /** Returns maximum total item count allowed inside this storage, or {@code -1} if unlimited. */
    public int itemLimit(ItemStack holder) {
        return this.itemLimit.applyAsInt(holder);
    }

    public int columns(ItemStack holder) {
        return Math.max(1, Math.min(9, this.columns.applyAsInt(holder)));
    }

    /** True if slots grow dynamically (+1 empty slot as items are inserted, quiver-style) up to {@link #slotLimit}. */
    public boolean progressiveSlots() {
        return this.progressiveSlots;
    }

    public boolean autoPickupPartial() {
        return this.autoPickupPartial;
    }

    public boolean autoPickupOverflow() {
        return this.autoPickupOverflow;
    }

    /** Computes visible slot count for progressive (quiver-style) vs fixed-capacity storage trinkets. */
    public int visibleSlotCount(ItemStack holder, int occupiedSlots, int totalItems) {
        int maxSlots = slotLimit(holder);
        if (!this.progressiveSlots) return maxSlots;
        int limit = itemLimit(holder);
        boolean atItemCap = limit > 0 && totalItems >= limit;
        if (atItemCap) return Math.max(1, Math.min(maxSlots, occupiedSlots));
        return Math.max(1, Math.min(maxSlots, occupiedSlots + 1));
    }

    /** Remaining item capacity honoring {@link #itemLimit} (returns {@code Integer.MAX_VALUE} if unlimited). */
    public int remainingItemCapacity(ItemStack holder, int currentTotalItems) {
        int limit = itemLimit(holder);
        if (limit <= 0) return Integer.MAX_VALUE;
        return Math.max(0, limit - currentTotalItems);
    }

    public static final class Builder {

        private final String id;
        private String labelKey = "";
        private Supplier<ItemStack> defaultIcon = () -> null;
        private boolean useDefaultIconWhenEquipped;
        private Predicate<ItemStack> matcher = s -> false;
        private Predicate<ItemStack> itemFilter = s -> !IStorageItem.isStorage(s);
        private Predicate<ItemStack> specificFilter;
        private int stowPriority;
        private ToIntFunction<ItemStack> slotLimit = s -> 9;
        private ToIntFunction<ItemStack> itemLimit = s -> -1;
        private ToIntFunction<ItemStack> columns = s -> 9;
        private boolean progressiveSlots;
        private boolean autoPickupPartial;
        private boolean autoPickupOverflow;

        private Builder(String id) {
            this.id = id;
        }

        public Builder labelKey(String key) {
            this.labelKey = key == null ? "" : key;
            return this;
        }

        public Builder defaultIcon(Supplier<ItemStack> icon) {
            this.defaultIcon = icon;
            return this;
        }

        public Builder useDefaultIconWhenEquipped(boolean value) {
            this.useDefaultIconWhenEquipped = value;
            return this;
        }

        public Builder matcher(Predicate<ItemStack> matcher) {
            this.matcher = matcher;
            return this;
        }

        public Builder itemFilter(Predicate<ItemStack> filter) {
            this.itemFilter = filter;
            return this;
        }

        public Builder specificFilter(Predicate<ItemStack> specific) {
            this.specificFilter = specific;
            return this;
        }

        public Builder stowPriority(int priority) {
            this.stowPriority = priority;
            return this;
        }

        public Builder slotLimit(ToIntFunction<ItemStack> limit) {
            this.slotLimit = limit;
            return this;
        }

        public Builder slotLimit(int fixedSlots) {
            this.slotLimit = s -> fixedSlots;
            return this;
        }

        public Builder itemLimit(ToIntFunction<ItemStack> limit) {
            this.itemLimit = limit;
            return this;
        }

        public Builder itemLimit(int fixedItemLimit) {
            this.itemLimit = s -> fixedItemLimit;
            return this;
        }

        public Builder columns(ToIntFunction<ItemStack> cols) {
            this.columns = cols;
            return this;
        }

        public Builder columns(int fixedColumns) {
            this.columns = s -> fixedColumns;
            return this;
        }

        public Builder progressiveSlots(boolean progressive) {
            this.progressiveSlots = progressive;
            return this;
        }

        public Builder autoPickup(boolean partial, boolean overflow) {
            this.autoPickupPartial = partial;
            this.autoPickupOverflow = overflow;
            return this;
        }

        public StorageSpec build() {
            return new StorageSpec(this);
        }
    }
}
