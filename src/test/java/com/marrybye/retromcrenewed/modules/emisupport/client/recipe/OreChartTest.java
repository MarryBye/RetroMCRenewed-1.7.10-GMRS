package com.marrybye.retromcrenewed.modules.emisupport.client.recipe;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class OreChartTest {

    private static double[] peak(int middle, int reach) {
        double[] density = new double[256];
        for (int y = 0; y < density.length; y++) density[y] = Math.max(0, 1 - Math.abs(y - middle) / (double) reach);
        return density;
    }

    @Test
    public void theBestHeightIsTheTop() {
        OreChart chart = new OreChart(peak(40, 20), 160);
        assertEquals(40, chart.best);
        assertEquals(21, chart.min);
        assertEquals(59, chart.max);
        assertTrue(chart.goodMin > 35 && chart.goodMax < 45);
        assertTrue(chart.getY(chart.getX(40)) < chart.getY(chart.getX(30)));
    }

    @Test
    public void anEvenOreIsGoodEverywhere() {
        double[] density = new double[256];
        for (int y = 5; y <= 60; y++) density[y] = 2;
        OreChart chart = new OreChart(density, 160);
        assertEquals(5, chart.goodMin);
        assertEquals(60, chart.goodMax);
    }

    @Test
    public void theMouseFindsTheHeightThatIsDrawnThere() {
        OreChart chart = new OreChart(peak(12, 12), 160);
        for (int height = chart.min; height <= chart.max; height++)
            assertEquals(height, chart.getHeight(chart.getX(height)));
    }

    @Test
    public void nothingAtAllIsNoError() {
        OreChart chart = new OreChart(new double[256], 160);
        assertEquals(0, chart.getShare(10), 0);
    }
}
