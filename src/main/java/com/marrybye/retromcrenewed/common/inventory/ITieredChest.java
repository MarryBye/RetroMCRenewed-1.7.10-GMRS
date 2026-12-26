package com.marrybye.retromcrenewed.common.inventory;

/** An entity whose chest can become larger: a boat or a minecart. */
public interface ITieredChest {

    /** Null for a chest of wood. */
    ChestTier getChestTier();

    /** Keeps what is in the chest. The new tier is never smaller. */
    void setChestTier(ChestTier tier);
}
