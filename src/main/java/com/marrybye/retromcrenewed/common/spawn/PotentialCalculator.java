package com.marrybye.retromcrenewed.common.spawn;

import java.util.ArrayList;
import java.util.List;

/** PotentialCalculator: mobs with a charge keep others of the same biome at a distance. */
final class PotentialCalculator {

    private final List<double[]> charges = new ArrayList<>();

    void addCharge(int x, int y, int z, double charge) {
        if (charge != 0) this.charges.add(new double[] { x, y, z, charge });
    }

    double getEnergyChange(int x, int y, int z, double charge) {
        if (charge == 0) return 0;
        double change = 0;
        for (double[] point : this.charges) {
            double dx = point[0] - x;
            double dy = point[1] - y;
            double dz = point[2] - z;
            double distance = dx * dx + dy * dy + dz * dz;
            change += distance == 0 ? Double.POSITIVE_INFINITY : point[3] / Math.sqrt(distance);
        }
        return change * charge;
    }
}
