package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class NumbersTest {

    @Test
    public void rangesOfOneNumberAreThatNumber() {
        assertEquals("3", Numbers.range(3, 3));
        assertEquals("0-2", Numbers.range(0, 2));
    }

    @Test
    public void smallChancesKeepTheirDigits() {
        assertEquals("100%", Numbers.percent(1));
        assertEquals("50%", Numbers.percent(0.5D));
        assertEquals("10%", Numbers.percent(0.1D));
        assertEquals("8.5%", Numbers.percent(0.085D));
        assertEquals("2.5%", Numbers.percent(0.025D));
        assertEquals("5%", Numbers.percent(0.05D));
        assertEquals("0.02%", Numbers.percent(0.0002D));
    }

    @Test
    public void countsLoseUselessZeros() {
        assertEquals("20", Numbers.count(20));
        assertEquals("5.5", Numbers.count(5.5D));
        assertEquals("1", Numbers.count(1));
    }
}
