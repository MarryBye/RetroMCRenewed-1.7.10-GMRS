package com.marrybye.retromcrenewed.modules.workstations.anvil;

/** The container of the anvil. It stays that of the game, because other mods look for it. */
public interface IAnvil {

    /** What it is about to do; never null. */
    AnvilWork workstations$getWork();

    /** @param points of the kit that are to be used, 0 for all that are useful */
    void workstations$choosePoints(int points);

    int workstations$getChosenPoints();

    /** The block, as x, y and z. */
    int[] workstations$getPlace();
}
