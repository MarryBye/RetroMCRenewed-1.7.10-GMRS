package com.marrybye.retromcrenewed.modules.camps;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class CampsConfig {

    public static final OptionFile FILE = new OptionFile("camps", CampsConfig.class);

    @Option(comment = "Abandoned camps in new chunks of forests, taigas, jungles, savannas and swamps.")
    public static boolean generateCamps = true;

    @Option(
        comment = "Maps to end cities, bastions and fortresses in the chests of strongholds, end cities, fortresses, bastions and ruined portals. 26.4 has no such maps. A change needs a restart.")
    public static boolean dimensionMaps = true;

    private CampsConfig() {}
}
