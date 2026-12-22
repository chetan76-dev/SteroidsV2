package com.steroidsv2.client.module;

import java.util.Arrays;
import java.util.List;

/** Scaled-resolution bounds for the Keystrokes overlay. */
final class KeystrokesLayout {
    static final class Rect {
        final int x, y, width, height;
        Rect(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = Math.max(0, width);
            this.height = Math.max(0, height);
        }
        int right() { return x + width; }
        int bottom() { return y + height; }
    }

    private KeystrokesLayout() { }

    static List<Rect> keys(int screenWidth, int screenHeight, double scale) {
        int width = Math.max(1, screenWidth);
        int height = Math.max(1, screenHeight);
        int gap = 3;
        int maxUnitByWidth = Math.max(1, (width - gap * 2) / 3);
        int maxUnitByHeight = Math.max(1, (height - gap * 2 - 12) / 3);
        int requested = Math.max(16, (int) (24.0D * scale));
        int unit = Math.min(requested, Math.min(maxUnitByWidth, maxUnitByHeight));
        int boardWidth = unit * 3 + gap * 2;
        int boardHeight = unit * 3 + gap * 2;
        int x = Math.max(0, Math.min(10, width - boardWidth));
        int y = Math.max(0, height - boardHeight - 12);
        return Arrays.asList(
                new Rect(x + unit + gap, y, unit, unit),
                new Rect(x, y + unit + gap, unit, unit),
                new Rect(x + unit + gap, y + unit + gap, unit, unit),
                new Rect(x + (unit + gap) * 2, y + unit + gap, unit, unit),
                new Rect(x, y + (unit + gap) * 2, boardWidth, unit));
    }
}
