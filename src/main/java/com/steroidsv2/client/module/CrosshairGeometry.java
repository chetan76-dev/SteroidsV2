package com.steroidsv2.client.module;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Integer bounds for the four crosshair arms. */
final class CrosshairGeometry {
    static final class Rect {
        final int left, top, right, bottom;
        Rect(int left, int top, int right, int bottom) {
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
        }
        int width() { return right - left; }
        int height() { return bottom - top; }
    }

    private CrosshairGeometry() { }

    static List<Rect> arms(int centerX, int centerY, int size, int gap, int thickness) {
        int half = thickness / 2;
        return Arrays.asList(
                new Rect(centerX - gap - size, centerY - half, centerX - gap, centerY - half + thickness),
                new Rect(centerX + gap, centerY - half, centerX + gap + size, centerY - half + thickness),
                new Rect(centerX - half, centerY - gap - size, centerX - half + thickness, centerY - gap),
                new Rect(centerX - half, centerY + gap, centerX - half + thickness, centerY + gap + size));
    }

    static List<Rect> armsWithin(int centerX, int centerY, int size, int gap, int thickness,
                                 int viewportWidth, int viewportHeight) {
        List<Rect> result = new ArrayList<Rect>(4);
        int width = Math.max(0, viewportWidth);
        int height = Math.max(0, viewportHeight);
        if (width == 0 || height == 0) return result;
        for (Rect arm : arms(centerX, centerY, size, gap, thickness)) {
            int left = Math.max(0, arm.left);
            int top = Math.max(0, arm.top);
            int right = Math.min(width, arm.right);
            int bottom = Math.min(height, arm.bottom);
            if (right > left && bottom > top) {
                result.add(new Rect(left, top, right, bottom));
            }
        }
        return result;
    }
}
