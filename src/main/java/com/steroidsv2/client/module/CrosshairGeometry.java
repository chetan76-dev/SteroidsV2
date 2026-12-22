package com.steroidsv2.client.module;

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
}
