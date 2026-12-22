package com.steroidsv2.client.module;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ArrayListLayoutTest {
    @Test
    public void limitsRowsToCompleteVisibleLines() {
        assertEquals(2, ArrayListLayout.visibleRows(158, 30, 9));
        assertEquals(0, ArrayListLayout.visibleRows(158, 7, 9));
        assertEquals(10, ArrayListLayout.visibleRows(10, 240, 9));
    }

    @Test
    public void textBudgetKeepsMarginsOnNarrowScreens() {
        assertEquals(32, ArrayListLayout.maximumTextWidth(40));
        assertEquals(0, ArrayListLayout.maximumTextWidth(4));
    }
}
