package com.steroidsv2.client.module;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class KeystrokesLayoutTest {
    @Test
    public void largerScaleChangesKeyBoundsWithinNormalViewport() {
        List<KeystrokesLayout.Rect> small = KeystrokesLayout.keys(800, 400, 0.5D);
        List<KeystrokesLayout.Rect> large = KeystrokesLayout.keys(800, 400, 2.0D);

        assertEquals(5, small.size());
        assertEquals(5, large.size());
        assertEquals(16, small.get(0).width);
        assertEquals(48, large.get(0).width);
        assertEquals(150, large.get(4).width);
        assertAllInside(800, 400, small);
        assertAllInside(800, 400, large);
    }

    @Test
    public void maximumScaleIsReducedToFitSmallScaledResolution() {
        List<KeystrokesLayout.Rect> keys = KeystrokesLayout.keys(80, 70, 2.0D);

        assertEquals(5, keys.size());
        assertEquals(17, keys.get(0).width);
        assertAllInside(80, 70, keys);
    }

    private static void assertAllInside(int width, int height, List<KeystrokesLayout.Rect> keys) {
        for (KeystrokesLayout.Rect key : keys) {
            assertTrue(key.x >= 0);
            assertTrue(key.y >= 0);
            assertTrue(key.right() <= width);
            assertTrue(key.bottom() <= height);
        }
    }
}
