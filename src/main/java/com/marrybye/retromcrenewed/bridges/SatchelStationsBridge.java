package com.marrybye.retromcrenewed.bridges;

import com.marrybye.retromcrenewed.modules.accessories.SatchelStations;
import com.marrybye.retromcrenewed.modules.workstations.PocketStation;

/** The crafting table, the sawmill and the stonecutter can be built into a satchel. */
public final class SatchelStationsBridge implements IBridge {

    @Override
    public void connect() {
        PocketStation.setAccess((player, station) -> SatchelStations.isWorn(player, station.getName()));
        for (PocketStation station : PocketStation.values()) {
            if (station.getBlock() != null) SatchelStations.add(station.getName(), station.getBlock(), station::open);
        }
    }
}
