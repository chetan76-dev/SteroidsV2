package com.steroidsv2.client.module;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AntiFireballModuleTest {
    @Test
    public void zeroDelayMeansNoCooldownTicks() {
        assertEquals(0, AntiFireballModule.cooldownTicksForDelay(0.0D));
    }

    @Test
    public void positiveDelayPreservesConfiguredTickCount() {
        assertEquals(2, AntiFireballModule.cooldownTicksForDelay(2.0D));
    }
}
