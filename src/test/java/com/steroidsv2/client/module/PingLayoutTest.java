package com.steroidsv2.client.module;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class PingLayoutTest {
    @Test
    public void textBudgetLeavesAHorizontalMargin() {
        assertEquals(92, PingLayout.maximumTextWidth(100));
        assertEquals(0, PingLayout.maximumTextWidth(4));
    }

    @Test
    public void requestedPositionClampsToScreenAndAllowsRightAlignedLongText() {
        PingLayout.Position position = PingLayout.position(100, 60, 500, 500, 40, 9);
        assertEquals(56, position.x);
        assertEquals(51, position.y);

        PingLayout.Position longText = PingLayout.position(100, 60, 500, 0, 92, 9);
        assertEquals(4, longText.x);
        assertEquals(0, longText.y);
        assertTrue(longText.x + 92 <= 100);
    }
}
