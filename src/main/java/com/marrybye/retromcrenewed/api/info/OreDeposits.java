package com.marrybye.retromcrenewed.api.info;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.item.ItemStack;

/** Where ores lie in the ground. */
public final class OreDeposits {

    private static final List<Supplier<? extends Collection<OreDeposit>>> SOURCES = new ArrayList<>();
    private static final List<Function<OreDeposit, List<ItemStack>>> CHANGES = new ArrayList<>();

    private OreDeposits() {}

    public static void add(OreDeposit deposit) {
        add(() -> Collections.singletonList(deposit));
    }

    /** For deposits that depend on options: it is asked again each time. */
    public static void add(Supplier<? extends Collection<OreDeposit>> source) {
        SOURCES.add(source);
    }

    /**
     * For generators that put other blocks where an ore would be.
     *
     * @param change the blocks that are there instead of the first one, an empty list if nothing is, null if it stays
     */
    public static void addChange(Function<OreDeposit, List<ItemStack>> change) {
        CHANGES.add(change);
    }

    /** All deposits as they are in the world, after the changes. */
    public static List<OreDeposit> getAll() {
        List<OreDeposit> all = new ArrayList<>();
        for (Supplier<? extends Collection<OreDeposit>> source : SOURCES) {
            for (OreDeposit deposit : source.get()) {
                OreDeposit changed = change(deposit);
                if (!changed.getBlocks()
                    .isEmpty()) all.add(changed);
            }
        }
        return all;
    }

    private static OreDeposit change(OreDeposit deposit) {
        for (Function<OreDeposit, List<ItemStack>> change : CHANGES) {
            if (deposit.getBlocks()
                .isEmpty()) return deposit;
            List<ItemStack> blocks = change.apply(deposit);
            if (blocks != null) deposit = deposit.withBlocks(blocks);
        }
        return deposit;
    }
}
