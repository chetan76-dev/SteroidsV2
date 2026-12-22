package com.steroidsv2.client.module;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CoordinatesLayoutTest {
    @Test
    public void smallViewportOnlyShowsCompleteLines() {
        assertEquals(2, CoordinatesLayout.visibleLineCount(4, 30, 9));
        assertEquals(0, CoordinatesLayout.visibleLineCount(4, 8, 9));
        assertEquals(4, CoordinatesLayout.visibleLineCount(4, 60, 9));
    }

    @Test
    public void textBudgetKeepsHorizontalMarginsAndNeverGoesNegative() {
        assertEquals(32, CoordinatesLayout.maximumTextWidth(40));
        assertEquals(0, CoordinatesLayout.maximumTextWidth(4));
    }
}
