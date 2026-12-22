package com.steroidsv2.client.module;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;

public class CrosshairGeometryTest {
    @Test
    public void armsKeepConfiguredSizeThicknessAndGapAroundCenter() {
        int centerX = 100;
        int centerY = 60;
        int size = 7;
        int gap = 4;
        int thickness = 3;
        List<CrosshairGeometry.Rect> arms =
                CrosshairGeometry.arms(centerX, centerY, size, gap, thickness);

        assertEquals(4, arms.size());
        assertEquals(size, arms.get(0).width());
        assertEquals(thickness, arms.get(0).height());
        assertEquals(size, arms.get(1).width());
        assertEquals(thickness, arms.get(1).height());
        assertEquals(thickness, arms.get(2).width());
        assertEquals(size, arms.get(2).height());
        assertEquals(thickness, arms.get(3).width());
        assertEquals(size, arms.get(3).height());
        assertEquals(centerX - gap, arms.get(0).right);
        assertEquals(centerX + gap, arms.get(1).left);
        assertEquals(centerY - gap, arms.get(2).bottom);
        assertEquals(centerY + gap, arms.get(3).top);
    }

    @Test
    public void maximumArmsAreClippedInsideSmallScaledViewport() {
        List<CrosshairGeometry.Rect> arms =
                CrosshairGeometry.armsWithin(20, 15, 16, 10, 4, 40, 30);

        assertEquals(4, arms.size());
        for (CrosshairGeometry.Rect arm : arms) {
            assertEquals(true, arm.left >= 0);
            assertEquals(true, arm.top >= 0);
            assertEquals(true, arm.right <= 40);
            assertEquals(true, arm.bottom <= 30);
            assertEquals(true, arm.width() > 0);
            assertEquals(true, arm.height() > 0);
        }
    }

    @Test
    public void zeroGapJoinsArmsAtTheCenterAndSettingsChangeBounds() {
        List<CrosshairGeometry.Rect> compact = CrosshairGeometry.arms(20, 30, 2, 0, 1);
        List<CrosshairGeometry.Rect> larger = CrosshairGeometry.arms(20, 30, 6, 5, 4);

        assertEquals(20, compact.get(0).right);
        assertEquals(20, compact.get(1).left);
        assertEquals(30, compact.get(2).bottom);
        assertEquals(30, compact.get(3).top);
        assertEquals(6, larger.get(0).width());
        assertEquals(4, larger.get(0).height());
        assertEquals(15, larger.get(0).right);
        assertEquals(25, larger.get(1).left);
    }
}
