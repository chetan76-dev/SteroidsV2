package com.steroidsv2.client.module;

import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;

public class NullMoveModuleTest {
    @Test
    public void opposingInputsKeepMostRecentlyPreferredFirstDirection() {
        assertArrayEquals(new boolean[]{true, false}, NullMoveModule.resolvePair(true, true, true));
    }

    @Test
    public void opposingInputsKeepMostRecentlyPreferredSecondDirection() {
        assertArrayEquals(new boolean[]{false, true}, NullMoveModule.resolvePair(true, true, false));
    }

    @Test
    public void nonOpposingInputsArePreserved() {
        assertArrayEquals(new boolean[]{true, false}, NullMoveModule.resolvePair(true, false, false));
        assertArrayEquals(new boolean[]{false, true}, NullMoveModule.resolvePair(false, true, true));
        assertArrayEquals(new boolean[]{false, false}, NullMoveModule.resolvePair(false, false, true));
    }
}
